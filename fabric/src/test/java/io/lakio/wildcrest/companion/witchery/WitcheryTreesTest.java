package io.lakio.wildcrest.companion.witchery;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

class WitcheryTreesTest {

    @Test
    void everyPlacementOfTheModFitsItsRules() throws IOException {
        for (WitcheryTrees.Placement placement : WitcheryTrees.PLACEMENTS) {
            if (placement.placedFeature().startsWith(WitcheryTrees.OWN_NAMESPACE + ":")) {
                assertEquals(List.of(), WitcheryTrees.misfits(read(placement.placedFeature())), placement.placedFeature());
            }
        }
    }

    @Test
    void eachWitcheryTreeIsPlacedSomewhere() {
        for (String tree : WitcheryTrees.TREES) {
            String own = WitcheryTrees.OWN_NAMESPACE + ":witchery/" + tree.substring(tree.indexOf(':') + 1);
            assertTrue(WitcheryTrees.PLACEMENTS.stream().anyMatch(placement -> placement.placedFeature().equals(own)), own);
        }
    }

    @Test
    void aPlacementWithoutWitcheryOrRarityIsRefused() {
        JsonObject placed = JsonParser.parseString("""
                {"feature": "witchery:rowan", "placement": [{"type": "minecraft:count", "count": 2}]}
                """).getAsJsonObject();
        assertEquals(List.of("no load condition on Witchery", "no rarity filter of at least 4 chunks"), WitcheryTrees.misfits(placed));
        JsonObject other = JsonParser.parseString("""
                {"fabric:load_conditions": [{"condition": "fabric:all_mods_loaded", "values": ["witchery"]}],
                 "feature": "minecraft:oak", "placement": [{"type": "minecraft:rarity_filter", "chance": 8}]}
                """).getAsJsonObject();
        assertEquals(List.of("feature minecraft:oak is not one of Witchery's trees"), WitcheryTrees.misfits(other));
    }

    private static JsonObject read(String placedFeature) throws IOException {
        String path = "/data/" + placedFeature.replace(":", "/worldgen/placed_feature/") + ".json";
        try (InputStream bytes = WitcheryTreesTest.class.getResourceAsStream(path)) {
            assertNotNull(bytes, path);
            return JsonParser.parseReader(new InputStreamReader(bytes, StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }
}
