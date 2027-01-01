package io.lakio.wildcrest.companion.rarestay;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.Test;

/** Which Pokémon Cobblemon was about to remove stay. */
class RareStayTest {

    @Test
    void eachRareKindStays() {
        for (String label : new String[] {"legendary", "mythical", "ultra_beast", "paradox"}) {
            assertTrue(stays(3_601, true, "gen9", label), label);
        }
    }

    @Test
    void anyOtherPokemonLeaves() {
        assertFalse(stays(3_601, true));
        assertFalse(stays(3_601, true, "gen1", "starter"));
    }

    @Test
    void aRareOneLeavesAfterTenMinutes() {
        assertTrue(stays(11_999, true, "legendary"));
        assertFalse(stays(12_000, true, "legendary"));
    }

    @Test
    void oneThatIsNotWildFollowsCobblemonsRule() {
        assertFalse(stays(3_601, false, "legendary"));
    }

    @Test
    void aShinyOneOfAnyKindStaysAsLong() {
        assertTrue(RareStay.stays(11_999, true, true, label -> false));
        assertFalse(RareStay.stays(12_000, true, true, label -> false));
        assertFalse(RareStay.stays(3_601, false, true, label -> false));
    }

    private static boolean stays(int ticksLived, boolean wild, String... labels) {
        return RareStay.stays(ticksLived, wild, false, Set.of(labels)::contains);
    }
}
