package io.lakio.wildcrest.companion.mountmodels;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;

/**
 * Applies the repair of Cobblemon Journey Mounts' models only where it fits (ADR-010): the mod loaded, and Cobblemon's
 * model loader of the shape the patch was written against. Anything else leaves the patch out, with a line in the log.
 */
public final class MountModelsMixinPlugin implements IMixinConfigPlugin {

    private static final Logger LOG = LoggerFactory.getLogger("Wildcrest Companion");

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!FabricLoader.getInstance().isModLoaded(MountModelsContract.MOD_ID)) {
            LOG.info("Cobblemon Journey Mounts is not loaded: no mount model to repair");
            return false;
        }
        List<String> misfits;
        try {
            misfits = ModelLoaderShape.misfits(MixinService.getService().getBytecodeProvider().getClassNode(targetClassName));
        } catch (ClassNotFoundException | IOException | RuntimeException unreadable) {
            LOG.warn("Cobblemon Journey Mounts {}: cannot read Cobblemon's model loader, the mount models stay as they ship",
                    version(), unreadable);
            return false;
        }
        if (!misfits.isEmpty()) {
            LOG.warn("Cobblemon Journey Mounts {}: Cobblemon's model loader changed ({}), the mount models stay as they ship",
                    version(), String.join("; ", misfits));
            return false;
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        LOG.info("patched Cobblemon's model loader: the faulty models of Cobblemon Journey Mounts {} are repaired", version());
    }

    private static String version() {
        return FabricLoader.getInstance().getModContainer(MountModelsContract.MOD_ID)
                .map(mod -> mod.getMetadata().getVersion().getFriendlyString())
                .orElse("(not loaded)");
    }
}
