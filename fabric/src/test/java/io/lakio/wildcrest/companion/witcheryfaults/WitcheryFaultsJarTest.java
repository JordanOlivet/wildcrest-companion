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
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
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
                    WitcheryFaultsShape.SAVE_MIXIN, WitcheryFaultsShape.WORN_MIXIN, WitcheryFaultsShape.LEVELS_MIXIN)) {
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
            MethodNode guarded = read(jar, WitcheryFaultsContract.POPPETS).methods.stream()
                    .filter(method -> (method.name + method.desc).equals(WitcheryFaultsContract.WEAR_POPPET)).findFirst().orElseThrow();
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

    /** The names the patches give as text, which no shape check reads. */
    @Test
    void witcheryHasThePoppetAndThePage() throws IOException {
        try (ZipFile jar = witchery()) {
            assertTrue(jar.getEntry("assets/witchery/models/item/" + WitcheryFaultsContract.ARMOR_POPPET + ".json") != null, "the armor poppet");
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
