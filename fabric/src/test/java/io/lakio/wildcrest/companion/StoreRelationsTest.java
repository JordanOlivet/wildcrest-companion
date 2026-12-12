package io.lakio.wildcrest.companion;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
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
    void everyModTheMetadataBoundsIsPublishedAsAnOptionalDependency() throws IOException {
        JsonObject metadata;
        try (InputStream bytes = StoreRelationsTest.class.getResourceAsStream("/fabric.mod.json")) {
            assertTrue(bytes != null, "fabric.mod.json among the resources");
            try (Reader json = new InputStreamReader(bytes, StandardCharsets.UTF_8)) {
                metadata = JsonParser.parseReader(json).getAsJsonObject();
            }
        }
        Set<String> bounded = new TreeSet<>();
        for (String kind : new String[] {"breaks", "conflicts"}) {
            if (metadata.has(kind)) {
                bounded.addAll(metadata.getAsJsonObject(kind).keySet());
            }
        }
        assertFalse(bounded.isEmpty(), "mods under \"breaks\": without one, this test has nothing left to hold");

        Set<String> published = new TreeSet<>();
        if (metadata.has("custom") && metadata.getAsJsonObject("custom").has("mc-publish")) {
            for (JsonElement relation : metadata.getAsJsonObject("custom").getAsJsonObject("mc-publish").getAsJsonArray("dependencies")) {
                published.add(relation.getAsString());
            }
        }
        for (String mod : bounded) {
            // "<id>(optional)", or with the store's own name for the project: "<id>(optional){curseforge:<slug>}".
            String optional = mod + "(optional)";
            assertTrue(published.stream().anyMatch(relation -> relation.equals(optional) || relation.startsWith(optional + "{")),
                    "custom.mc-publish.dependencies holds \"" + optional + "\", so the store does not list " + mod + " as incompatible; found " + published);
        }
    }
}
