package io.lakio.wildcrest.companion.cobbletracker;

import java.util.Optional;
import java.util.function.Function;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.contents.PlainTextContents;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Turns an announcement template that holds a {@link TranslationToken} into a message each player reads in
 * their own language (ADR-003). The token is swapped for one private-use character, CobbleTracker parses the
 * template's colors as usual, then that character's place takes the translated sentence, with the style
 * CobbleTracker gave it. The species and the biome go in as translated names, their English name as fallback.
 */
public final class TranslatedAnnouncement {

    /** Stands in for the token while CobbleTracker parses: one character, so even a gradient keeps it whole. */
    static final String MARKER = "\uE000";

    private static final Logger LOG = LoggerFactory.getLogger("Wildcrest Companion");

    private TranslatedAnnouncement() {
    }

    /**
     * @param template the template, CobbleTracker's placeholders already filled
     * @param parse CobbleTracker's own parsing of a template into a styled message
     * @param speciesId the species' id, {@code cobblemon:meowth}
     * @param speciesName the species' English name, shown when its key has no translation
     * @param biomeId the biome's id, {@code minecraft:plains}
     */
    public static MutableComponent parse(String template, Function<String, MutableComponent> parse,
                                         @Nullable String speciesId, @Nullable String speciesName, @Nullable String biomeId) {
        Optional<TranslationToken> found = TranslationToken.find(template);
        if (found.isEmpty()) {
            warnOnMalformedToken(template, template);
            return parse.apply(template);
        }
        TranslationToken token = found.get();
        String marked = token.replaceIn(template, MARKER);
        warnOnMalformedToken(marked, template);
        Component sentence = Component.translatable(token.key(),
                colored(species(speciesId, speciesName), token.speciesColor()),
                colored(biome(biomeId), token.biomeColor()));
        Placement placement = new Placement(sentence);
        MutableComponent message = placement.copy(parse.apply(marked));
        if (!placement.placed) {
            LOG.warn("CobbleTracker's parsing dropped the place of {} in the template \"{}\": the announcement is sent with the raw token",
                    token.key(), template);
            return parse.apply(template);
        }
        return message;
    }

    /** CobbleTracker shows an unknown tag as text: a second token, or one this pattern refuses, reaches the players raw. */
    private static void warnOnMalformedToken(String rest, String template) {
        if (rest.contains("<tr:")) {
            LOG.warn("the template \"{}\" holds a <tr: tag that is not its one valid token (<tr:key[:color][:color]>, the key in lower case): players see it raw",
                    template);
        }
    }

    private static MutableComponent species(@Nullable String speciesId, @Nullable String speciesName) {
        if (speciesId == null || speciesId.isBlank()) {
            LOG.warn("CobbleTracker recorded no species id for {}: its name stays in English", speciesName);
            return Component.literal(speciesName == null ? "" : speciesName);
        }
        return Component.translatableWithFallback(SpawnNames.speciesKey(speciesId), speciesName);
    }

    private static MutableComponent biome(@Nullable String biomeId) {
        if (biomeId == null || biomeId.isBlank()) {
            LOG.warn("CobbleTracker recorded no biome for this spawn: the announcement names none");
            return Component.literal("");
        }
        return Component.translatableWithFallback(SpawnNames.biomeKey(biomeId), SpawnNames.biomeFallback(biomeId));
    }

    private static MutableComponent colored(MutableComponent name, @Nullable String color) {
        if (color == null) {
            return name;
        }
        Optional<TextColor> parsed = TextColor.parseColor(color).result();
        if (parsed.isEmpty()) {
            LOG.warn("\"{}\" in an announcement token is not a color: the name keeps the sentence's", color);
            return name;
        }
        return name.withStyle(style -> style.withColor(parsed.get()));
    }

    /** Copies a parsed message, the sentence in the place of the first marker. */
    private static final class Placement {

        private final Component sentence;
        private boolean placed;

        Placement(Component sentence) {
            this.sentence = sentence;
        }

        MutableComponent copy(Component node) {
            MutableComponent copy;
            if (!placed && node.getContents() instanceof PlainTextContents plain && plain.text().contains(MARKER)) {
                String text = plain.text();
                int at = text.indexOf(MARKER);
                // The sentence and the text around it are children, so they take the node's style.
                copy = Component.empty().setStyle(node.getStyle());
                if (at > 0) {
                    copy.append(text.substring(0, at));
                }
                copy.append(sentence);
                if (at + MARKER.length() < text.length()) {
                    copy.append(text.substring(at + MARKER.length()));
                }
                placed = true;
            } else {
                copy = MutableComponent.create(node.getContents()).setStyle(node.getStyle());
            }
            for (Component sibling : node.getSiblings()) {
                copy.append(copy(sibling));
            }
            return copy;
        }
    }
}
