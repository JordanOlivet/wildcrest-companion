package io.lakio.wildcrest.companion.attributes;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.Test;

/** The sources run in turn; one whose mod no longer matches its stub is dropped, the others go on. */
class RestoredModifiersTest {

    @Test
    void everySourceRunsInTurn() {
        List<String> calls = new ArrayList<>();
        RestoredModifiers restored = new RestoredModifiers(List.of(source("TieredZ", calls, false), source("Thermoo", calls, false)));
        restored.addTo(null, (attribute, modifier, slots) -> calls.add("added"));
        assertEquals(List.of("TieredZ", "added", "Thermoo", "added"), calls);
    }

    @Test
    void aSourceThatNoLongerLinksIsDroppedAndTheOthersGoOn() {
        List<String> calls = new ArrayList<>();
        ModifierSource broken = source("TieredZ", calls, true);
        ModifierSource thermoo = source("Thermoo", calls, false);
        RestoredModifiers restored = new RestoredModifiers(List.of(broken, thermoo));
        restored.addTo(null, (attribute, modifier, slots) -> { });
        restored.addTo(null, (attribute, modifier, slots) -> { });
        // Tried once, then left out: a mismatch would otherwise throw on every item of every frame.
        assertEquals(List.of("TieredZ", "Thermoo", "Thermoo"), calls);
        assertEquals(List.of(thermoo), restored.sources());
    }

    private static ModifierSource source(String name, List<String> calls, boolean unlinked) {
        return new ModifierSource() {
            @Override
            public String name() {
                return name;
            }

            @Override
            public void addTo(ItemStack stack, ModifierSink sink) {
                calls.add(name);
                if (unlinked) {
                    throw new NoSuchMethodError("draylar.tiered.api.ModifierUtils.getAttributeId");
                }
                sink.add(null, null, null);
            }
        };
    }
}
