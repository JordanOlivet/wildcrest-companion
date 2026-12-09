package io.lakio.wildcrest.companion.languagemix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** The mix as the game runs it: rules, choices and language files read from resource packs, good and bad. */
class LanguageMixResourcesTest {

    private static final String RULES_FILE = "wildcrest_companion:language_mix/families.json";
    private static final String CHOICES_FILE = "wildcrest_companion:language_mix/choices.json";
    private static final String RULES = """
            {"rules": [
              {"family": "places", "keys": ["^biome\\\\."]},
              {"family": "pokemon", "namespaces": ["cobblemon"]}
            ]}""";
    private static final List<String> ENGLISH_GAME = List.of("en_us");

    /** A modpack: its rules, and French and German for a Pokémon name and a biome. */
    private static FakeResources pack() {
        return new FakeResources()
                .file("modpack", RULES_FILE, RULES)
                .file("modpack", "cobblemon:lang/fr_fr.json", "{\"cobblemon.species.meowth.name\": \"Miaouss\"}")
                .file("modpack", "cobblemon:lang/de_de.json", "{\"cobblemon.species.meowth.name\": \"Mauzi\"}")
                .file("modpack", "minecraft:lang/fr_fr.json", "{\"biome.minecraft.plains\": \"Plaines\"}");
    }

    private static Map<String, String> englishTable() {
        Map<String, String> table = new HashMap<>();
        table.put("cobblemon.species.meowth.name", "Meowth");
        table.put("biome.minecraft.plains", "Plains");
        return table;
    }

    private static Map<String, String> mixed(FakeResources resources, List<String> languages) {
        Map<String, String> table = englishTable();
        assertSame(table, LanguageMixResources.mixed(table, resources, languages), "the game's own table, changed in place");
        return table;
    }

    @Test
    void aChoicePackSwitchesItsFamily() {
        Map<String, String> table = mixed(pack().file("french pokemon", CHOICES_FILE, "{\"pokemon\": \"fr_fr\"}"), ENGLISH_GAME);
        assertEquals(Map.of("cobblemon.species.meowth.name", "Miaouss", "biome.minecraft.plains", "Plains"), table);
    }

    @Test
    void choicePacksAddUp() {
        Map<String, String> table = mixed(pack()
                .file("french pokemon", CHOICES_FILE, "{\"pokemon\": \"fr_fr\"}")
                .file("french places", CHOICES_FILE, "{\"places\": \"fr_fr\"}"), ENGLISH_GAME);
        assertEquals(Map.of("cobblemon.species.meowth.name", "Miaouss", "biome.minecraft.plains", "Plaines"), table);
    }

    @Test
    void aPackAboveAnotherWinsAFamilyBothName() {
        Map<String, String> table = mixed(pack()
                .file("german pokemon", CHOICES_FILE, "{\"pokemon\": \"de_de\"}")
                .file("french pokemon", CHOICES_FILE, "{\"pokemon\": \"fr_fr\"}"), ENGLISH_GAME);
        assertEquals("Miaouss", table.get("cobblemon.species.meowth.name"));
    }

    @Test
    void aTextOfAPackAboveReplacesThatOfAPackBelow() {
        Map<String, String> table = mixed(pack()
                .file("french pokemon", CHOICES_FILE, "{\"pokemon\": \"fr_fr\"}")
                .file("corrections", "cobblemon:lang/fr_fr.json", "{\"cobblemon.species.meowth.name\": \"Miaouss bis\"}"), ENGLISH_GAME);
        assertEquals("Miaouss bis", table.get("cobblemon.species.meowth.name"));
    }

    @Test
    void withoutAChoiceNothingChanges() {
        assertEquals(englishTable(), mixed(pack(), ENGLISH_GAME));
    }

    @Test
    void aFamilyAlreadyInTheShownLanguageIsNotReadAgain() {
        // The shown language is the last of the list; the table stands for what the game loaded in it.
        Map<String, String> table = mixed(pack().file("french pokemon", CHOICES_FILE, "{\"pokemon\": \"fr_fr\"}"), List.of("en_us", "fr_fr"));
        assertEquals(englishTable(), table);
    }

    @Test
    void withNoLanguageInTheListEveryChoiceIsRead() {
        Map<String, String> table = mixed(pack().file("french pokemon", CHOICES_FILE, "{\"pokemon\": \"fr_fr\"}"), List.of());
        assertEquals("Miaouss", table.get("cobblemon.species.meowth.name"));
    }

