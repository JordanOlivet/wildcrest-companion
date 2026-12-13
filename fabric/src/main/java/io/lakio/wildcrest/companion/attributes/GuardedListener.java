package io.lakio.wildcrest.companion.attributes;

import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Mekanism's event bus runs its listeners inside vanilla's gathering of an item's modifiers, with no catch: an
 * error thrown here would stop the server tick or the frame. The listener calls Mekanism's event through a stub
 * (ADR-003), so an update of Mekanism that changed it throws a {@link LinkageError}: the listener then stops for
 * good, with a warning, and the game goes on without the modifiers given back (ADR-007).
 */
public final class GuardedListener<T> implements Consumer<T> {

    private static final Logger LOG = LoggerFactory.getLogger("Wildcrest Companion");

    private final String owner;
    private final Consumer<T> body;
    // Set on any thread that meets the mismatch, read by all.
    private volatile boolean stopped;

    public GuardedListener(String owner, Consumer<T> body) {
        this.owner = owner;
        this.body = body;
    }

    @Override
    public void accept(T event) {
        if (stopped) {
            return;
        }
        try {
            body.accept(event);
        } catch (LinkageError mismatch) {
            stopped = true;
            LOG.warn("{}'s event no longer matches what Wildcrest Companion was built against: no attribute modifier given back from now on",
                    owner, mismatch);
        }
    }

    public boolean stopped() {
        return stopped;
    }
}
