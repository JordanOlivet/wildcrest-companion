package io.lakio.wildcrest.companion.charmkiln;

import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** What Charm's kiln lacks to open, and to notice a fired item taken with a shift-click (ADR-013). */
public final class CharmKiln {

    private static final Logger LOG = LoggerFactory.getLogger("Wildcrest Companion");

    private CharmKiln() {
    }

    /** The names Charm adds to the recipe book types, all of them, in Charm's order. The given list is Charm's own: never written to. */
    public static List<String> completed(List<String> typeNames) {
        if (typeNames.containsAll(CharmKilnContract.TYPE_NAMES_IN_ORDER)) {
            return typeNames;
        }
        List<String> completed = new ArrayList<>(typeNames);
        for (String name : CharmKilnContract.TYPE_NAMES_IN_ORDER) {
            if (!completed.contains(name)) {
                completed.add(name);
            }
        }
        LOG.info("adding Charm's recipe book types, read before Charm registered them: {} instead of {}", completed, typeNames);
        return completed;
    }

    /** Whether a click takes a fired item with a shift-click, which Charm does not count: it counts a plain click only. */
    public static boolean missedByCharm(int slot, boolean shiftClick, boolean filled) {
        return slot == CharmKilnContract.RESULT_SLOT && shiftClick && filled;
    }
}
