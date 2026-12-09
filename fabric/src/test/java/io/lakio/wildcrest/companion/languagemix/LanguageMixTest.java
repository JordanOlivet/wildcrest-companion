package io.lakio.wildcrest.companion.languagemix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class LanguageMixTest {

    private static final FamilyRules RULES = FamilyRules.parse(new StringReader("""
            {"rules": [
              {"family": "places", "keys": ["^biome\\\\."]},
              {"family": "pokemon", "namespaces": ["cobblemon"]},
              {"family": "content", "keys": ["^item\\\\."]}
            ]}"""));

    /** One text: its language, the namespace of its file, its key, its words. */
    private record Text(String language, String namespace, String key, String words) {
    }

    private static final List<Text> TEXTS = List.of(
            new Text("fr_fr", "cobblemon", "cobblemon.species.meowth.name", "Miaouss"),
            new Text("fr_fr", "cobblemon", "biome.cobblemon.cave", "Grotte"),
            new Text("fr_fr", "minecraft", "biome.minecraft.plains", "Plaines"),
            new Text("fr_fr", "minecraft", "item.minecraft.stick", "Baguette"),
            new Text("fr_fr", "minecraft", "options.title", "Options"),
            new Text("en_us", "minecraft", "biome.minecraft.plains", "Plains"),
            new Text("en_us", "cobblemon", "cobblemon.species.meowth.name", "Meowth"));

    private final List<String> languagesRead = new ArrayList<>();

    private Map<String, Integer> apply(Map<String, String> table, Map<String, String> languageByFamily, String shownLanguage) {
        return LanguageMix.apply(table, RULES, languageByFamily, shownLanguage, (language, consumer) -> {
            languagesRead.add(language);
            TEXTS.stream().filter(text -> text.language.equals(language))
                    .forEach(text -> consumer.accept(text.namespace, text.key, text.words));
        });
    }

    private static Map<String, String> englishTable() {
        Map<String, String> table = new HashMap<>();
        table.put("cobblemon.species.meowth.name", "Meowth");
        table.put("cobblemon.species.abra.name", "Abra");
        table.put("biome.cobblemon.cave", "Cave");
        table.put("biome.minecraft.plains", "Plains");
        table.put("item.minecraft.stick", "Stick");
        table.put("options.title", "Options");
        return table;
    }

    @Test
    void onlyTheChosenFamiliesChangeLanguage() {
        Map<String, String> table = englishTable();
        Map<String, Integer> replaced = apply(table, Map.of("pokemon", "fr_fr"), "en_us");

        assertEquals("Miaouss", table.get("cobblemon.species.meowth.name"));
        // A biome of the Pokémon mod is a place, and places were not chosen.
        assertEquals("Cave", table.get("biome.cobblemon.cave"));
        assertEquals("Plains", table.get("biome.minecraft.plains"));
        assertEquals("Stick", table.get("item.minecraft.stick"));
        assertEquals(Map.of("pokemon", 1), replaced);
    }

    @Test
    void aTextTheChosenLanguageLacksKeepsTheGames() {
        Map<String, String> table = englishTable();
        apply(table, Map.of("pokemon", "fr_fr"), "en_us");
        assertEquals("Abra", table.get("cobblemon.species.abra.name"));
    }

    @Test
    void aFamilyAlreadyInTheShownLanguageIsLeftOutAndItsLanguageIsNotRead() {
        Map<String, String> table = new HashMap<>(Map.of("biome.minecraft.plains", "Plaines", "cobblemon.species.meowth.name", "Miaouss"));
        Map<String, String> choices = new LinkedHashMap<>();
        choices.put("pokemon", "fr_fr");
        choices.put("places", "en_us");
        Map<String, Integer> replaced = apply(table, choices, "fr_fr");

        assertEquals("Plains", table.get("biome.minecraft.plains"));
        assertEquals("Miaouss", table.get("cobblemon.species.meowth.name"));
        assertEquals(Map.of("places", 1), replaced);
        assertEquals(List.of("en_us"), languagesRead);
    }

    @Test
    void twoFamiliesInOneLanguageReadItOnce() {
        Map<String, String> table = englishTable();
        Map<String, String> choices = new LinkedHashMap<>();
        choices.put("pokemon", "fr_fr");
        choices.put("places", "fr_fr");
        Map<String, Integer> replaced = apply(table, choices, "en_us");

        assertEquals("Grotte", table.get("biome.cobblemon.cave"));
        assertEquals("Plaines", table.get("biome.minecraft.plains"));
        assertEquals(Map.of("pokemon", 1, "places", 2), replaced);
        assertEquals(List.of("fr_fr"), languagesRead);
    }

    @Test
    void aTextReadTwiceCountsOnceAndKeepsTheLastWords() {
        Map<String, String> table = englishTable();
        Map<String, Integer> replaced = LanguageMix.apply(table, RULES, Map.of("pokemon", "fr_fr"), "en_us", (language, consumer) -> {
            consumer.accept("cobblemon", "cobblemon.species.meowth.name", "Miaouss, from the mod");
            consumer.accept("cobblemon", "cobblemon.species.meowth.name", "Miaouss, from a pack above");
        });

        assertEquals("Miaouss, from a pack above", table.get("cobblemon.species.meowth.name"));
        assertEquals(Map.of("pokemon", 1), replaced);
    }

    @Test
    void aReadThatFailsLeavesTheTableAsItWas() {
        Map<String, String> table = englishTable();
        assertThrows(IllegalStateException.class, () -> LanguageMix.apply(table, RULES, Map.of("pokemon", "fr_fr"), "en_us", (language, consumer) -> {
            consumer.accept("cobblemon", "cobblemon.species.meowth.name", "Miaouss");
            throw new IllegalStateException("the rules ran away");
        }));

        assertEquals(englishTable(), table);
    }

    @Test
    void aFamilyWithNoTextInItsLanguageCountsZero() {
        Map<String, String> table = englishTable();
        Map<String, Integer> replaced = apply(table, Map.of("content", "de_de"), "en_us");

        assertEquals(englishTable(), table);
        assertEquals(Map.of("content", 0), replaced);
    }
}
