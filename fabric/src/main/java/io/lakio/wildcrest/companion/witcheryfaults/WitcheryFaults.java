package io.lakio.wildcrest.companion.witcheryfaults;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/** The rules the patches of Witchery's faults give back (ADR-017), free of the game. */
public final class WitcheryFaults {

    private static final long DAY = 24_000L;

    private WitcheryFaults() {
    }

    /** The hour of the day, from 0 to 23,999, of a time counted since the world began. */
    public static long hourOf(long dayTime) {
        return Math.floorMod(dayTime, DAY);
    }

    /**
     * What each vampire level asks for, with the forgotten level. The given table is left as it is, and a Witchery that
     * fills the gap itself keeps its own answer.
     */
    public static <R> Map<Integer, R> completed(Map<Integer, R> requirements, Supplier<R> forgotten) {
        if (requirements.containsKey(WitcheryFaultsContract.FORGOTTEN_LEVEL)) {
            return requirements;
        }
        Map<Integer, R> completed = new LinkedHashMap<>();
        completed.put(WitcheryFaultsContract.FORGOTTEN_LEVEL, forgotten.get());
        completed.putAll(requirements);
        return completed;
    }

    /** The slot that holds this very item, not one equal to it; null when none does. */
    public static <S, I> S slotOf(I item, S[] slots, Function<S, I> held) {
        for (S slot : slots) {
            if (held.apply(slot) == item) {
                return slot;
            }
        }
        return null;
    }
}
