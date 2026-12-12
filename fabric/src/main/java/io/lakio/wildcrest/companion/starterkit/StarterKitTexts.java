package io.lakio.wildcrest.companion.starterkit;

import java.util.Locale;
import java.util.Optional;

/**
 * The texts of Starter Kit's kit chooser in the player's language (ADR-006). Each text has a translation key
 * a modpack's resource packs may fill; a text whose key the game's language lacks stays as the server's kit
 * files or the chooser's config write it.
 */
public final class StarterKitTexts {

    static final String PREFIX = "wildcrest_companion.starter_kit.";

    /** The game's table of texts in the player's language, or a stand-in in the tests. */
    @FunctionalInterface
    public interface Texts {
        Optional<String> find(String key);
    }

    private StarterKitTexts() {
    }

    /** The key of a kit's text: its file name, lowered as Starter Kit lowers it, then one part. */
    static String key(String kitName, String part) {
        StringBuilder key = new StringBuilder(PREFIX);
        for (char lowered : kitName.toLowerCase(Locale.ROOT).toCharArray()) {
            // Starter Kit lowers the description's kit name in the player's locale: Turkish's dotless i is an i.
            char character = lowered == '\u0131' ? 'i' : lowered;
            boolean allowed = character >= 'a' && character <= 'z' || character >= '0' && character <= '9'
                    || character == '_' || character == '.' || character == '-';
            key.append(allowed ? character : '_');
        }
        return key.append('.').append(part).toString();
    }

    public static String name(String kitName, String shown, Texts texts) {
        return texts.find(key(kitName, "name")).orElse(shown);
    }

    public static String description(String kitName, String shown, Texts texts) {
        return texts.find(key(kitName, "description")).orElse(shown);
    }

    /** The sentence above the chooser; Starter Kit puts the player's name in place of its {@code %s} afterwards. */
    public static String chooseText(String shown, Texts texts) {
        return texts.find(PREFIX + "choose").orElse(shown);
    }

    public static String button(String shown, Texts texts) {
        return texts.find(PREFIX + "button").orElse(shown);
    }
}
