package io.lakio.wildcrest.companion.languagemix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringReader;
import java.time.Duration;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class FamilyRulesTest {

    private static final String RULES = """
            {"rules": [
              {"family": "places", "namespaces": ["travelerstitles"]},
              {"family": "places", "keys": ["^(biome|structure)\\\\."]},
              {"family": "dialogues", "namespaces": ["rctmod"], "keys": ["^dialogs\\\\."]},
              {"family": "pokemon", "namespaces": [".*cobble.*", "rctmod"]},
              {"family": "content", "keys": ["^(item|block)\\\\."]}
            ]}""";

    private static FamilyRules rules(String json) {
        return FamilyRules.parse(new StringReader(json));
    }

    @Test
    void theFirstRuleThatFitsGivesTheFamily() {
        FamilyRules rules = rules(RULES);
        // A biome of a Pokémon mod is a place: the places rule comes first.
        assertEquals(Optional.of("places"), rules.familyOf("cobblenav", "biome.minecraft.plains"));
        assertEquals(Optional.of("pokemon"), rules.familyOf("cobblenav", "gui.cobblenav.title"));
        assertEquals(Optional.of("pokemon"), rules.familyOf("cobblemon", "item.cobblemon.poke_ball"));
        assertEquals(Optional.of("content"), rules.familyOf("minecraft", "item.minecraft.stick"));
    }

    @Test
    void aRuleWithNamespacesAndKeysNeedsBoth() {
        FamilyRules rules = rules(RULES);
        assertEquals(Optional.of("dialogues"), rules.familyOf("rctmod", "dialogs.leader.intro"));
        assertEquals(Optional.of("pokemon"), rules.familyOf("rctmod", "gui.rctmod.card"));
        assertEquals(Optional.empty(), rules.familyOf("minecraft", "dialogs.leader.intro"));
    }

    @Test
    void aNamespacePatternFitsTheWholeNamespaceAndAKeyPatternAnywhere() {
        FamilyRules rules = rules(RULES);
        assertEquals(Optional.empty(), rules.familyOf("travelerstitles_extra", "title.one"));
        assertEquals(Optional.of("places"), rules.familyOf("travelerstitles", "title.one"));
        // The places rule anchors its pattern at the start of the key; one that does not fits in the middle.
        assertEquals(Optional.empty(), rules.familyOf("minecraft", "gui.biome.name"));
        FamilyRules anywhere = rules("{\"rules\": [{\"family\": \"places\", \"keys\": [\"biome\"]}]}");
        assertEquals(Optional.of("places"), anywhere.familyOf("minecraft", "gui.biome.name"));
    }

    @Test
    void aRuleWithNoConditionTakesEveryTextLeft() {
        FamilyRules rules = rules("""
                {"rules": [{"family": "content", "keys": ["^item\\\\."]}, {"family": "interface"}]}""");
        assertEquals(Optional.of("content"), rules.familyOf("minecraft", "item.minecraft.stick"));
        assertEquals(Optional.of("interface"), rules.familyOf("minecraft", "options.title"));
    }

    @Test
    void definesTheFamiliesItsRulesName() {
        FamilyRules rules = rules(RULES);
        assertTrue(rules.defines("pokemon"));
        assertFalse(rules.defines("interface"));
    }

    @Test
    void refusesWhatIsNotAListOfRulesAndSaysWhy() {
        assertMessage("not JSON", "{\"rules\": [");
        assertMessage("no \"rules\" list", "{\"families\": []}");
        assertMessage("rule 1 is not an object", "{\"rules\": [\"places\"]}");
        assertMessage("the family of rule 2 is not a text", "{\"rules\": [{\"family\": \"a\"}, {\"keys\": [\"x\"]}]}");
        assertMessage("\"Places\"", "{\"rules\": [{\"family\": \"Places\"}]}");
        assertMessage("\"keys\" of rule 1 is not a list", "{\"rules\": [{\"family\": \"a\", \"keys\": \"x\"}]}");
        assertMessage("\"namespaces\" of rule 1 is empty", "{\"rules\": [{\"family\": \"a\", \"namespaces\": []}]}");
        assertMessage("the pattern \"(\" in \"keys\" of rule 1", "{\"rules\": [{\"family\": \"a\", \"keys\": [\"(\"]}]}");
        assertMessage("a pattern in \"keys\" of rule 1 is not a text", "{\"rules\": [{\"family\": \"a\", \"keys\": [3]}]}");
    }

    @Test
    void aPatternThatRunsAwayIsStoppedAndNamed() {
        FamilyRules rules = rules("{\"rules\": [{\"family\": \"content\"}, {\"family\": \"places\", \"keys\": [\"(.*a){12}$\"]}]}");
        FamilyRules runaway = rules("{\"rules\": [{\"family\": \"places\", \"keys\": [\"(.*a){12}$\"]}]}");
        assertEquals(Optional.of("content"), rules.familyOf("minecraft", "a".repeat(32) + "b"));
        IllegalStateException stopped = assertTimeoutPreemptively(Duration.ofSeconds(10),
                () -> assertThrows(IllegalStateException.class, () -> runaway.familyOf("minecraft", "a".repeat(32) + "b")));
        assertTrue(stopped.getMessage().contains("rule 1") && stopped.getMessage().contains("places"), stopped.getMessage());
    }

    @Test
    void aPatternThatNestsTooDeepIsStoppedAndNamed() {
        FamilyRules rules = rules("{\"rules\": [{\"family\": \"places\", \"keys\": [\"(a|b)*c\"]}]}");
        IllegalStateException stopped = assertThrows(IllegalStateException.class, () -> rules.familyOf("minecraft", "a".repeat(20_000)));
        assertTrue(stopped.getMessage().contains("rule 1"), stopped.getMessage());
    }

    @Test
    void ordinaryPatternsOnALongKeyStayFarFromTheLimit() {
        String parts = "item|block|entity|effect|enchantment|spell|skill|attribute|painting|tooltip|description|container";
        FamilyRules rules = rules("{\"rules\": ["
                + "{\"family\": \"places\", \"keys\": [\"^(biome|structure|dimension)\\\\.\", \"^[a-z0-9_-]+\\\\.(biome|structure)\\\\.\"]},"
                + "{\"family\": \"dialogues\", \"keys\": [\"^(?!commands\\\\.|gui\\\\.)[a-z0-9_-]+\\\\.(advancements?|dialogs?|dialogue)\\\\.\", \"\\\\.(lore|journal)\\\\.\"]},"
                + "{\"family\": \"content\", \"keys\": [\"^(" + parts + ")\\\\.\"]},"
                + "{\"family\": \"interface\"}]}");
        String longKey = "config." + "some_mod.a_rather_long_section.".repeat(40) + "tooltip";
        assertEquals(Optional.of("interface"), rules.familyOf("some_mod", longKey));
    }

    private static void assertMessage(String expected, String json) {
        IllegalArgumentException refused = assertThrows(IllegalArgumentException.class, () -> rules(json), json);
        assertTrue(refused.getMessage().contains(expected), refused.getMessage());
    }
}
