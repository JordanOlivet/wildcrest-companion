package io.lakio.wildcrest.companion.witchery;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.junit.jupiter.api.Test;

/**
 * Holds what the placements draw from Witchery against the Witchery jar of a modpack's mods folder, named
 * by {@code WILDCREST_MODS_DIR} (ADR-008): a tree, a tag or a sapling state it no longer has would stop the
 * world's load. Skipped without it: CI has no Witchery jar.
 */
class WitcheryJarShapeTest {

    @Test
    void thePacksWitcheryHasWhatThePlacementsDraw() throws IOException {
        try (ZipFile jar = witcheryJar()) {
            List<String> missing = new ArrayList<>();
            for (String entry : WitcheryTrees.drawnFromWitchery()) {
                if (jar.getEntry(entry) == null) {
                    missing.add(entry);
                }
            }
            assertEquals(List.of(), missing, "missing in " + jar.getName());
        }
    }

    @Test
    void eachTreeSurvivesWhereWitcheryItselfTestsItsSapling() throws IOException {
        // The survival test names the sapling and its state: Witchery's own placement holds the ones it knows.
        try (ZipFile jar = witcheryJar()) {
            for (String tree : WitcheryTrees.TREES) {
                ZipEntry entry = jar.getEntry(WitcheryTrees.witcheryPlacement(tree));
                JsonObject witcherys;
                try (InputStream bytes = jar.getInputStream(entry)) {
                    witcherys = JsonParser.parseReader(new InputStreamReader(bytes, StandardCharsets.UTF_8)).getAsJsonObject();
                }
                assertEquals(WitcheryTrees.survivalTest(witcherys), WitcheryTrees.survivalTest(WitcheryTreesTest.read(tree)), tree);
            }
        }
    }

    private static ZipFile witcheryJar() throws IOException {
        String modsDirectory = System.getenv("WILDCREST_MODS_DIR");
        assumeTrue(modsDirectory != null && !modsDirectory.isBlank(), "WILDCREST_MODS_DIR is not set");
        List<Path> found = new ArrayList<>();
        try (DirectoryStream<Path> jars = Files.newDirectoryStream(Path.of(modsDirectory), "witchery-fabric-*.jar")) {
            jars.forEach(found::add);
        }
        assertEquals(1, found.size(), "one Witchery jar in " + modsDirectory + ": " + found);
        return new ZipFile(found.get(0).toFile());
    }
}
