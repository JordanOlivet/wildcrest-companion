package io.lakio.wildcrest.companion.witcheryfaults;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** The hour a mandrake reads, what each vampire level asks for, and the slot of an item. */
class WitcheryFaultsTest {

    @Test
    void theFirstDayIsReadAsItIs() {
        assertEquals(0, WitcheryFaults.hourOf(0));
        assertEquals(23_999, WitcheryFaults.hourOf(23_999));
    }

    @Test
    void anyOtherDayHasTheSameHours() {
        assertEquals(0, WitcheryFaults.hourOf(24_000));
        assertEquals(6_000, WitcheryFaults.hourOf(5 * 24_000 + 6_000));
        // Past some 89,000 days, the time no longer fits an int.
        assertEquals(18_000, WitcheryFaults.hourOf(100_000L * 24_000 + 18_000));
    }

    @Test
    void aTimeSetBelowZeroIsAnHourToo() {
        assertEquals(23_000, WitcheryFaults.hourOf(-1_000));
    }

    @Test
    void theForgottenLevelJoinsTheOthers() {
        Map<Integer, String> shipped = Map.of(3, "five villagers", 4, "a night");
        Map<Integer, String> completed = WitcheryFaults.completed(shipped, () -> "the first page");
        assertEquals(Map.of(2, "the first page", 3, "five villagers", 4, "a night"), completed);
        assertEquals(2, shipped.size(), "the given table is left as it is");
        assertEquals(2, List.copyOf(completed.keySet()).get(0), "the levels stay in order");
    }

    @Test
    void aWitcheryThatFillsTheGapKeepsItsAnswer() {
        Map<Integer, String> shipped = Map.of(2, "its own", 3, "five villagers");
        assertSame(shipped, WitcheryFaults.completed(shipped, () -> {
            throw new AssertionError("nothing to make");
        }));
    }

    /** Two swords of the same kind, one in each hand, are equal: the one that breaks is the one damaged. */
    @Test
    void theSlotIsThatOfTheVeryItem() {
        String main = new String("sword");
        String off = new String("sword");
        Map<Integer, String> held = Map.of(0, main, 1, off);
        Integer[] slots = {0, 1, 2};
        assertEquals(1, WitcheryFaults.slotOf(off, slots, held::get));
        assertEquals(0, WitcheryFaults.slotOf(main, slots, held::get));
        assertNull(WitcheryFaults.slotOf("helmet", slots, held::get));
    }
}
