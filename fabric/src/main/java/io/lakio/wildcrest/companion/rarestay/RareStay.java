package io.lakio.wildcrest.companion.rarestay;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Which Pokémon Cobblemon's despawn rule must leave in the world a while longer (ADR-015). */
public final class RareStay {

    /** Ten minutes: the time to read CobbleTracker's announcement and to cross the distance. */
    static final int STAY_TICKS = 12_000;

    /** Cobblemon's labels of the kinds CobbleTracker draws. */
    static final List<String> LABELS = List.of("legendary", "mythical", "ultra_beast", "paradox");

    private static final Logger LOG = LoggerFactory.getLogger("Wildcrest Companion");
    private static final AtomicBoolean KEPT = new AtomicBoolean();

    private RareStay() {
    }

    /** Whether a creature Cobblemon is about to remove stays: wild, shiny or of a rare kind, and younger than ten minutes. */
    public static boolean stays(int ticksLived, boolean wild, boolean shiny, Predicate<String> hasLabel) {
        return ticksLived < STAY_TICKS && wild && (shiny || LABELS.stream().anyMatch(hasLabel));
    }

    /** Says once that the patch did its work, so a log proves it ran. */
    public static void logKept() {
        if (KEPT.compareAndSet(false, true)) {
            LOG.info("keeping a rare wild Pokémon that Cobblemon was about to remove: it stays ten minutes");
        }
    }
}
