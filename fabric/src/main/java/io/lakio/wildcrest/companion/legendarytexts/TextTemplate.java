package io.lakio.wildcrest.companion.legendarytexts;

import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * An English text as a template one translation can serve (ADR-016): each number, and the player's name, is a value
 * ({@code 3/16 soul jars offered} gives {@code %s/%s soul jars offered}), and what follows a label is a text of its own
 * ({@code Objective: Win Calyrex over.} gives {@code Objective: %s}).
 *
 * @param template the text with {@code %s} in the place of each value: the end of its translation key
 * @param values a {@code String}, or a {@code TextTemplate} for what follows a label
 * @param english the text as the mod wrote it
 */
public record TextTemplate(String template, List<Object> values, String english) {

    private static final String LABEL_END = ": ";

    /** The phone's refusal ends with the name of the missing item, which the game already gives in the player's language. */
    private static final String MISSING_ITEM = "You don't have ";

    /** Of a sentence, not of a label: {@code The Icerend Seal Weakens. Progress: 3/8} stays one text. */
    private static final String SENTENCE_MARKS = ".!?,";

    private static final char FORMATTING = '§';

    public static TextTemplate of(String english, @Nullable String playerName) {
        List<Object> values = new ArrayList<>();
        StringBuilder template = new StringBuilder();
        int labelled = labelled(english);
        scan(labelled < 0 ? english : english.substring(0, labelled), playerName, template, values);
        if (labelled >= 0) {
            template.append("%s");
            values.add(of(english.substring(labelled), playerName));
        }
        return new TextTemplate(template.toString(), List.copyOf(values), english);
    }

    /** Where the text after a label starts, -1 without a label. */
    private static int labelled(String english) {
        if (english.startsWith(MISSING_ITEM) && english.length() > MISSING_ITEM.length()
                && Character.isUpperCase(english.codePointAt(MISSING_ITEM.length()))) {
            return MISSING_ITEM.length();
        }
        int end = english.indexOf(LABEL_END);
        if (end < 0 || english.substring(end + LABEL_END.length()).isBlank()
                || english.chars().limit(end).anyMatch(character -> SENTENCE_MARKS.indexOf(character) >= 0)) {
            return -1;
        }
        return end + LABEL_END.length();
    }

    private static void scan(String text, @Nullable String playerName, StringBuilder template, List<Object> values) {
        int at = 0;
        while (at < text.length()) {
            int next = at + 1;
            if (playerName != null && isNameAt(text, playerName, at)) {
                next = at + playerName.length();
                template.append("%s");
                values.add(playerName);
            } else if (text.charAt(at) == FORMATTING) {
                // The character after it is a colour or a style, a digit included.
                next = Math.min(at + 2, text.length());
                template.append(text, at, next);
            } else if (isDigit(text.charAt(at))) {
                while (next < text.length() && isDigit(text.charAt(next))) {
                    next++;
                }
                template.append("%s");
                values.add(text.substring(at, next));
            } else {
                template.append(text.charAt(at));
            }
            at = next;
        }
    }

    /** Not inside a word: for a player named {@code Mus}, {@code Mustard} stays whole. */
    private static boolean isNameAt(String text, String playerName, int at) {
        int end = at + playerName.length();
        return !playerName.isEmpty() && text.startsWith(playerName, at)
                && (at == 0 || !Character.isLetterOrDigit(text.codePointBefore(at)))
                && (end == text.length() || !Character.isLetterOrDigit(text.codePointAt(end)));
    }

    private static boolean isDigit(char character) {
        return character >= '0' && character <= '9';
    }
}
