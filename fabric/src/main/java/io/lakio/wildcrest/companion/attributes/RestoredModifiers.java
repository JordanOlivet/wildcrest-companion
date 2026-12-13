package io.lakio.wildcrest.companion.attributes;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Runs each source on an item whose attribute modifiers are being gathered. A source compiled against a stub
 * (ADR-003) that no longer matches its mod's jar throws a {@link LinkageError} at its first call: it is dropped
 * then, with a warning that names it, so an update of one mod costs its own modifiers only, never a crash.
 */
public final class RestoredModifiers {

    private static final Logger LOG = LoggerFactory.getLogger("Wildcrest Companion");

    // Read on the server and the render threads at once: replaced whole, never changed in place.
    private volatile List<ModifierSource> sources;

    public RestoredModifiers(List<ModifierSource> sources) {
        this.sources = List.copyOf(sources);
    }

    public void addTo(ItemStack stack, ModifierSink sink) {
        for (ModifierSource source : sources) {
            try {
                source.addTo(stack, sink);
            } catch (LinkageError mismatch) {
                drop(source, mismatch);
            }
        }
    }

    public List<ModifierSource> sources() {
        return sources;
    }

    private synchronized void drop(ModifierSource source, LinkageError mismatch) {
        if (!sources.contains(source)) {
            return;
        }
        List<ModifierSource> kept = new ArrayList<>(sources);
        kept.remove(source);
        sources = List.copyOf(kept);
        LOG.warn("{}'s attribute modifiers failed to link (an update of it, or of a mod it calls): they stay cancelled by Mekanism Fabricated from now on",
                source.name(), mismatch);
    }
}
