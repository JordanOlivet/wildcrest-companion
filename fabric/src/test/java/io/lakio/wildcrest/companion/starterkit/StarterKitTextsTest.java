package io.lakio.wildcrest.companion.starterkit;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class StarterKitTextsTest {

    private static final StarterKitTexts.Texts FRENCH = key -> Optional.ofNullable(Map.of(
            "wildcrest_companion.starter_kit.knight.name", "Chevalier",
            "wildcrest_companion.starter_kit.knight.description", "Masse, bouclier et plates.",
            "wildcrest_companion.starter_kit.choose", "Choisis ta voie, %s.",
            "wildcrest_companion.starter_kit.button", "Choisir ce kit").get(key));

    private static final StarterKitTexts.Texts NONE = key -> Optional.empty();

    @Test
    void aKitsKeysComeFromItsFileName() {
        assertEquals("wildcrest_companion.starter_kit.knight.name", StarterKitTexts.key("knight", "name"));
        // Starter Kit keeps the name as the server sent it and lowers it for its descriptions: the key does the same.
        assertEquals("wildcrest_companion.starter_kit.knight.description", StarterKitTexts.key("Knight", "description"));
        // A character a translation key should not hold becomes an underscore.
        assertEquals("wildcrest_companion.starter_kit.night_watch.name", StarterKitTexts.key("Night Watch", "name"));
    }

    @Test
    void aNameLoweredInTurkishGivesTheSameKey() {
        // Starter Kit lowers the description's kit name in the player's locale: in Turkish "Iron" becomes "ıron".
        assertEquals(StarterKitTexts.key("Iron", "description"), StarterKitTexts.key("ıron", "description"));
    }

    @Test
    void aTranslatedTextReplacesTheServersOne() {
        assertEquals("Chevalier", StarterKitTexts.name("knight", "Knight", FRENCH));
        assertEquals("Masse, bouclier et plates.", StarterKitTexts.description("knight", "Mace, shield and plate.", FRENCH));
        assertEquals("Choisis ta voie, %s.", StarterKitTexts.chooseText("Choose your path, %s.", FRENCH));
        assertEquals("Choisir ce kit", StarterKitTexts.button("Choose Starter Kit", FRENCH));
    }

    @Test
    void aTextWithoutTranslationStaysAsTheServerOrTheConfigWritesIt() {
        assertEquals("Wizard", StarterKitTexts.name("wizard", "Wizard", FRENCH));
        assertEquals("A staff.", StarterKitTexts.description("wizard", "A staff.", FRENCH));
        assertEquals("Choose your path, %s.", StarterKitTexts.chooseText("Choose your path, %s.", NONE));
        assertEquals("Choose Starter Kit", StarterKitTexts.button("Choose Starter Kit", NONE));
    }
}
