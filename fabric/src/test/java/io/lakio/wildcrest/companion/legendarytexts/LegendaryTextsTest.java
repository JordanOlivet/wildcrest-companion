package io.lakio.wildcrest.companion.legendarytexts;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.junit.jupiter.api.Test;

class LegendaryTextsTest {

    @Test
    void aTextWithoutATranslationShowsInEnglishAsItWasWritten() {
        for (String english : new String[] {"A Darkrai appears!", "3/16 soul jars offered", "Explosions: Blocked", "100% full", "50%s off"}) {
            assertEquals(english, LegendaryTexts.literal(english).getString());
        }
    }

    @Test
    void theKeyIsTheTextAndItsNumbersAreValues() {
        TranslatableContents text = translatable(LegendaryTexts.literal("3/16 soul jars offered"));
        assertEquals("wildcrest_companion.legendarymonuments.%s/%s soul jars offered", text.getKey());
        assertArrayEquals(new Object[] {"3", "16"}, text.getArgs());
    }

    @Test
    void whatFollowsALabelHasItsOwnKey() {
        TranslatableContents text = translatable(LegendaryTexts.literal("Explosions: Blocked"));
        assertEquals("wildcrest_companion.legendarymonuments.Explosions: %s", text.getKey());
        assertEquals("wildcrest_companion.legendarymonuments.Blocked", translatable((Component) text.getArgs()[0]).getKey());
    }

    /** The mod reads the names of its connector and of its pedestals' armor stands back in the server's language, to know them. */
    @Test
    void aNameTheModReadsBackStaysAsItIs() {
        for (String name : new String[] {"Teleport Platform Connector", "zekromsummon", "zekromsummon_shiny"}) {
            assertInstanceOf(PlainTextContents.class, LegendaryTexts.literal(name).getContents(), name);
        }
    }

    @Test
    void theNamesInATranslatedMessageAreTranslated() {
        TranslatableContents stone = translatable(LegendaryTexts.translatable("item.legendarymonuments.urn.stone.received", new Object[] {"Zap Stone"}));
        assertEquals("item.legendarymonuments.urn.stone.received", stone.getKey());
        assertEquals("wildcrest_companion.legendarymonuments.Zap Stone", translatable((Component) stone.getArgs()[0]).getKey());

        TranslatableContents update = translatable(LegendaryTexts.translatable("item.legendarymonuments.urn.update", new Object[] {"Mr. Mime", 3, 10}));
        assertEquals("cobblemon.species.mrmime.name", translatable((Component) update.getArgs()[0]).getKey());
        assertEquals("Mr. Mime", ((Component) update.getArgs()[0]).getString());
        assertEquals(3, update.getArgs()[1]);
    }

    private static TranslatableContents translatable(Component component) {
        return assertInstanceOf(TranslatableContents.class, component.getContents());
    }
}
