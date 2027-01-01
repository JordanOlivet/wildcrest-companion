package io.lakio.wildcrest.companion.rarestay;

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
 * Applies the longer stay of the rare Pokémon only where it fits (ADR-015): Cobblemon loaded, and its despawn rule of
 * the shape the patch was written against. Anything else leaves the patch out, with a line in the log.
 */
public final class RareStayMixinPlugin extends OptionalPatchPlugin {

    private static final Logger LOG = LoggerFactory.getLogger("Wildcrest Companion");

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!FabricLoader.getInstance().isModLoaded(RareStayContract.MOD_ID)) {
            LOG.info("Cobblemon is not loaded: no rare Pokémon to keep");
            return false;
        }
        List<String> misfits;
        try {
            misfits = RareStayShape.misfits(read(targetClassName), read(RareStayContract.POKEMON_ENTITY), read(RareStayContract.POKEMON));
        } catch (ClassNotFoundException | IOException | RuntimeException unreadable) {
            LOG.warn("Cobblemon {}: cannot read its despawn rule, its rare Pokémon leave as the others do",
                    version(RareStayContract.MOD_ID), unreadable);
            return false;
        }
        if (!misfits.isEmpty()) {
            LOG.warn("Cobblemon {}: its despawn rule changed ({}), its rare Pokémon leave as the others do",
                    version(RareStayContract.MOD_ID), String.join("; ", misfits));
            return false;
        }
        return true;
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        LOG.info("patched Cobblemon {}: a rare wild Pokémon stays ten minutes before it can leave",
                version(RareStayContract.MOD_ID));
    }

    private static ClassNode read(String className) throws ClassNotFoundException, IOException {
        return MixinService.getService().getBytecodeProvider().getClassNode(className);
    }
}
