package io.lakio.wildcrest.companion.charmkiln;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * Holds {@link CharmKilnContract} against the Charm jar of a modpack's mods folder, named by
 * {@code WILDCREST_MODS_DIR} (ADR-013). Skipped without it: CI has no such jar.
 */
class CharmKilnJarTest {

    @Test
    void thePacksCharmFits() throws IOException {
        String modsDirectory = System.getenv("WILDCREST_MODS_DIR");
        assumeTrue(modsDirectory != null && !modsDirectory.isBlank(), "WILDCREST_MODS_DIR is not set");
        List<Path> found = new ArrayList<>();
        try (DirectoryStream<Path> jars = Files.newDirectoryStream(Path.of(modsDirectory), "charm-fabric-*.jar")) {
            jars.forEach(found::add);
        }
        assertEquals(1, found.size(), "one Charm jar in " + modsDirectory + ": " + found);
        try (ZipFile jar = new ZipFile(found.get(0).toFile())) {
            ClassNode menu = read(jar, CharmKilnContract.MENU);
            assertEquals(List.of(), CharmKilnShape.registryMisfits(read(jar, CharmKilnContract.REGISTRY), menu));
            assertEquals(List.of(), CharmKilnShape.menuMisfits(menu));
            // What the shape check does not see: Charm's mixin that reads the list, and the names its features write there.
            assertTrue(calls(read(jar, "svenhjol.charm.mixin.feature.core.custom_recipes.RecipeBookTypeMixin"))
                    .contains(CharmKilnContract.TYPE_NAMES), "Charm's mixin on the enum reads the list");
            for (String name : CharmKilnContract.TYPE_NAMES_IN_ORDER) {
                assertTrue(calls(read(jar, "svenhjol.charm.feature." + name + "s.common.Registers"))
                        .contains("recipeBookTypeEnum(Ljava/lang/String;)V of " + name), "Charm's feature writes " + name + " in the list");
            }
        }
    }

    /** Each call, with " of <constant>" after it when a constant is pushed right before. */
    private static List<String> calls(ClassNode owner) {
        List<String> found = new ArrayList<>();
        for (MethodNode method : owner.methods) {
            for (AbstractInsnNode instruction : method.instructions) {
                if (instruction instanceof MethodInsnNode call) {
                    boolean ofConstant = call.getPrevious() instanceof LdcInsnNode;
                    found.add(call.name + call.desc + (ofConstant ? " of " + ((LdcInsnNode) call.getPrevious()).cst : ""));
                }
            }
        }
        return found;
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
