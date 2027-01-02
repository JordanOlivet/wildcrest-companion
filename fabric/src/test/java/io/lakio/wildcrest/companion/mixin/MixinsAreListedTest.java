package io.lakio.wildcrest.companion.mixin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.lakio.wildcrest.companion.endfreeze.EndFreezeContract;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;

/**
 * A mixin left out of the configuration fails nothing: the game starts without its patch. Every compiled
 * mixin class is listed, and one that touches a client class only is listed for the client only.
 */
class MixinsAreListedTest {

    /** Every mixin configuration fabric.mod.json names: the mod's own, and those of the patches that apply where they fit. */
    private static final String[] CONFIGURATIONS = {"/wildcrest_companion.mixins.json", "/wildcrest_companion.starterkit.mixins.json",
            "/wildcrest_companion.cobblemonquests.mixins.json", "/wildcrest_companion.mountmodels.mixins.json",
            "/wildcrest_companion.mountseats.mixins.json", "/wildcrest_companion.charmkiln.mixins.json",
            "/wildcrest_companion.endfreeze.mixins.json", "/wildcrest_companion.rarestay.mixins.json",
            "/wildcrest_companion.legendarytexts.mixins.json", "/wildcrest_companion.witcheryfaults.mixins.json",
            "/wildcrest_companion.datapackreload.mixins.json"};

    private static final String MIXIN = "Lorg/spongepowered/asm/mixin/Mixin;";

    private static final String SHADOW = "Lorg/spongepowered/asm/mixin/Shadow;";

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
        assertEquals(compiledMixins(), listed);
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

    @Test
    void theEndFreezeMixinsAreForBothSidesAndGoThroughTheirPlugin() throws IOException {
        try (InputStream bytes = MixinsAreListedTest.class.getResourceAsStream("/wildcrest_companion.endfreeze.mixins.json")) {
            assertTrue(bytes != null, "the End freezes' mixin configuration among the resources");
            JsonObject configuration = JsonParser.parseReader(new InputStreamReader(bytes, StandardCharsets.UTF_8)).getAsJsonObject();
            // The server generates the chunks, dedicated or in single player (ADR-014).
            assertEquals(3, configuration.getAsJsonArray("mixins").size());
            assertFalse(configuration.has("client"), "no mixin of this configuration for the client only");
            assertEquals("io.lakio.wildcrest.companion.endfreeze.EndFreezeMixinPlugin", configuration.get("plugin").getAsString());
        }
    }

    @Test
    void theRareStayMixinIsForBothSidesAndGoesThroughItsPlugin() throws IOException {
        try (InputStream bytes = MixinsAreListedTest.class.getResourceAsStream("/wildcrest_companion.rarestay.mixins.json")) {
            assertTrue(bytes != null, "the rare stay's mixin configuration among the resources");
            JsonObject configuration = JsonParser.parseReader(new InputStreamReader(bytes, StandardCharsets.UTF_8)).getAsJsonObject();
            // The server removes the creatures, dedicated or in single player (ADR-015).
            assertTrue(configuration.getAsJsonArray("mixins").toString().contains("\"CobblemonDespawnerMixin\""));
            assertEquals("io.lakio.wildcrest.companion.rarestay.RareStayMixinPlugin", configuration.get("plugin").getAsString());
        }
    }

    @Test
    void theLegendaryTextsMixinsOfScreensAreForTheClientOnly() throws IOException {
        try (InputStream bytes = MixinsAreListedTest.class.getResourceAsStream("/wildcrest_companion.legendarytexts.mixins.json")) {
            assertTrue(bytes != null, "the legendary texts' mixin configuration among the resources");
            JsonObject configuration = JsonParser.parseReader(new InputStreamReader(bytes, StandardCharsets.UTF_8)).getAsJsonObject();
            // The server writes the messages, the dialogues and the advancements; the Arc Phone's screens exist on the client only (ADR-016).
            assertEquals(JsonParser.parseString("[CobblemonDialogueTextMixin, LegendaryAdvancementsMixin, LegendaryLiteralsMixin, LegendaryUrnMixin]"),
                    configuration.get("mixins"));
            assertEquals(JsonParser.parseString("[LegendaryClientLiteralsMixin, LegendaryDrawnTextsMixin, LegendaryUpgradesMixin]"), configuration.get("client"));
            assertEquals("io.lakio.wildcrest.companion.legendarytexts.LegendaryTextsMixinPlugin", configuration.get("plugin").getAsString());
        }
    }

