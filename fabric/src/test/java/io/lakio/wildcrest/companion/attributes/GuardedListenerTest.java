package io.lakio.wildcrest.companion.attributes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The listener inside Mekanism's event: a mismatch with Mekanism stops it, and never reaches the game. */
class GuardedListenerTest {

    @Test
    void eachEventReachesTheBody() {
        List<String> seen = new ArrayList<>();
        GuardedListener<String> listener = new GuardedListener<>("Mekanism Fabricated 10.7.19", seen::add);
        listener.accept("sword");
        listener.accept("chestplate");
        assertEquals(List.of("sword", "chestplate"), seen);
        assertFalse(listener.stopped());
    }

    @Test
    void aMismatchWithMekanismStopsTheListenerWithoutThrowing() {
        List<String> seen = new ArrayList<>();
        GuardedListener<String> listener = new GuardedListener<>("Mekanism Fabricated 10.7.19", event -> {
            seen.add(event);
            throw new NoSuchMethodError("mekanism.neoshim.neoforge.event.ItemAttributeModifierEvent.addModifier");
        });
        listener.accept("sword");
        listener.accept("chestplate");
        // Tried once, then left out: the error would otherwise stop every tick and every frame.
        assertEquals(List.of("sword"), seen);
        assertTrue(listener.stopped());
    }

    @Test
    void anyOtherErrorIsNotHidden() {
        // Only a mismatch with a mod's classes is the guard's to catch: a bug of this mod must still show.
        GuardedListener<String> listener = new GuardedListener<>("Mekanism Fabricated 10.7.19", event -> {
            throw new IllegalStateException("a bug of this mod");
        });
        assertThrows(IllegalStateException.class, () -> listener.accept("sword"));
        assertFalse(listener.stopped());
    }
}
