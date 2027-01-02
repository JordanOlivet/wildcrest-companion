package io.lakio.wildcrest.companion.legendarytexts;

import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jetbrains.annotations.Nullable;

/**
 * Gives an English text that Legendary Monuments writes in its code a translation key made of that text (ADR-016). The
 * modpack's resource packs hold the translations; a text without one shows in English, as the mod wrote it.
 */
public final class LegendaryTexts {

    static final String KEY_PREFIX = "wildcrest_companion.legendarymonuments.";

    /** The message whose first value is the name of a defeated Pokémon, of any species. */
    private static final String URN_UPDATE = "item.legendarymonuments.urn.update";

    /** The mod knows its connector by this name, read in the server's language: translated, no platform links in single player. */
    private static final String CONNECTOR = "Teleport Platform Connector";

    private LegendaryTexts() {
    }

    /** In the place of {@code Component.literal}. */
    public static MutableComponent literal(String english) {
        return english.equals(CONNECTOR) ? Component.literal(english) : text(english, null);
    }

    public static MutableComponent text(String english, @Nullable String playerName) {
        return component(TextTemplate.of(english, playerName));
    }

    /** In the place of {@code Component.translatable}: the mod's own key, but English names among its values. */
    public static MutableComponent translatable(String key, Object[] values) {
        Object[] translated = values.clone();
        for (int i = 0; i < translated.length; i++) {
            if (translated[i] instanceof String name) {
                translated[i] = key.equals(URN_UPDATE) ? species(name) : literal(name);
            }
        }
        return Component.translatable(key, translated);
    }

    /** For a text the mod draws as it is, without a component. */
    public static String drawn(String english) {
        return literal(english).getString();
    }

    private static MutableComponent component(TextTemplate text) {
        Object[] values = text.values().stream()
                .map(value -> value instanceof TextTemplate nested ? component(nested) : value).toArray();
        return Component.translatableWithFallback(KEY_PREFIX + text.template(), fallback(text.english()), values);
    }

    /** The game reads a fallback as a template too. */
    static String fallback(String english) {
        return english.replace("%", "%%");
    }

    /** Cobblemon's own key: {@code Mr. Mime} gives {@code cobblemon.species.mrmime.name}. */
    private static MutableComponent species(String name) {
        String path = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
        return Component.translatableWithFallback("cobblemon.species." + path + ".name", fallback(name));
    }
}
