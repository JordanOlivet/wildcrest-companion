package io.lakio.wildcrest.companion.datapackreload;

import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** What the patch of WorldWeaver's biome tags writes to the log (ADR-018). */
public final class DatapackReload {

    private static final Logger LOG = LoggerFactory.getLogger("Wildcrest Companion");
    private static final AtomicBoolean KEPT = new AtomicBoolean();

    private DatapackReload() {
    }

    /** Says once that the patch did its work, so a log proves it ran. */
    public static void logKept() {
        if (KEPT.compareAndSet(false, true)) {
            LOG.info("keeping WorldWeaver's biomes after their tags are loaded: the next /reload needs them");
        }
    }
}
