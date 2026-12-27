package io.lakio.wildcrest.companion.mountseats;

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
 * Applies the naming of Cobblemon's riding seats only where it fits (ADR-011): Cobblemon loaded, and its riding
 * properties of the shape the patch was written against. Anything else leaves the patch out, with a line in the log.
 */
public final class MountSeatsMixinPlugin extends OptionalPatchPlugin {

    private static final Logger LOG = LoggerFactory.getLogger("Wildcrest Companion");

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!FabricLoader.getInstance().isModLoaded(MountSeatsContract.MOD_ID)) {
            LOG.info("Cobblemon is not loaded: no riding seat to name");
            return false;
        }
        List<String> misfits;
        try {
            misfits = MountSeatsShape.misfits(read(targetClassName), read(MountSeatsContract.SEAT));
        } catch (ClassNotFoundException | IOException | RuntimeException unreadable) {
            LOG.warn("Cobblemon {}: cannot read its riding properties, its riding seats stay as they are",
                    version(MountSeatsContract.MOD_ID), unreadable);
            return false;
        }
        if (!misfits.isEmpty()) {
            LOG.warn("Cobblemon {}: its riding properties changed ({}), its riding seats stay as they are",
                    version(MountSeatsContract.MOD_ID), String.join("; ", misfits));
            return false;
        }
        return true;
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        LOG.info("patched Cobblemon {}: a riding seat without a name gets the one Cobblemon means it to have",
                version(MountSeatsContract.MOD_ID));
    }

    private static ClassNode read(String className) throws ClassNotFoundException, IOException {
        return MixinService.getService().getBytecodeProvider().getClassNode(className);
    }
}
