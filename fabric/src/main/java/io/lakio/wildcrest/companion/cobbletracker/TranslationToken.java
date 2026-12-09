package io.lakio.wildcrest.companion.cobbletracker;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jetbrains.annotations.Nullable;

/**
 * A {@code <tr:key>} token in a CobbleTracker announcement template (ADR-003): the template's sentence, to be
 * shown in each player's language. Its translation takes the species as {@code %1$s} and the biome as
 * {@code %2$s}; up to two colors after the key, {@code <tr:key:white:green>}, style them. A color is a
 * formatting name or {@code #RRGGBB}. One token per template.
 *
 * @param start the index of the token's first character in the template
 * @param end the index after its last character
 * @param key the translation key
 * @param speciesColor the species' color, or null for the sentence's own
 * @param biomeColor the biome's color, or null for the sentence's own
 */
public record TranslationToken(int start, int end, String key, @Nullable String speciesColor, @Nullable String biomeColor) {

    private static final Pattern TOKEN = Pattern.compile("<tr:([a-z0-9_.-]+)(?::([#A-Za-z0-9_]+))?(?::([#A-Za-z0-9_]+))?>");

    /** The first token of the template, if it has one. */
    public static Optional<TranslationToken> find(String template) {
        Matcher match = TOKEN.matcher(template);
        if (!match.find()) {
            return Optional.empty();
        }
        return Optional.of(new TranslationToken(match.start(), match.end(), match.group(1), match.group(2), match.group(3)));
    }

    /** The template with the token replaced by the given text. */
    public String replaceIn(String template, String replacement) {
        return template.substring(0, start) + replacement + template.substring(end);
    }
}
