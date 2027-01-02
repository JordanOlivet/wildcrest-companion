package io.lakio.wildcrest.companion.legendarytexts;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

class AdvancementTextsTest {

    @Test
    void anEnglishTextGetsItsKeyAndKeepsItsStyle() {
        JsonElement advancement = JsonParser.parseString("""
                {"display": {"title": {"text": "Heart of Gold", "color": "gold"}, "description": "Summon Ho-Oh", "frame": "task"}}""");
        assertEquals(2, AdvancementTexts.makeTranslatable(advancement));
        assertEquals(JsonParser.parseString("""
                {"display": {
                  "title": {"color": "gold", "translate": "wildcrest_companion.legendarymonuments.Heart of Gold", "fallback": "Heart of Gold"},
                  "description": {"translate": "wildcrest_companion.legendarymonuments.Summon Ho-Oh", "fallback": "Summon Ho-Oh"},
                  "frame": "task"}}"""), advancement);
    }

    @Test
    void aTextWithItsOwnKeyAndAnAdvancementWithoutDisplayStay() {
        for (String json : new String[] {"{\"display\": {\"title\": {\"translate\": \"a.key\"}, \"description\": {\"translate\": \"b.key\"}}}", "{}", "[]"}) {
            JsonElement advancement = JsonParser.parseString(json);
            assertEquals(0, AdvancementTexts.makeTranslatable(advancement));
            assertEquals(JsonParser.parseString(json), advancement);
        }
    }
}
