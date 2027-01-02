package io.lakio.wildcrest.companion.legendarytexts;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.List;

/** Gives the English titles and descriptions of Legendary Monuments' advancements their translation keys, in the data the game is about to read (ADR-016). */
public final class AdvancementTexts {

    public static final String NAMESPACE = "legendarymonuments";

    private AdvancementTexts() {
    }

    /** Changes the advancement in place. @return how many texts got a key */
    public static int makeTranslatable(JsonElement advancement) {
        if (!(advancement instanceof JsonObject root) || !(root.get("display") instanceof JsonObject display)) {
            return 0;
        }
        int changed = 0;
        for (String part : List.of("title", "description")) {
            JsonElement text = display.get(part);
            if (text instanceof JsonPrimitive plain && plain.isString()) {
                display.add(part, translatable(new JsonObject(), plain.getAsString()));
                changed++;
            } else if (text instanceof JsonObject styled && styled.get("text") instanceof JsonPrimitive plain) {
                styled.remove("text");
                translatable(styled, plain.getAsString());
                changed++;
            }
        }
        return changed;
    }

    /** The whole text is the key, its numbers included: the data has no value to give. */
    private static JsonObject translatable(JsonObject component, String english) {
        component.addProperty("translate", LegendaryTexts.KEY_PREFIX + english);
        component.addProperty("fallback", LegendaryTexts.fallback(english));
        return component;
    }
}
