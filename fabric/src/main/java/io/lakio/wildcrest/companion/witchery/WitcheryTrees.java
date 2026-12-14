package io.lakio.wildcrest.companion.witchery;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Where Witchery's trees and witch circles grow (ADR-008). Witchery's Fabric port 0.3.7 defines its rowan,
 * alder and hawthorn trees and places none of them, nor the witch circles its NeoForge build places; the
 * mod's own placed features draw the trees rarely, Witchery's own draws the circles.
 */
public final class WitcheryTrees {

    public static final String MOD_ID = "witchery";
    public static final String OWN_NAMESPACE = "wildcrest_companion";

    /** Witchery's trees by name: the feature {@code witchery:<name>}, its sapling {@code witchery:<name>_sapling}. */
    public static final List<String> TREES = List.of("rowan", "alder", "hawthorn");

    /** Witchery's own placement of its witch circles, and the biome tag its NeoForge build places them in. */
    public static final String WITCH_CIRCLES = "witchery:witch_circle_placed";
    public static final String WITCH_CIRCLE_BIOMES = "witchery:witch_circle_biomes";

    /** The fewest chunks between two groves: a rarer grove is a find, not a forest of its own. */
    static final int MINIMUM_RARITY_CHUNKS = 4;

    /** A placed feature added to the biomes of a tag. */
    public record Placement(String placedFeature, String biomeTag) {}

    public static final List<Placement> PLACEMENTS = List.of(
            new Placement(own("rowan"), "minecraft:is_forest"),
            new Placement(own("rowan"), "minecraft:is_taiga"),
            new Placement(own("alder"), "c:is_swamp"),
            new Placement(own("hawthorn"), "c:is_plains"),
            new Placement(WITCH_CIRCLES, WITCH_CIRCLE_BIOMES));

    private WitcheryTrees() {
    }

    /** The mod's placed feature of a Witchery tree. */
    public static String own(String tree) {
        return OWN_NAMESPACE + ":witchery/" + tree;
    }

    /** Witchery's own placed feature of a tree, whose survival test the mod's placement repeats. */
    public static String witcheryPlacement(String tree) {
        return "data/witchery/worldgen/placed_feature/" + tree + "_placed.json";
    }

    /** The files of the Witchery jar the placements draw: one missing stops the world's load. */
    public static List<String> drawnFromWitchery() {
        List<String> entries = new ArrayList<>();
        for (String tree : TREES) {
            entries.add("data/witchery/worldgen/configured_feature/" + tree + ".json");
            entries.add(witcheryPlacement(tree));
        }
        entries.add("data/witchery/worldgen/placed_feature/" + path(WITCH_CIRCLES) + ".json");
        entries.add("data/witchery/tags/worldgen/biome/" + path(WITCH_CIRCLE_BIOMES) + ".json");
        return entries;
    }

    /**
     * What keeps the mod's placed feature of a tree from loading only with Witchery, drawing that tree, rarely
     * per chunk, where its sapling survives: empty when it fits.
     */
    public static List<String> misfits(String tree, JsonObject placed) {
        List<String> misfits = new ArrayList<>();
        if (!loadsOnlyWithWitchery(placed)) {
            misfits.add("no load condition on Witchery");
        }
        String feature = placed.has("feature") ? placed.get("feature").getAsString() : "";
        if (!feature.equals(MOD_ID + ":" + tree)) {
            misfits.add("feature " + feature + " is not Witchery's " + tree);
        }
        // First, so the chance falls on the chunk: after the count it would fall on each tree of the grove.
        JsonArray steps = placed.getAsJsonArray("placement");
        JsonObject first = steps.isEmpty() ? new JsonObject() : steps.get(0).getAsJsonObject();
        if (!"minecraft:rarity_filter".equals(type(first)) || first.get("chance").getAsInt() < MINIMUM_RARITY_CHUNKS) {
            misfits.add("no rarity filter of at least " + MINIMUM_RARITY_CHUNKS + " chunks as the first step");
        }
        String sapling = survivalTest(placed)
                .map(predicate -> predicate.getAsJsonObject("state").get("Name").getAsString())
                .orElse("");
        if (!sapling.equals(MOD_ID + ":" + tree + "_sapling")) {
            misfits.add("survival test on " + sapling + ", not on Witchery's " + tree + " sapling");
        }
        return misfits;
    }

    /** The predicate of a placed feature's block predicate filter: where the tree's sapling would survive. */
    public static Optional<JsonObject> survivalTest(JsonObject placed) {
        for (JsonElement step : placed.getAsJsonArray("placement")) {
            JsonObject object = step.getAsJsonObject();
            if ("minecraft:block_predicate_filter".equals(type(object))) {
                return Optional.of(object.getAsJsonObject("predicate"));
            }
        }
        return Optional.empty();
    }

    private static boolean loadsOnlyWithWitchery(JsonObject placed) {
        if (!placed.has("fabric:load_conditions")) {
            return false;
        }
        for (JsonElement condition : placed.getAsJsonArray("fabric:load_conditions")) {
            JsonObject object = condition.getAsJsonObject();
            if ("fabric:all_mods_loaded".equals(object.get("condition").getAsString())
                    && object.getAsJsonArray("values").contains(new JsonPrimitive(MOD_ID))) {
                return true;
            }
        }
        return false;
    }

    private static String type(JsonObject step) {
        return step.has("type") ? step.get("type").getAsString() : "";
    }

    private static String path(String id) {
        return id.substring(id.indexOf(':') + 1);
    }
}
