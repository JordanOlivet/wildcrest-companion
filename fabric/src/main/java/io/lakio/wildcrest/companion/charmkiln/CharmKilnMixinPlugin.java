package io.lakio.wildcrest.companion.charmkiln;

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
 * Applies each patch of Charm's kiln only where it fits (ADR-013): Charm loaded, and the class it changes of the shape
 * it was written against. Anything else leaves that patch out, with a line in the log.
 */
public final class CharmKilnMixinPlugin extends OptionalPatchPlugin {

    private static final Logger LOG = LoggerFactory.getLogger("Wildcrest Companion");

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!FabricLoader.getInstance().isModLoaded(CharmKilnContract.MOD_ID)) {
            LOG.info("Charm is not loaded: no kiln to patch in {}", simpleName(targetClassName));
            return false;
        }
        List<String> misfits;
        try {
            ClassNode menu = read(CharmKilnContract.MENU);
            misfits = targetClassName.equals(CharmKilnContract.MENU) ? CharmKilnShape.menuMisfits(menu)
                    : CharmKilnShape.registryMisfits(read(targetClassName), menu);
        } catch (ClassNotFoundException | IOException | RuntimeException unreadable) {
            LOG.warn("Charm {}: cannot read its kiln, {} stays as it ships", version(CharmKilnContract.MOD_ID),
                    simpleName(targetClassName), unreadable);
            return false;
        }
        if (!misfits.isEmpty()) {
            LOG.warn("Charm {}: its kiln changed ({}), {} stays as it ships", version(CharmKilnContract.MOD_ID),
                    String.join("; ", misfits), simpleName(targetClassName));
            return false;
        }
        return true;
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        LOG.info("patched Charm {}: {}", version(CharmKilnContract.MOD_ID), targetClassName.equals(CharmKilnContract.MENU)
                ? "a fired item taken from the kiln with a shift-click counts" : "its recipe book types, the kiln's among them, are always added");
    }

    private static String simpleName(String className) {
        return className.substring(className.lastIndexOf('.') + 1);
    }

    private static ClassNode read(String className) throws ClassNotFoundException, IOException {
        return MixinService.getService().getBytecodeProvider().getClassNode(className);
    }
}
