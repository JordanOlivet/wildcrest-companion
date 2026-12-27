package io.lakio.wildcrest.companion.mountseats;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import org.junit.jupiter.api.Test;

/** Which lists of seats need Cobblemon's constructor to name them. */
class MountSeatsTest {

    @Test
    void anUnnamedSeatNeedsAName() {
        assertTrue(needNames(""));
        assertTrue(needNames("seat_1", ""));
        assertTrue(needNames("", "seat_2"));
    }

    @Test
    void namedSeatsAndNoSeatAreLeftAlone() {
        assertFalse(needNames("seat_1", "seat_2"));
        assertFalse(needNames());
    }

    @Test
    void aNullNameIsLeftAlone() {
        // Cobblemon's constructor throws on it, and a species file must not stop the server through this patch.
        assertFalse(needNames("", null));
        assertFalse(needNames(null, ""));
    }

    private static boolean needNames(String... names) {
        List<String> seats = Arrays.asList(names);
        return MountSeats.needNames(seats, Function.identity());
    }
}
