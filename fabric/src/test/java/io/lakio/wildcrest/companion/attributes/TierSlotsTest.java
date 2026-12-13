package io.lakio.wildcrest.companion.attributes;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** TieredZ's slot rule, answered for every slot at once: slots are plain strings here. */
class TierSlotsTest {

    private static final Set<String> SWORD_PREFERS = Set.of("mainhand");

    @Test
    void anOptionalSlotActsOnlyWhereTheItemPrefersIt() {
        // A legendary sword's tier names the main hand as optional: in the off hand it gives nothing.
        assertEquals(List.of("mainhand"), TierSlots.acting(null, new String[] {"mainhand", "offhand"}, SWORD_PREFERS::contains));
    }

    @Test
    void aRequiredSlotActsWhateverTheItemPrefers() {
        assertEquals(List.of("chest"), TierSlots.acting(new String[] {"chest"}, null, SWORD_PREFERS::contains));
    }

    @Test
    void requiredSlotsComeFirstAndEachSlotOnce() {
        // A slot named twice gives the same modifier id twice, which Mekanism's event would refuse the second time anyway.
        assertEquals(List.of("head", "mainhand"),
                TierSlots.acting(new String[] {"head", "head"}, new String[] {"mainhand", "head"}, SWORD_PREFERS::contains));
    }

    @Test
    void noSlotsGiveNothing() {
        assertEquals(List.of(), TierSlots.acting(null, null, SWORD_PREFERS::contains));
        assertEquals(List.of(), TierSlots.acting(new String[0], new String[] {"offhand"}, SWORD_PREFERS::contains));
    }
}
