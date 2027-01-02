package io.lakio.wildcrest.companion.datapackreload;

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
 * Applies the patch of WorldWeaver's biome tags only where it fits (ADR-018): WorldWeaver loaded, and its biome tags
 * of the shape the patch was written against. Anything else leaves the patch out, with a line in the log.
 */
public final class DatapackReloadMixinPlugin extends OptionalPatchPlugin {

    private static final Logger LOG = LoggerFactory.getLogger("Wildcrest Companion");

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!FabricLoader.getInstance().isModLoaded(DatapackReloadContract.MOD_ID)) {
            LOG.info("WorldWeaver is not loaded: no /reload to repair");
            return false;
        }
        List<String> misfits;
        try {
            misfits = DatapackReloadShape.misfits(MixinService.getService().getBytecodeProvider().getClassNode(targetClassName));
        } catch (ClassNotFoundException | IOException | RuntimeException unreadable) {
            LOG.warn("WorldWeaver {}: cannot read its biome tags, left as they are: /reload can fail",
                    version(DatapackReloadContract.MOD_ID), unreadable);
            return false;
        }
        if (!misfits.isEmpty()) {
            LOG.warn("WorldWeaver {}: its biome tags changed ({}), left as they are: /reload fails if WorldWeaver did not repair it",
                    version(DatapackReloadContract.MOD_ID), String.join("; ", misfits));
            return false;
        }
        return true;
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        LOG.info("patched WorldWeaver {}: /reload finds its biomes again", version(DatapackReloadContract.MOD_ID));
    }
}
