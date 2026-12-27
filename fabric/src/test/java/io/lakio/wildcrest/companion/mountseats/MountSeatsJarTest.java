package io.lakio.wildcrest.companion.mountseats;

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
import org.objectweb.asm.tree.ClassNode;

/**
 * Holds {@link MountSeatsContract} against the Cobblemon jar of a modpack's mods folder, named by
 * {@code WILDCREST_MODS_DIR} (ADR-011). Skipped without it: CI has no such jar.
 */
class MountSeatsJarTest {

    @Test
    void thePacksCobblemonFits() throws IOException {
        String modsDirectory = System.getenv("WILDCREST_MODS_DIR");
        assumeTrue(modsDirectory != null && !modsDirectory.isBlank(), "WILDCREST_MODS_DIR is not set");
        List<Path> found = new ArrayList<>();
        try (DirectoryStream<Path> jars = Files.newDirectoryStream(Path.of(modsDirectory), "Cobblemon-fabric-*.jar")) {
            jars.forEach(found::add);
        }
        assertEquals(1, found.size(), "one Cobblemon jar in " + modsDirectory + ": " + found);
        try (ZipFile jar = new ZipFile(found.get(0).toFile())) {
            assertEquals(List.of(), MountSeatsShape.misfits(read(jar, MountSeatsContract.RIDING_PROPERTIES), read(jar, MountSeatsContract.SEAT)));
        }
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
