package io.lakio.wildcrest.companion.starterkit;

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
 * Applies the patch of Starter Kit's chooser only where it fits (ADR-006): Starter Kit loaded, and its chooser
 * still of the shape the patch was written against. A chooser that changed leaves the patch out with a
 * warning, and the kit texts stay as the server writes them; a patch that applies says so in the log.
 */
public final class StarterKitMixinPlugin implements IMixinConfigPlugin {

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
        if (!FabricLoader.getInstance().isModLoaded(StarterKitContract.MOD_ID)) {
            LOG.info("Starter Kit is not loaded: no kit chooser to translate");
            return false;
        }
        ClassNode chooser;
        try {
            chooser = MixinService.getService().getBytecodeProvider().getClassNode(targetClassName);
        } catch (ClassNotFoundException | IOException | RuntimeException unreadable) {
            // Any failure to read the chooser leaves the patch out: a text of the interface never stops the game (ADR-006).
            LOG.warn("Starter Kit {}: cannot read {}, its kit texts stay as the server writes them", version(), targetClassName, unreadable);
            return false;
        }
        List<String> misfits = ChooserShape.misfits(chooser);
        if (!misfits.isEmpty()) {
            LOG.warn("Starter Kit {}: its kit chooser no longer has the shape the patch was written against ({}): its kit texts stay as the server writes them",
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
        LOG.info("patched Starter Kit {}: its kit chooser shows each player's language", version());
    }

    private static String version() {
        return FabricLoader.getInstance().getModContainer(StarterKitContract.MOD_ID)
                .map(mod -> mod.getMetadata().getVersion().getFriendlyString())
                .orElse("(not loaded)");
    }
}
