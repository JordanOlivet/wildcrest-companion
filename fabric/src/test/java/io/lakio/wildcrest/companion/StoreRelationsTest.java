package io.lakio.wildcrest.companion;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.lakio.wildcrest.companion.charmkiln.CharmKilnContract;
import io.lakio.wildcrest.companion.cobblemonquests.CobblemonQuestsContract;
import io.lakio.wildcrest.companion.cobbletracker.CobbleTrackerContract;
import io.lakio.wildcrest.companion.datapackreload.DatapackReloadContract;
import io.lakio.wildcrest.companion.endfreeze.EndFreezeContract;
import io.lakio.wildcrest.companion.mountmodels.MountModelsContract;
import io.lakio.wildcrest.companion.mountseats.MountSeatsContract;
import io.lakio.wildcrest.companion.starterkit.StarterKitContract;
import io.lakio.wildcrest.companion.witcheryfaults.WitcheryFaultsContract;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

/**
 * The release's publisher reads the store relations from the mod's metadata (ADR-005). Left alone, it
 * publishes every mod under "breaks" or "conflicts" as incompatible on the store, where a patched mod is
 * one this mod is made to run with: "breaks" only bounds the versions the patch was checked against
 * (ADR-003).
 */
class StoreRelationsTest {

    @Test
    void everyPatchedModIsPublishedAsAnOptionalDependency() throws IOException {
        // A mod the mixins patch, bounded by "breaks" (CobbleTracker) or applied where it fits (Starter Kit, ADR-006; Cobblemon Quests, ADR-009; Cobblemon Journey Mounts, ADR-010; Cobblemon, ADR-011; Charm, ADR-013; Better End and Cobbleloots, ADR-014; Witchery, ADR-017; WorldWeaver, ADR-018).
        Set<String> published = published(metadata());
        for (String mod : new String[] {CobbleTrackerContract.MOD_ID, StarterKitContract.MOD_ID, CobblemonQuestsContract.MOD_ID,
                MountModelsContract.MOD_ID, MountSeatsContract.MOD_ID, CharmKilnContract.MOD_ID, EndFreezeContract.BETTER_END,
                EndFreezeContract.COBBLELOOTS, WitcheryFaultsContract.MOD_ID, DatapackReloadContract.MOD_ID}) {
            String optional = mod + "(optional)";
            assertTrue(published.stream().anyMatch(relation -> relation.equals(optional) || relation.startsWith(optional + "{")),
                    "custom.mc-publish.dependencies holds \"" + optional + "\"; found " + published);
        }
    }

    /** Gradle reads gradle.properties as ISO-8859-1: an accent typed there reaches the mod list as two wrong characters. */
    @Test
    void theDescriptionKeepsItsAccents() throws IOException {
        String description = metadata().get("description").getAsString();
        assertTrue(description.contains("wild Pok\u00e9mon"), description);
    }

    private static JsonObject metadata() throws IOException {
        try (InputStream bytes = StoreRelationsTest.class.getResourceAsStream("/fabric.mod.json")) {
            assertTrue(bytes != null, "fabric.mod.json among the resources");
            try (Reader json = new InputStreamReader(bytes, StandardCharsets.UTF_8)) {
                return JsonParser.parseReader(json).getAsJsonObject();
            }
        }
    }

    private static Set<String> published(JsonObject metadata) {
        Set<String> published = new TreeSet<>();
        if (metadata.has("custom") && metadata.getAsJsonObject("custom").has("mc-publish")) {
            for (JsonElement relation : metadata.getAsJsonObject("custom").getAsJsonObject("mc-publish").getAsJsonArray("dependencies")) {
                published.add(relation.getAsString());
            }
        }
        return published;
    }

    @Test
    void everyModTheMetadataBoundsIsPublishedAsAnOptionalDependency() throws IOException {
        JsonObject metadata = metadata();
        Set<String> bounded = new TreeSet<>();
        for (String kind : new String[] {"breaks", "conflicts"}) {
            if (metadata.has(kind)) {
                bounded.addAll(metadata.getAsJsonObject(kind).keySet());
            }
        }
        assertFalse(bounded.isEmpty(), "mods under \"breaks\": without one, this test has nothing left to hold");

        Set<String> published = published(metadata);
        for (String mod : bounded) {
            // "<id>(optional)", or with the store's own name for the project: "<id>(optional){curseforge:<slug>}".
            String optional = mod + "(optional)";
            assertTrue(published.stream().anyMatch(relation -> relation.equals(optional) || relation.startsWith(optional + "{")),
                    "custom.mc-publish.dependencies holds \"" + optional + "\", so the store does not list " + mod + " as incompatible; found " + published);
        }
    }
}