    @Test
    void theWitcheryFaultsHintIsForTheClientOnlyAndTheRestForBothSides() throws IOException {
        try (InputStream bytes = MixinsAreListedTest.class.getResourceAsStream("/wildcrest_companion.witcheryfaults.mixins.json")) {
            assertTrue(bytes != null, "the Witchery faults' mixin configuration among the resources");
            JsonObject configuration = JsonParser.parseReader(new InputStreamReader(bytes, StandardCharsets.UTF_8)).getAsJsonObject();
            // The server grows the mandrakes, seats the riders, wears down the items and counts the villagers; the line on the screen is the client's (ADR-017).
            assertEquals(5, configuration.getAsJsonArray("mixins").size());
            assertEquals(JsonParser.parseString("[WitcheryBroomHintMixin]"), configuration.get("client"));
            assertEquals("io.lakio.wildcrest.companion.witcheryfaults.WitcheryFaultsMixinPlugin", configuration.get("plugin").getAsString());
        }
    }

    @Test
    void theDatapackReloadMixinIsForBothSidesAndGoesThroughItsPlugin() throws IOException {
        try (InputStream bytes = MixinsAreListedTest.class.getResourceAsStream("/wildcrest_companion.datapackreload.mixins.json")) {
            assertTrue(bytes != null, "the datapack reload's mixin configuration among the resources");
            JsonObject configuration = JsonParser.parseReader(new InputStreamReader(bytes, StandardCharsets.UTF_8)).getAsJsonObject();
            // The server loads the tags, dedicated or in single player (ADR-018).
            assertEquals(JsonParser.parseString("[WorldWeaverBiomeTagsMixin]"), configuration.get("mixins"));
            assertEquals("io.lakio.wildcrest.companion.datapackreload.DatapackReloadMixinPlugin", configuration.get("plugin").getAsString());
        }
    }

    /** Mixin refuses a mixin of several classes whose shadowed field is left to remap, with an error in the log only: the game starts without its patch. */
    @Test
    void noShadowOfAMixinOfSeveralClassesIsLeftToRemap() throws IOException, URISyntaxException {
        Set<String> refused = new TreeSet<>();
        int shadows = 0;
        for (String name : compiledMixins()) {
            ClassNode mixin = read(name);
            if (targets(mixin).size() < 2) {
                continue;
            }
            for (FieldNode field : mixin.fields) {
                AnnotationNode shadow = annotation(field.invisibleAnnotations, SHADOW);
                if (shadow == null) {
                    shadow = annotation(field.visibleAnnotations, SHADOW);
                }
                if (shadow != null) {
                    shadows++;
                    if (!isNotRemapped(shadow)) {
                        refused.add(name + "." + field.name);
                    }
                }
            }
        }
        assertTrue(shadows > 0, "the search sees the shadow of BetterEndSharedHeightsMixin");
        assertEquals(Set.of(), refused);
    }

    /** The jar tests check the contract's lists: a class a mixin forgets would pass them and stay as it ships. */
    @Test
    void theEndFreezeMixinsTargetTheClassesOfTheContract() throws IOException {
        assertEquals(new TreeSet<Object>(EndFreezeContract.UNGUARDED_FEATURES), targets(read("BetterEndSharedFeatureMixin")));
        assertEquals(new TreeSet<Object>(EndFreezeContract.PIECES_WITH_HEIGHTS), targets(read("BetterEndSharedHeightsMixin")));
    }

    /** The classes a mixin names as text; none for one that names a class of the game. */
    private static Set<Object> targets(ClassNode mixin) {
        List<Object> values = annotation(mixin.invisibleAnnotations, MIXIN).values;
        int targets = values.indexOf("targets");
        return targets < 0 ? Set.of() : new TreeSet<>((List<?>) values.get(targets + 1));
    }

    private static Set<String> compiledMixins() throws IOException, URISyntaxException {
        Path compiled = Path.of(MixinsAreListedTest.class.getResource("CobbleTrackerAnnouncementMixin.class").toURI()).getParent();
        Set<String> classes = new TreeSet<>();
        try (Stream<Path> files = Files.list(compiled)) {
            files.map(file -> file.getFileName().toString())
                    .filter(name -> name.endsWith("Mixin.class"))
                    .forEach(name -> classes.add(name.substring(0, name.length() - ".class".length())));
        }
        assertFalse(classes.isEmpty(), "compiled mixin classes in " + compiled);
        return classes;
    }

    private static ClassNode read(String mixinName) throws IOException {
        ClassNode mixin = new ClassNode();
        try (InputStream bytes = MixinsAreListedTest.class.getResourceAsStream(mixinName + ".class")) {
            new ClassReader(bytes).accept(mixin, ClassReader.SKIP_CODE);
        }
        return mixin;
    }

    private static AnnotationNode annotation(List<AnnotationNode> annotations, String descriptor) {
        return annotations == null ? null
                : annotations.stream().filter(found -> found.desc.equals(descriptor)).findFirst().orElse(null);
    }

    private static boolean isNotRemapped(AnnotationNode annotation) {
        int remap = annotation.values == null ? -1 : annotation.values.indexOf("remap");
        return remap >= 0 && Boolean.FALSE.equals(annotation.values.get(remap + 1));
    }
}
