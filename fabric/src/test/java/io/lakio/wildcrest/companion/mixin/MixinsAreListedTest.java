package io.lakio.wildcrest.companion.mixin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * A mixin left out of the configuration fails nothing: the game starts without its patch. Every compiled
 * mixin class is listed, and one that touches a client class only is listed for the client only.
 */
class MixinsAreListedTest {

    /** Every mixin configuration fabric.mod.json names: the mod's own, and those of the patches that apply where they fit. */
    private static final String[] CONFIGURATIONS = {"/wildcrest_companion.mixins.json", "/wildcrest_companion.starterkit.mixins.json",
            "/wildcrest_companion.cobblemonquests.mixins.json", "/wildcrest_companion.mountmodels.mixins.json",
            "/wildcrest_companion.mountseats.mixins.json", "/wildcrest_companion.charmkiln.mixins.json"};

    @Test
    void everyMixinClassIsInTheConfiguration() throws IOException, URISyntaxException {
        Set<String> listed = new TreeSet<>();
        for (String path : CONFIGURATIONS) {
            JsonObject configuration;
            try (InputStream bytes = MixinsAreListedTest.class.getResourceAsStream(path)) {
                assertTrue(bytes != null, path + " among the resources");
                try (Reader json = new InputStreamReader(bytes, StandardCharsets.UTF_8)) {
                    configuration = JsonParser.parseReader(json).getAsJsonObject();
                }
            }
            for (String side : new String[] {"mixins", "client", "server"}) {
                if (configuration.has(side)) {
                    for (JsonElement name : configuration.getAsJsonArray(side)) {
                        assertTrue(listed.add(name.getAsString()), name + " is listed once");
                    }
                }
            }
        }
        Path compiled = Path.of(MixinsAreListedTest.class.getResource("CobbleTrackerAnnouncementMixin.class").toURI()).getParent();
        Set<String> classes = new TreeSet<>();
        try (Stream<Path> files = Files.list(compiled)) {
            files.map(file -> file.getFileName().toString())
                    .filter(name -> name.endsWith("Mixin.class"))
                    .forEach(name -> classes.add(name.substring(0, name.length() - ".class".length())));
        }
        assertFalse(classes.isEmpty(), "compiled mixin classes in " + compiled);
        assertEquals(classes, listed);
    }

    @Test
    void everyConfigurationIsInTheModsMetadata() throws IOException {
        try (InputStream bytes = MixinsAreListedTest.class.getResourceAsStream("/fabric.mod.json");
                Reader json = new InputStreamReader(bytes, StandardCharsets.UTF_8)) {
            Set<String> loaded = new TreeSet<>();
            for (JsonElement name : JsonParser.parseReader(json).getAsJsonObject().getAsJsonArray("mixins")) {
                loaded.add("/" + name.getAsString());
            }
            assertEquals(new TreeSet<>(Set.of(CONFIGURATIONS)), loaded);
        }
    }

    @Test
    void theLanguageMixinIsForTheClientOnly() throws IOException {
        try (InputStream bytes = MixinsAreListedTest.class.getResourceAsStream("/wildcrest_companion.mixins.json");
                Reader json = new InputStreamReader(bytes, StandardCharsets.UTF_8)) {
            JsonObject configuration = JsonParser.parseReader(json).getAsJsonObject();
            // ClientLanguage does not exist on a dedicated server: listed for both sides, the mixin would stop it.
            assertTrue(configuration.getAsJsonArray("client").toString().contains("\"ClientLanguageMixin\""));
        }
    }

    @Test
    void theStarterKitMixinIsForTheClientOnlyAndGoesThroughItsPlugin() throws IOException {
        try (InputStream bytes = MixinsAreListedTest.class.getResourceAsStream("/wildcrest_companion.starterkit.mixins.json")) {
            assertTrue(bytes != null, "the Starter Kit mixin configuration among the resources");
            JsonObject configuration = JsonParser.parseReader(new InputStreamReader(bytes, StandardCharsets.UTF_8)).getAsJsonObject();
            // The chooser is a client screen; and only the plugin's shape check keeps a changed chooser from stopping the game (ADR-006).
            assertTrue(configuration.getAsJsonArray("client").toString().contains("\"StarterKitChooserMixin\""));
            assertFalse(configuration.has("mixins"), "no mixin of this configuration for both sides");
            assertEquals("io.lakio.wildcrest.companion.starterkit.StarterKitMixinPlugin", configuration.get("plugin").getAsString());
        }
    }

    @Test
    void theMountModelsMixinIsForTheClientOnlyAndGoesThroughItsPlugin() throws IOException {
        try (InputStream bytes = MixinsAreListedTest.class.getResourceAsStream("/wildcrest_companion.mountmodels.mixins.json")) {
            assertTrue(bytes != null, "the mount models' mixin configuration among the resources");
            JsonObject configuration = JsonParser.parseReader(new InputStreamReader(bytes, StandardCharsets.UTF_8)).getAsJsonObject();
            // Cobblemon's model loader is a client class; and only the plugin keeps a changed loader from stopping the game (ADR-010).
            assertTrue(configuration.getAsJsonArray("client").toString().contains("\"CobblemonModelLoaderMixin\""));
            assertFalse(configuration.has("mixins"), "no mixin of this configuration for both sides");
            assertEquals("io.lakio.wildcrest.companion.mountmodels.MountModelsMixinPlugin", configuration.get("plugin").getAsString());
        }
    }

    @Test
    void theMountSeatsMixinIsForBothSidesAndGoesThroughItsPlugin() throws IOException {
        try (InputStream bytes = MixinsAreListedTest.class.getResourceAsStream("/wildcrest_companion.mountseats.mixins.json")) {
            assertTrue(bytes != null, "the mount seats' mixin configuration among the resources");
            JsonObject configuration = JsonParser.parseReader(new InputStreamReader(bytes, StandardCharsets.UTF_8)).getAsJsonObject();
            // The server sends the seats' names, dedicated or in single player: listed for the client only, a dedicated server would send empty ones (ADR-011).
            assertTrue(configuration.getAsJsonArray("mixins").toString().contains("\"CobblemonRidingPropertiesMixin\""));
            assertEquals("io.lakio.wildcrest.companion.mountseats.MountSeatsMixinPlugin", configuration.get("plugin").getAsString());
        }
    }

    @Test
    void theKilnMixinsAreForBothSidesAndGoThroughTheirPlugin() throws IOException {
        try (InputStream bytes = MixinsAreListedTest.class.getResourceAsStream("/wildcrest_companion.charmkiln.mixins.json")) {
            assertTrue(bytes != null, "the kiln's mixin configuration among the resources");
            JsonObject configuration = JsonParser.parseReader(new InputStreamReader(bytes, StandardCharsets.UTF_8)).getAsJsonObject();
            // The server and the client each build the kiln's menu, and send each other the recipe book types in the enum's order (ADR-013).
            assertEquals(2, configuration.getAsJsonArray("mixins").size());
            assertFalse(configuration.has("client"), "no mixin of this configuration for the client only");
            assertEquals("io.lakio.wildcrest.companion.charmkiln.CharmKilnMixinPlugin", configuration.get("plugin").getAsString());
        }
    }
}
