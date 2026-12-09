package io.lakio.wildcrest.companion.languagemix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringReader;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class LanguageChoicesTest {

    private static Map<String, String> choices(String json) {
        return LanguageChoices.parse(new StringReader(json));
    }

    @Test
    void readsTheLanguageOfEachFamilyInTheFilesOrder() {
        Map<String, String> choices = choices("{\"pokemon\": \"fr_fr\", \"places\": \"en_us\"}");
        assertEquals(Map.of("pokemon", "fr_fr", "places", "en_us"), choices);
        assertEquals(List.of("pokemon", "places"), List.copyOf(choices.keySet()));
    }

    @Test
    void anEmptyObjectChoosesNothing() {
        assertTrue(choices("{}").isEmpty());
    }

    @Test
    void refusesWhatIsNotFamiliesAndLanguageCodesAndSaysWhy() {
        assertMessage("not JSON", "{\"pokemon\": ");
        assertMessage("not an object", "[\"pokemon\"]");
        assertMessage("the family \"Pokemon\"", "{\"Pokemon\": \"fr_fr\"}");
        assertMessage("the language of \"pokemon\", 3,", "{\"pokemon\": 3}");
        // A language code becomes a part of a resource path: no upper case, no separator.
        assertMessage("the language of \"pokemon\", \"fr_FR\"", "{\"pokemon\": \"fr_FR\"}");
        assertMessage("the language of \"pokemon\", \"../fr_fr\"", "{\"pokemon\": \"../fr_fr\"}");
        assertMessage("the language of \"pokemon\", \"\"", "{\"pokemon\": \"\"}");
    }

    private static void assertMessage(String expected, String json) {
        IllegalArgumentException refused = assertThrows(IllegalArgumentException.class, () -> choices(json), json);
        assertTrue(refused.getMessage().contains(expected), refused.getMessage());
    }
}
