package io.lakio.wildcrest.companion.witcheryfaults;

import io.lakio.wildcrest.companion.OptionalPatchPlugin;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;

/**
 * Applies each patch of Witchery's faults only where it fits (ADR-017): Witchery loaded, and the classes the patch
 * relies on of the shape it was written against. Anything else leaves that patch out, with a line in the log.
 */
public final class WitcheryFaultsMixinPlugin extends OptionalPatchPlugin {

    private static final Logger LOG = LoggerFactory.getLogger("Wildcrest Companion");

    private static final Map<String, String> DONE = Map.of(
            WitcheryFaultsShape.VAMPIRIC_MIXIN, "a vampiric poppet answers once to a blow",
            WitcheryFaultsShape.MANDRAKE_MIXIN, "a mandrake wakes on any day",
            WitcheryFaultsShape.RIDER_MIXIN, "crouching no longer throws the rider off a broom in flight",
            WitcheryFaultsShape.HINT_MIXIN, "the broom's hint names its own key",
            WitcheryFaultsShape.SAVE_MIXIN, "the armor poppet does not save itself",
            WitcheryFaultsShape.WORN_MIXIN, "a worn poppet wears down instead of vanishing",
            WitcheryFaultsShape.CURSE_MIXIN, "a cursed armor poppet spares the item it saves, and breaks another as any other breaks",
            WitcheryFaultsShape.LEVELS_MIXIN, "a vampire reaches level 3");

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        String mixin = simpleName(mixinClassName);
        if (!FabricLoader.getInstance().isModLoaded(WitcheryFaultsContract.MOD_ID)) {
            LOG.info("Witchery is not loaded: {} has nothing to patch", mixin);
            return false;
        }
        List<String> misfits;
        try {
            misfits = WitcheryFaultsShape.misfits(mixin, MixinService.getService().getBytecodeProvider()::getClassNode);
        } catch (ClassNotFoundException | IOException | RuntimeException unreadable) {
            LOG.warn("Witchery {}: cannot read what {} patches, it stays as it ships", version(WitcheryFaultsContract.MOD_ID), mixin, unreadable);
            return false;
        }
        if (!misfits.isEmpty()) {
            LOG.warn("Witchery {}: what {} patches changed ({}), it stays as it ships", version(WitcheryFaultsContract.MOD_ID), mixin,
                    String.join("; ", misfits));
            return false;
        }
        return true;
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        LOG.info("patched Witchery {}: {}", version(WitcheryFaultsContract.MOD_ID), DONE.get(simpleName(mixinClassName)));
    }

    private static String simpleName(String className) {
        return className.substring(className.lastIndexOf('.') + 1);
    }
}
