package io.lakio.wildcrest.companion.witchery;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipFile;
import org.junit.jupiter.api.Test;

/**
 * Holds what the placements draw from Witchery against the Witchery jar of a modpack's mods folder, named
 * by {@code WILDCREST_MODS_DIR} (ADR-008): a tree or a tag it no longer has would stop the world's load.
 * Skipped without it: CI has no Witchery jar.
 */
class WitcheryJarShapeTest {

    @Test
    void thePacksWitcheryHasWhatThePlacementsDraw() throws IOException {
        String modsDirectory = System.getenv("WILDCREST_MODS_DIR");
        assumeTrue(modsDirectory != null && !modsDirectory.isBlank(), "WILDCREST_MODS_DIR is not set");
        List<Path> found = new ArrayList<>();
        try (DirectoryStream<Path> jars = Files.newDirectoryStream(Path.of(modsDirectory), "witchery-fabric-*.jar")) {
            jars.forEach(found::add);
        }
        assertEquals(1, found.size(), "one Witchery jar in " + modsDirectory + ": " + found);
        List<String> missing = new ArrayList<>();
        try (ZipFile jar = new ZipFile(found.get(0).toFile())) {
            for (String entry : WitcheryTrees.drawnFromWitchery()) {
                if (jar.getEntry(entry) == null) {
                    missing.add(entry);
                }
            }
        }
        assertEquals(List.of(), missing, "missing in " + found.get(0));
    }
}
