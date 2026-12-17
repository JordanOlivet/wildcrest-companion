package io.lakio.wildcrest.companion.cobblemonquests;

import io.lakio.wildcrest.companion.cobblemonquests.CobblemonQuestsContract.Site;
import java.io.IOException;
import java.util.ArrayList;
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
 * Applies the patch of Cobblemon Quests only where it fits (ADR-009): Cobblemon Quests loaded, Cobblemon's progress
 * states under their 1.8 names, and each patched method of the shape the patch was written against. Anything else
 * leaves the patch out with a warning; a patch that applies says so in the log.
 */
public final class CobblemonQuestsMixinPlugin implements IMixinConfigPlugin {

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
        if (!FabricLoader.getInstance().isModLoaded(CobblemonQuestsContract.MOD_ID)) {
            LOG.info("Cobblemon Quests is not loaded: no Pokédex listener to patch");
            return false;
        }
        List<String> misfits = new ArrayList<>();
        try {
            List<String> progressMisfits = DexShape.progressMisfits(read(CobblemonQuestsContract.PROGRESS.replace('/', '.')));
            if (!progressMisfits.isEmpty()) {
                // A Cobblemon before 1.8 still has the names Cobblemon Quests reads: nothing to patch, nothing wrong.
                LOG.info("Cobblemon Quests {}: Cobblemon's Pokédex states are not 1.8's ({}): {} stays as it ships",
                        version(), String.join("; ", progressMisfits), targetClassName);
                return false;
            }
            ClassNode target = read(targetClassName);
            for (Site site : CobblemonQuestsContract.SITES) {
                if (site.owner().equals(targetClassName)) {
                    misfits.addAll(DexShape.siteMisfits(target, site));
                }
            }
        } catch (ClassNotFoundException | IOException | RuntimeException unreadable) {
            // A class that cannot be read leaves the patch out: Cobblemon Quests then runs as it ships.
            LOG.warn("Cobblemon Quests {}: cannot read {} or Cobblemon's progress states, its Pokédex reads stay as they ship",
                    version(), targetClassName, unreadable);
            return false;
        }
        if (!misfits.isEmpty()) {
            LOG.warn("Cobblemon Quests {}: {} no longer has the shape the patch was written against ({}): it stays as it ships",
                    version(), targetClassName, String.join("; ", misfits));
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
        LOG.info("patched Cobblemon Quests {}: {} reads Cobblemon 1.8's Pokédex states", version(),
                targetClassName.substring(targetClassName.lastIndexOf('.') + 1));
    }

    private static ClassNode read(String className) throws ClassNotFoundException, IOException {
        return MixinService.getService().getBytecodeProvider().getClassNode(className);
    }

    private static String version() {
        return FabricLoader.getInstance().getModContainer(CobblemonQuestsContract.MOD_ID)
                .map(mod -> mod.getMetadata().getVersion().getFriendlyString())
                .orElse("(not loaded)");
    }
}
