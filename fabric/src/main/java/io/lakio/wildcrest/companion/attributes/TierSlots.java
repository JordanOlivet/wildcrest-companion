package io.lakio.wildcrest.companion.attributes;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * The equipment slots where one of a tier's attributes acts, by TieredZ 1.3.7's own rule (ADR-007): a required
 * slot always, an optional slot only when it is the item's preferred one (a sword's main hand, a helmet's head).
 * TieredZ asks the rule slot by slot; Mekanism's event takes every slot at once, so the rule is answered for all.
 */
public final class TierSlots {

    private TierSlots() {
    }

    /** Each slot once, required ones first; {@code null} stands for none, as TieredZ's data files leave it. */
    public static <S> List<S> acting(S[] required, S[] optional, Predicate<S> preferred) {
        List<S> slots = new ArrayList<>();
        if (required != null) {
            for (S slot : required) {
                if (!slots.contains(slot)) {
                    slots.add(slot);
                }
            }
        }
        if (optional != null) {
            for (S slot : optional) {
                if (!slots.contains(slot) && preferred.test(slot)) {
                    slots.add(slot);
                }
            }
        }
        return slots;
    }
}
