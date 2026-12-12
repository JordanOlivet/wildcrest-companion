package io.lakio.wildcrest.companion.starterkit;

import java.util.Optional;
import net.minecraft.locale.Language;

/** The game's table of texts in the player's language, as {@link StarterKitTexts} reads it. */
public final class GameTexts implements StarterKitTexts.Texts {

    public static final GameTexts INSTANCE = new GameTexts();

    private GameTexts() {
    }

    @Override
    public Optional<String> find(String key) {
        Language language = Language.getInstance();
        return language.has(key) ? Optional.of(language.getOrDefault(key)) : Optional.empty();
    }
}
