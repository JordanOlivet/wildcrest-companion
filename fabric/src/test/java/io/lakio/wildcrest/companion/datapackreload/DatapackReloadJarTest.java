package io.lakio.wildcrest.companion.datapackreload;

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
import java.util.zip.ZipInputStream;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * Holds {@link DatapackReloadContract} against the WorldWeaver jar of a modpack's mods folder, named by
 * {@code WILDCREST_MODS_DIR} (ADR-018). Skipped without it: CI has no such jar.
 */
class DatapackReloadJarTest {

    private static final String CONTEXTS = "org.betterx.wover.core.impl.registry.CustomBootstrapContextImpl";

    @Test
    void thePacksWorldWeaverFits() throws IOException {
        assertEquals(List.of(), DatapackReloadShape.misfits(read(DatapackReloadContract.BIOME_MANAGER)));
    }

    /** Without it, a second world opened in the same game would get the biomes kept from the first. */
    @Test
    void theBiomesAreListedAnewForAnotherWorld() throws IOException {
        List<MethodNode> initContext = read(CONTEXTS).methods.stream().filter(method -> method.name.equals("initContext")).toList();
        assertEquals(1, initContext.size(), "initContext in " + CONTEXTS);

        boolean comparesTheWorlds = false;
        for (AbstractInsnNode instruction : initContext.get(0).instructions) {
            comparesTheWorlds |= instruction instanceof FieldInsnNode field && field.getOpcode() == Opcodes.GETFIELD
                    && field.name.equals("lastGetter") && field.getNext().getOpcode() == Opcodes.IF_ACMPEQ;
        }
        assertTrue(comparesTheWorlds, "initContext compares the biomes asked for with lastGetter");
    }

    /** The class is in a module's jar, inside WorldWeaver's. */
    private static ClassNode read(String className) throws IOException {
        String wanted = className.replace('.', '/') + ".class";
        List<ClassNode> found = new ArrayList<>();
        try (ZipFile jar = worldWeaver()) {
            for (ZipEntry module : jar.stream().filter(entry -> entry.getName().endsWith(".jar")).toList()) {
                try (InputStream bytes = jar.getInputStream(module); ZipInputStream classes = new ZipInputStream(bytes)) {
                    for (ZipEntry entry = classes.getNextEntry(); entry != null; entry = classes.getNextEntry()) {
                        if (entry.getName().equals(wanted)) {
                            ClassNode node = new ClassNode();
                            new ClassReader(classes.readAllBytes()).accept(node, 0);
                            found.add(node);
                        }
                    }
                }
            }
        }
        assertEquals(1, found.size(), wanted + " in one module of WorldWeaver");
        return found.get(0);
    }

    private static ZipFile worldWeaver() throws IOException {
        String modsDirectory = System.getenv("WILDCREST_MODS_DIR");
        assumeTrue(modsDirectory != null && !modsDirectory.isBlank(), "WILDCREST_MODS_DIR is not set");
        List<Path> found = new ArrayList<>();
        try (DirectoryStream<Path> jars = Files.newDirectoryStream(Path.of(modsDirectory), "worldweaver-*.jar")) {
            jars.forEach(found::add);
        }
        assertTrue(found.size() == 1, "one WorldWeaver jar in " + modsDirectory + ": " + found);
        return new ZipFile(found.get(0).toFile());
    }
}
