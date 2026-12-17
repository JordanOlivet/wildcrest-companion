package io.lakio.wildcrest.companion.cobblemonquests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import io.lakio.wildcrest.companion.cobblemonquests.CobblemonQuestsContract.Site;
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
 * Holds {@link CobblemonQuestsContract} against the Cobblemon Quests and Cobblemon jars of a modpack's mods folder,
 * named by {@code WILDCREST_MODS_DIR} (ADR-009). Skipped without it: CI has neither jar.
 */
class DexJarShapeTest {

    @Test
    void thePacksCobblemonHasThe18States() throws IOException {
        Path jar = onlyJar("Cobblemon-fabric-*.jar");
        assertEquals(List.of(), DexShape.progressMisfits(read(jar, CobblemonQuestsContract.PROGRESS)));
    }

    @Test
    void thePacksCobblemonQuestsFits() throws IOException {
        Path jar = onlyJar("cobblemon_quests-*.jar");
        for (Site site : CobblemonQuestsContract.SITES) {
            assertEquals(List.of(), DexShape.siteMisfits(read(jar, site.owner().replace('.', '/')), site), site.owner());
        }
    }

    private static Path onlyJar(String pattern) throws IOException {
        String modsDirectory = System.getenv("WILDCREST_MODS_DIR");
        assumeTrue(modsDirectory != null && !modsDirectory.isBlank(), "WILDCREST_MODS_DIR is not set");
        List<Path> found = new ArrayList<>();
        try (DirectoryStream<Path> jars = Files.newDirectoryStream(Path.of(modsDirectory), pattern)) {
            jars.forEach(found::add);
        }
        assertEquals(1, found.size(), "one " + pattern + " in " + modsDirectory + ": " + found);
        return found.get(0);
    }

    private static ClassNode read(Path jarPath, String internalName) throws IOException {
        try (ZipFile jar = new ZipFile(jarPath.toFile())) {
            ZipEntry entry = jar.getEntry(internalName + ".class");
            assertTrue(entry != null, internalName + " in " + jar.getName());
            ClassNode node = new ClassNode();
            try (InputStream bytes = jar.getInputStream(entry)) {
                new ClassReader(bytes).accept(node, 0);
            }
            return node;
        }
    }
}
