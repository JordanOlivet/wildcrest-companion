package io.lakio.wildcrest.companion.endfreeze;

import io.lakio.wildcrest.companion.OptionalPatchPlugin;
import java.io.IOException;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;

/**
 * Applies each patch of the End's freezes only where it fits (ADR-014): its mod loaded, and the class it changes of the
 * shape it was written against. Anything else leaves that patch out, with a line in the log.
 */
public final class EndFreezeMixinPlugin extends OptionalPatchPlugin {

    private static final Logger LOG = LoggerFactory.getLogger("Wildcrest Companion");

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        String modId = modId(targetClassName);
        if (!FabricLoader.getInstance().isModLoaded(modId)) {
            LOG.info("{} is not loaded: no freeze to patch in {}", modId, simpleName(targetClassName));
            return false;
        }
        List<String> misfits;
        try {
            ClassNode target = MixinService.getService().getBytecodeProvider().getClassNode(targetClassName);
            misfits = misfits(targetClassName, target);
        } catch (ClassNotFoundException | IOException | RuntimeException unreadable) {
            LOG.warn("{} {}: cannot read {}, it stays as it ships", modId, version(modId), simpleName(targetClassName), unreadable);
            return false;
        }
        if (!misfits.isEmpty()) {
            LOG.warn("{} {}: {} changed ({}), it stays as it ships", modId, version(modId), simpleName(targetClassName),
                    String.join("; ", misfits));
            return false;
        }
        return true;
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        String modId = modId(targetClassName);
        LOG.info("patched {} {}: {}", modId, version(modId), effect(targetClassName));
    }

    private static List<String> misfits(String targetClassName, ClassNode target) {
        if (targetClassName.equals(EndFreezeContract.FILTERS)) {
            return EndFreezeShape.filterMisfits(target);
        }
        return EndFreezeContract.PIECES_WITH_HEIGHTS.contains(targetClassName)
                ? EndFreezeShape.pieceMisfits(target) : EndFreezeShape.featureMisfits(target);
    }

    private static String effect(String targetClassName) {
        if (targetClassName.equals(EndFreezeContract.FILTERS)) {
            return "a loot ball's spot is never read outside the world";
        }
        return simpleName(targetClassName) + (EndFreezeContract.PIECES_WITH_HEIGHTS.contains(targetClassName)
                ? " keeps its heights in a map made for several threads" : " places one feature at a time");
    }

    private static String modId(String targetClassName) {
        return targetClassName.equals(EndFreezeContract.FILTERS) ? EndFreezeContract.COBBLELOOTS : EndFreezeContract.BETTER_END;
    }

    private static String simpleName(String className) {
        return className.substring(className.lastIndexOf('.') + 1);
    }
}
