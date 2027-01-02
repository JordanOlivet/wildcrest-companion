package io.lakio.wildcrest.companion.witcheryfaults;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * Holds {@link WitcheryFaultsContract} against the Witchery jar of a modpack's mods folder, named by
 * {@code WILDCREST_MODS_DIR} (ADR-017). Skipped without it: CI has no such jar.
 */
class WitcheryFaultsJarTest {

    @Test
    void thePacksWitcheryFitsEveryPatch() throws Exception {
        try (ZipFile jar = witchery()) {
            for (String mixin : List.of(WitcheryFaultsShape.MANDRAKE_MIXIN, WitcheryFaultsShape.RIDER_MIXIN, WitcheryFaultsShape.HINT_MIXIN,
                    WitcheryFaultsShape.SAVE_MIXIN, WitcheryFaultsShape.WORN_MIXIN, WitcheryFaultsShape.VAMPIRIC_MIXIN, WitcheryFaultsShape.CURSE_MIXIN, WitcheryFaultsShape.LEVELS_MIXIN)) {
                assertEquals(List.of(), WitcheryFaultsShape.misfits(mixin, name -> read(jar, name)), mixin);
            }
        }
    }

    /**
     * The guard covers a poppet's wear and nothing more: a cursed armor poppet then damages another item of its owner,
     * which a save in progress must not leave without one.
     */
    @Test
    void theGuardedMethodWearsAPoppetAndDoesNothingElse() throws Exception {
        try (ZipFile jar = witchery()) {
            MethodNode guarded = method(jar, WitcheryFaultsContract.POPPETS, WitcheryFaultsContract.WEAR_POPPET);
            Set<String> called = new HashSet<>();
            for (AbstractInsnNode instruction : guarded.instructions) {
                if (instruction instanceof MethodInsnNode call) {
                    called.add(call.name);
                }
            }
            assertTrue(called.contains("method_7956"), "ItemStack.hurtAndBreak among " + called);
            assertFalse(called.contains("onCorruptedActivate") || called.contains("activatePoppet"), "the curse's effect among " + called);
        }
    }

    /**
     * Each of these was read with a worn poppet left in its slot. Two needed a guard, since what they do looks for the
     * poppet again: the armor poppet's wear and the vampiric one's blow. Another caller would have to be read first.
     */
    @Test
    void whoAsksForAWornPoppetIsKnown() throws Exception {
        try (ZipFile jar = witchery()) {
            assertEquals(Set.of("PoppetHandler.findAndHurtPoppet", "PoppetHandler.findPoppet", "PoppetHandler.handleVoodooPoppet"),
                    callers(jar, WitcheryFaultsContract.ACCESSORIES, "checkPoppet"));
            assertEquals(Set.of("PoppetHandler.handleVoodooPoppet", "VampiricPoppet.handleDamage",
                            "CurseOfCorruptPoppet.attemptToCorruptPoppet", "CurseOfCorruptPoppet.showCorruptedPoppetParticles"),
                    callers(jar, WitcheryFaultsContract.POPPETS, "findPoppet"));
        }
    }

    /** The fault itself: a Witchery that names the slot no longer needs the patch. */
    @Test
    void theCurseDamagesAnItemInNoSlot() throws Exception {
        try (ZipFile jar = witchery()) {
            MethodNode save = method(jar, WitcheryFaultsContract.ARMOR_POPPET, WitcheryFaultsContract.CORRUPTED_SAVE);
            List<Integer> lastArguments = new ArrayList<>();
            int previous = -1;
            for (AbstractInsnNode instruction : save.instructions) {
                if (instruction instanceof MethodInsnNode call
                        && ("L" + call.owner + ";" + call.name + call.desc).equals(WitcheryFaultsContract.HURT_EQUIPPED)) {
                    lastArguments.add(previous);
                }
                // A label or a line number has no opcode.
                previous = instruction.getOpcode() < 0 ? previous : instruction.getOpcode();
            }
            assertEquals(List.of(Opcodes.ACONST_NULL), lastArguments);
        }
    }

    /** The names the patches give as text, which no shape check reads. */
    @Test
    void witcheryHasThePage() throws IOException {
        try (ZipFile jar = witchery()) {
            assertTrue(jar.getEntry("data/witchery/advancement/" + WitcheryFaultsContract.FORGOTTEN_PAGE + ".json") != null, "the first page");
        }
    }

    private static ZipFile witchery() throws IOException {
        String modsDirectory = System.getenv("WILDCREST_MODS_DIR");
        assumeTrue(modsDirectory != null && !modsDirectory.isBlank(), "WILDCREST_MODS_DIR is not set");
        List<Path> found = new ArrayList<>();
        try (DirectoryStream<Path> jars = Files.newDirectoryStream(Path.of(modsDirectory), "witchery-fabric-*.jar")) {
            jars.forEach(found::add);
        }
        assertEquals(1, found.size(), "one Witchery jar in " + modsDirectory + ": " + found);
        return new ZipFile(found.get(0).toFile());
    }

    /** Each method of the jar that calls this one, as Class.method. */
    private static Set<String> callers(ZipFile jar, String owner, String called) throws IOException {
        Set<String> callers = new HashSet<>();
        for (ZipEntry entry : Collections.list(jar.entries())) {
            if (!entry.getName().startsWith("dev/sterner/") || !entry.getName().endsWith(".class")) {
                continue;
            }
            ClassNode type = read(jar, entry.getName().substring(0, entry.getName().length() - ".class".length()).replace('/', '.'));
            for (MethodNode method : type.methods) {
                for (AbstractInsnNode instruction : method.instructions) {
                    if (instruction instanceof MethodInsnNode call && call.owner.equals(owner.replace('.', '/')) && call.name.equals(called)) {
                        callers.add(type.name.substring(type.name.lastIndexOf('/') + 1) + "." + method.name);
                    }
                }
            }
        }
        return callers;
    }

    private static MethodNode method(ZipFile jar, String className, String selector) throws IOException {
        return read(jar, className).methods.stream().filter(method -> (method.name + method.desc).equals(selector)).findFirst().orElseThrow();
    }

    private static ClassNode read(ZipFile jar, String className) throws IOException {
        ZipEntry entry = jar.getEntry(className.replace('.', '/') + ".class");
        assertTrue(entry != null, className + " in " + jar.getName());
        ClassNode node = new ClassNode();
        try (InputStream bytes = jar.getInputStream(entry)) {
            new ClassReader(bytes).accept(node, 0);
        }
        return node;
    }
}
