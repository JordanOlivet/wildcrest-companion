package io.lakio.wildcrest.companion.mountseats;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Which riding seats Cobblemon left without a name (ADR-011). */
public final class MountSeats {

    private static final Logger LOG = LoggerFactory.getLogger("Wildcrest Companion");
    private static final AtomicBoolean NAMED = new AtomicBoolean();

    private MountSeats() {
    }

    /**
     * Whether a seat's name is empty, so Cobblemon's constructor has to name the seats. A null name, which only a
     * species file that writes it gives, answers no: that constructor does not take it.
     */
    public static <S> boolean needNames(List<S> seats, Function<S, String> name) {
        boolean unnamed = false;
        // Read each time the game asks for a mount's seats: a plain loop, over one seat most of the time.
        for (S seat : seats) {
            String current = name.apply(seat);
            if (current == null) {
                return false;
            }
            unnamed |= current.isEmpty();
        }
        return unnamed;
    }

    /** Says once that the patch did its work, so a log proves it ran. */
    public static void logNamed() {
        if (NAMED.compareAndSet(false, true)) {
            LOG.info("naming the riding seats Cobblemon left without a name");
        }
    }
}
