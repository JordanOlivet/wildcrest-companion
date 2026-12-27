package io.lakio.wildcrest.companion.charmkiln;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Charm's recipe book types, and the clicks Charm's kiln does not count. */
class CharmKilnTest {

    @Test
    void charmsTypesAreAddedInItsOrderWhenItHasNotStarted() {
        assertEquals(List.of("woodcutter", "kiln"), CharmKiln.completed(List.of()));
        assertEquals(List.of("woodcutter", "kiln"), CharmKiln.completed(List.of("woodcutter")));
    }

    @Test
    void nothingIsAddedTwice() {
        // Twice in the list, Charm would add two values of one name to the enum.
        assertEquals(List.of("woodcutter", "kiln", "other"), CharmKiln.completed(List.of("woodcutter", "kiln", "other")));
        assertEquals(List.of("kiln", "woodcutter"), CharmKiln.completed(List.of("kiln")));
    }

    @Test
    void charmsOwnListIsLeftAsItIs() {
        List<String> charms = new ArrayList<>();
        CharmKiln.completed(charms);
        assertEquals(List.of(), charms);
    }

    @Test
    void onlyAShiftClickOnAFiredItemIsMissed() {
        assertTrue(CharmKiln.missedByCharm(2, true, true));
        assertFalse(CharmKiln.missedByCharm(2, false, true), "Charm counts a plain click itself");
        assertFalse(CharmKiln.missedByCharm(2, true, false), "nothing fired");
        assertFalse(CharmKiln.missedByCharm(0, true, true), "the slot of what is to fire");
    }
}