    @Test
    void aFamilyTheRulesDoNotDefineIsIgnoredAndTheOthersAreMixed() {
        Map<String, String> table = mixed(pack().file("choices", CHOICES_FILE, "{\"quests\": \"fr_fr\", \"pokemon\": \"fr_fr\"}"), ENGLISH_GAME);
        assertEquals(Map.of("cobblemon.species.meowth.name", "Miaouss", "biome.minecraft.plains", "Plains"), table);
    }

    @Test
    void aChoiceFileThatIsNotValidIsIgnoredAndTheOthersAreRead() {
        Map<String, String> table = mixed(pack()
                .file("french pokemon", CHOICES_FILE, "{\"pokemon\": \"fr_fr\"}")
                .file("broken", CHOICES_FILE, "{\"places\": "), ENGLISH_GAME);
        assertEquals(Map.of("cobblemon.species.meowth.name", "Miaouss", "biome.minecraft.plains", "Plains"), table);
    }

    @Test
    void choicesWithoutRulesMixNothing() {
        FakeResources resources = new FakeResources()
                .file("modpack", "cobblemon:lang/fr_fr.json", "{\"cobblemon.species.meowth.name\": \"Miaouss\"}")
                .file("french pokemon", CHOICES_FILE, "{\"pokemon\": \"fr_fr\"}");
        assertEquals(englishTable(), mixed(resources, ENGLISH_GAME));
    }

    @Test
    void rulesThatAreNotValidMixNothing() {
        FakeResources resources = pack()
                .file("french pokemon", CHOICES_FILE, "{\"pokemon\": \"fr_fr\"}")
                .file("broken", RULES_FILE, "{\"rules\": [{\"family\": \"pokemon\", \"keys\": [\"(\"]}]}");
        assertEquals(englishTable(), mixed(resources, ENGLISH_GAME));
    }

    @Test
    void anEmptyLanguageFileIsSkippedAndTheOthersAreRead() {
        // The game's reader throws on an empty file where it reports any other malformed one.
        Map<String, String> table = mixed(pack()
                .file("french pokemon", CHOICES_FILE, "{\"pokemon\": \"fr_fr\"}")
                .file("broken", "broken:lang/fr_fr.json", ""), ENGLISH_GAME);
        assertEquals("Miaouss", table.get("cobblemon.species.meowth.name"));
    }

    @Test
    void aLanguageFileThatIsNotValidIsSkippedAndTheOthersAreRead() {
        Map<String, String> table = mixed(pack()
                .file("french pokemon", CHOICES_FILE, "{\"pokemon\": \"fr_fr\"}")
                .file("broken", "broken:lang/fr_fr.json", "{\"key\": \"text\","), ENGLISH_GAME);
        assertEquals("Miaouss", table.get("cobblemon.species.meowth.name"));
    }

    @Test
    void aPatternThatRunsAwayMixesNothing() {
        // Exponential on a key that ends otherwise: seconds per key without a limit.
        FakeResources resources = pack()
                .file("french", CHOICES_FILE, "{\"pokemon\": \"fr_fr\", \"places\": \"fr_fr\"}")
                .file("hostile", RULES_FILE, "{\"rules\": [{\"family\": \"places\", \"keys\": [\"(.*a){12}$\"]}, {\"family\": \"pokemon\"}]}")
                .file("hostile", "hostile:lang/fr_fr.json", "{\"" + "a".repeat(32) + "b\": \"text\"}");
        Map<String, String> table = assertTimeoutPreemptively(Duration.ofSeconds(10), () -> mixed(resources, ENGLISH_GAME));
        assertEquals(englishTable(), table);
    }

    @Test
    void aPatternThatNestsTooDeepMixesNothing() {
        FakeResources resources = pack()
                .file("french", CHOICES_FILE, "{\"pokemon\": \"fr_fr\", \"places\": \"fr_fr\"}")
                .file("hostile", RULES_FILE, "{\"rules\": [{\"family\": \"places\", \"keys\": [\"(a|b)*c\"]}, {\"family\": \"pokemon\"}]}")
                .file("hostile", "hostile:lang/fr_fr.json", "{\"" + "a".repeat(20_000) + "\": \"text\"}");
        Map<String, String> table = assertTimeoutPreemptively(Duration.ofSeconds(10), () -> mixed(resources, ENGLISH_GAME));
        assertEquals(englishTable(), table);
    }
}
