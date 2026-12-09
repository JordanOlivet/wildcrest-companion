package io.lakio.wildcrest.companion.languagemix;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.Reader;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/** What one resource pack chooses (ADR-004): the language its families of text are read in. */
public final class LanguageChoices {

    /** A language code as the game names its files: {@code fr_fr}. It becomes a part of a resource path. */
    private static final Pattern LANGUAGE = Pattern.compile("[a-z0-9_]+");

    private LanguageChoices() {
    }

    /**
     * @param json {@code {"pokemon": "fr_fr", "places": "en_us"}}
     * @return the language of each family, in the file's order
     * @throws IllegalArgumentException when the text is not that, its message says what is wrong
     */
    public static Map<String, String> parse(Reader json) {
        JsonElement root;
        try {
            root = JsonParser.parseReader(json);
        } catch (JsonParseException malformed) {
            throw new IllegalArgumentException("not JSON: " + malformed.getMessage(), malformed);
        }
        if (!root.isJsonObject()) {
            throw new IllegalArgumentException("not an object of families and their language");
        }
        Map<String, String> languageByFamily = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> choice : root.getAsJsonObject().entrySet()) {
            String family = choice.getKey();
            JsonElement language = choice.getValue();
            if (!FamilyRules.FAMILY.matcher(family).matches()) {
                throw new IllegalArgumentException("the family \"" + family + "\" is not lower case letters, digits and _");
            }
            if (!language.isJsonPrimitive() || !language.getAsJsonPrimitive().isString()
                    || !LANGUAGE.matcher(language.getAsString()).matches()) {
                throw new IllegalArgumentException("the language of \"" + family + "\", " + language + ", is not a language code such as \"fr_fr\"");
            }
            languageByFamily.put(family, language.getAsString());
        }
        return languageByFamily;
    }
}
