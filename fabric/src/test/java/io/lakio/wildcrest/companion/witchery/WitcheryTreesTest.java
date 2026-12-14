package io.lakio.wildcrest.companion.witchery;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class WitcheryTreesTest {

    private static final String FOLDER = "/data/wildcrest_companion/worldgen/placed_feature/witchery";

    @Test
    void theShippedPlacementsAreTheTreesOfTheTable() throws IOException, URISyntaxException {
        URL folder = WitcheryTreesTest.class.getResource(FOLDER);
        assertNotNull(folder, FOLDER);
        try (Stream<Path> files = Files.list(Path.of(folder.toURI()))) {
            // A file the table does not name still loads, and a bad one stops the world's load: none may hide there.
            TreeSet<String> shipped = files.map(file -> file.getFileName().toString().replace(".json", ""))
                    .collect(Collectors.toCollection(TreeSet::new));
            assertEquals(new TreeSet<>(WitcheryTrees.TREES), shipped);
        }
    }

    @Test
    void everyShippedPlacementFitsItsRules() throws IOException {
        for (String tree : WitcheryTrees.TREES) {
            assertEquals(List.of(), WitcheryTrees.misfits(tree, read(tree)), tree);
        }
    }

    @Test
    void eachWitcheryTreeIsPlacedSomewhere() {
        for (String tree : WitcheryTrees.TREES) {
            assertTrue(WitcheryTrees.PLACEMENTS.stream().anyMatch(placement -> placement.placedFeature().equals(WitcheryTrees.own(tree))), tree);
        }
    }

    @Test
    void aPlacementWithoutWitcheryOrRarityIsRefused() {
        JsonObject placed = JsonParser.parseString("""
                {"fabric:load_conditions": [{"condition": "fabric:all_mods_loaded", "values": ["witchery_extra"]}],
                 "feature": "witchery:rowan",
                 "placement": [{"type": "minecraft:count", "count": 2}, {"type": "minecraft:rarity_filter", "chance": 8},
                   {"type": "minecraft:block_predicate_filter", "predicate": {"type": "minecraft:would_survive", "state": {"Name": "witchery:rowan_sapling"}}}]}
                """).getAsJsonObject();
        assertEquals(List.of("no load condition on Witchery", "no rarity filter of at least 4 chunks as the first step"),
                WitcheryTrees.misfits("rowan", placed));
    }

    @Test
    void aPlacementOfAnotherTreeIsRefused() {
        JsonObject placed = JsonParser.parseString("""
                {"fabric:load_conditions": [{"condition": "fabric:all_mods_loaded", "values": ["witchery"]}],
                 "feature": "witchery:alder",
                 "placement": [{"type": "minecraft:rarity_filter", "chance": 8},
                   {"type": "minecraft:block_predicate_filter", "predicate": {"type": "minecraft:would_survive", "state": {"Name": "witchery:alder_sapling"}}}]}
                """).getAsJsonObject();
        assertEquals(List.of("feature witchery:alder is not Witchery's rowan",
                "survival test on witchery:alder_sapling, not on Witchery's rowan sapling"), WitcheryTrees.misfits("rowan", placed));
    }

    static JsonObject read(String tree) throws IOException {
        String path = FOLDER + "/" + tree + ".json";
        try (InputStream bytes = WitcheryTreesTest.class.getResourceAsStream(path)) {
            assertNotNull(bytes, path);
            return JsonParser.parseReader(new InputStreamReader(bytes, StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }
}
