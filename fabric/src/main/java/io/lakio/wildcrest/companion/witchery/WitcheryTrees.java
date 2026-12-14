package io.lakio.wildcrest.companion.witchery;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;

/**
 * Where Witchery's trees and witch circles grow (ADR-008). Witchery's Fabric port 0.3.7 defines its rowan,
 * alder and hawthorn trees and places none of them, nor the witch circles its NeoForge build places; the
 * mod's own placed features draw the trees rarely, Witchery's own draws the circles.
 */
public final class WitcheryTrees {

    public static final String MOD_ID = "witchery";
    public static final String OWN_NAMESPACE = "wildcrest_companion";

    /** Witchery's tree features, read from witchery-fabric 0.3.7 at their full density (2 to 4 a chunk). */
    public static final List<String> TREES = List.of("witchery:rowan", "witchery:alder", "witchery:hawthorn");

    /** Witchery's own placement of its witch circles, and the biome tag its NeoForge build places them in. */
    public static final String WITCH_CIRCLES = "witchery:witch_circle_placed";
    public static final String WITCH_CIRCLE_BIOMES = "witchery:witch_circle_biomes";

    /** The fewest chunks between two groves: a rarer grove is a find, not a forest of its own. */
    static final int MINIMUM_RARITY_CHUNKS = 4;

    /** A placed feature added to the biomes of a tag. */
    public record Placement(String placedFeature, String biomeTag) {}

    public static final List<Placement> PLACEMENTS = List.of(
            new Placement(OWN_NAMESPACE + ":witchery/rowan", "minecraft:is_forest"),
            new Placement(OWN_NAMESPACE + ":witchery/rowan", "minecraft:is_taiga"),
            new Placement(OWN_NAMESPACE + ":witchery/alder", "c:is_swamp"),
            new Placement(OWN_NAMESPACE + ":witchery/hawthorn", "c:is_plains"),
            new Placement(WITCH_CIRCLES, WITCH_CIRCLE_BIOMES));

    private WitcheryTrees() {
    }

    /** The files of the Witchery jar the placements draw: one missing stops the world's load. */
    public static List<String> drawnFromWitchery() {
        List<String> entries = new ArrayList<>();
        for (String tree : TREES) {
            entries.add("data/witchery/worldgen/configured_feature/" + path(tree) + ".json");
        }
        entries.add("data/witchery/worldgen/placed_feature/" + path(WITCH_CIRCLES) + ".json");
        entries.add("data/witchery/tags/worldgen/biome/" + path(WITCH_CIRCLE_BIOMES) + ".json");
        return entries;
    }

    /**
     * What keeps one of the mod's placed features from loading only with Witchery, drawing one of its trees,
     * rarely: empty when it fits.
     */
    public static List<String> misfits(JsonObject placed) {
        List<String> misfits = new ArrayList<>();
        if (!loadsOnlyWithWitchery(placed)) {
            misfits.add("no load condition on Witchery");
        }
        String feature = placed.has("feature") ? placed.get("feature").getAsString() : "";
        if (!TREES.contains(feature)) {
            misfits.add("feature " + feature + " is not one of Witchery's trees");
        }
        if (!rare(placed)) {
            misfits.add("no rarity filter of at least " + MINIMUM_RARITY_CHUNKS + " chunks");
        }
        return misfits;
    }

    private static boolean loadsOnlyWithWitchery(JsonObject placed) {
        if (!placed.has("fabric:load_conditions")) {
            return false;
        }
        for (JsonElement condition : placed.getAsJsonArray("fabric:load_conditions")) {
            JsonObject object = condition.getAsJsonObject();
            if ("fabric:all_mods_loaded".equals(object.get("condition").getAsString())
                    && object.getAsJsonArray("values").toString().contains("\"" + MOD_ID + "\"")) {
                return true;
            }
        }
        return false;
    }

    private static boolean rare(JsonObject placed) {
        for (JsonElement step : placed.getAsJsonArray("placement")) {
            JsonObject object = step.getAsJsonObject();
            if ("minecraft:rarity_filter".equals(object.get("type").getAsString())
                    && object.get("chance").getAsInt() >= MINIMUM_RARITY_CHUNKS) {
                return true;
            }
        }
        return false;
    }

    private static String path(String id) {
        return id.substring(id.indexOf(':') + 1);
    }
}
