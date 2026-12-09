package io.lakio.wildcrest.companion.cobbletracker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TranslationTokenTest {

    @Test
    void findsTheKeyAndTheTwoColors() {
        String template = "<#E040FB><tr:wildcrest.cobbletracker.galarian.chat:white:#55FF55></#E040FB>";
        TranslationToken token = TranslationToken.find(template).orElseThrow();
        assertEquals("wildcrest.cobbletracker.galarian.chat", token.key());
        assertEquals("white", token.speciesColor());
        assertEquals("#55FF55", token.biomeColor());
        assertEquals("<tr:wildcrest.cobbletracker.galarian.chat:white:#55FF55>", template.substring(token.start(), token.end()));
    }

    @Test
    void colorsAreOptional() {
        TranslationToken bare = TranslationToken.find("<tr:a.b>").orElseThrow();
        assertEquals("a.b", bare.key());
        assertNull(bare.speciesColor());
        assertNull(bare.biomeColor());
        TranslationToken one = TranslationToken.find("<tr:a.b:aqua>").orElseThrow();
        assertEquals("aqua", one.speciesColor());
        assertNull(one.biomeColor());
    }

    @Test
    void aTemplateWithoutTokenHasNone() {
        assertTrue(TranslationToken.find("<white>A wild</white> <aqua>%species%</aqua>").isEmpty());
        assertTrue(TranslationToken.find("<tr:Upper.Case>").isEmpty());
        assertTrue(TranslationToken.find("<tr:>").isEmpty());
    }

    @Test
    void replacesOnlyTheTokenItself() {
        String template = "<gold><tr:a.b:white></gold>%location%";
        TranslationToken token = TranslationToken.find(template).orElseThrow();
        assertEquals("<gold>X</gold>%location%", token.replaceIn(template, "X"));
    }
}
