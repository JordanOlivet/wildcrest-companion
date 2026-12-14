package io.lakio.wildcrest.companion;

import io.lakio.wildcrest.companion.attributes.AttributeRestoration;
import io.lakio.wildcrest.companion.cobbletracker.CobbleTrackerContract;
import io.lakio.wildcrest.companion.witchery.WitcheryWorldgen;
import java.util.Arrays;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class WildcrestCompanion implements ModInitializer {

    private static final Logger LOG = LoggerFactory.getLogger("Wildcrest Companion");

    @Override
    public void onInitialize() {
        FabricLoader.getInstance().getModContainer(CobbleTrackerContract.MOD_ID).ifPresentOrElse(
                WildcrestCompanion::patchAnnouncements,
                () -> LOG.info("CobbleTracker is not loaded: no announcement to translate"));
        AttributeRestoration.start();
        WitcheryWorldgen.start();
    }

    /**
     * Loads CobbleTracker's announcement class now, so its patch applies at launch (ADR-003): a patch that
     * no longer fits stops the game here, not at the first spawn announced.
     */
    private static void patchAnnouncements(ModContainer cobbleTracker) {
        String version = cobbleTracker.getMetadata().getVersion().getFriendlyString();
        Class<?> announcements;
        try {
            announcements = Class.forName(CobbleTrackerContract.ANNOUNCEMENTS, false, WildcrestCompanion.class.getClassLoader());
        } catch (ClassNotFoundException missing) {
            throw new IllegalStateException("CobbleTracker " + version + " has no " + CobbleTrackerContract.ANNOUNCEMENTS
                    + ": Wildcrest Companion cannot translate its announcements", missing);
        }
        // The class loading without error is no proof: a mixin left out of the configuration fails nothing.
        boolean merged = Arrays.stream(announcements.getDeclaredMethods())
                .anyMatch(method -> method.getName().contains(CobbleTrackerContract.HANDLER));
        if (!merged) {
            throw new IllegalStateException("CobbleTracker " + version + "'s " + CobbleTrackerContract.ANNOUNCEMENTS
                    + " loaded without Wildcrest Companion's patch: its announcements cannot be translated");
        }
        LOG.info("patched CobbleTracker {}: its announcements are shown in each player's language", version);
    }
}
