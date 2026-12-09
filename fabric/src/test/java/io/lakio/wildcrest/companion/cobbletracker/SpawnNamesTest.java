package io.lakio.wildcrest.companion.cobbletracker;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SpawnNamesTest {

    @Test
    void speciesKeyIsCobblemons() {
        // The key Cobblemon 1.8.4's own lang files hold: "cobblemon.species.meowth.name" is "Miaouss" in fr_fr.
        assertEquals("cobblemon.species.meowth.name", SpawnNames.speciesKey("cobblemon:meowth"));
    }

    @Test
    void biomeKeyIsTheGames() {
        assertEquals("biome.minecraft.plains", SpawnNames.biomeKey("minecraft:plains"));
        assertEquals("biome.terralith.lavender_forest", SpawnNames.biomeKey("terralith:lavender_forest"));
        assertEquals("biome.minecraft.plains", SpawnNames.biomeKey("plains"));
    }

    @Test
    void biomeFallbackIsCobbleTrackersName() {
        assertEquals("Lavender forest", SpawnNames.biomeFallback("terralith:lavender_forest"));
        assertEquals("Field", SpawnNames.biomeFallback("field"));
        assertEquals("", SpawnNames.biomeFallback("minecraft:"));
    }
}
