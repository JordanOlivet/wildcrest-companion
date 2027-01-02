package io.lakio.wildcrest.companion.legendarytexts;

import io.lakio.wildcrest.companion.OptionalPatchPlugin;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;

/**
 * Applies the patches of Legendary Monuments' texts only where they fit (ADR-016): the mod loaded, and the class still
 * holding what the patch changes. A class that changed keeps its English texts, with a line in the log.
 */
public final class LegendaryTextsMixinPlugin extends OptionalPatchPlugin {

    private static final Logger LOG = LoggerFactory.getLogger("Wildcrest Companion");

    /** What each mixin of the mod's classes changes, by the end of its name. */
    static final Map<String, List<String>> CALLS = Map.of(
            "LegendaryLiteralsMixin", List.of(LegendaryTextsContract.LITERAL),
            "LegendaryClientLiteralsMixin", List.of(LegendaryTextsContract.LITERAL),
            "LegendaryUrnMixin", List.of(LegendaryTextsContract.TRANSLATABLE),
            "LegendaryUpgradesMixin", List.of(LegendaryTextsContract.TRANSLATABLE),
            "LegendaryDrawnTextsMixin", List.of(LegendaryTextsContract.DRAW));

    private final AtomicBoolean patched = new AtomicBoolean();

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!FabricLoader.getInstance().isModLoaded(LegendaryTextsContract.MOD_ID)) {
            return false;
        }
        List<String> calls = CALLS.get(simpleName(mixinClassName));
        boolean dialogue = targetClassName.equals(LegendaryTextsContract.DIALOGUE_TEXT);
        if (calls == null && !dialogue) {
            return true;
        }
        try {
            ClassNode target = MixinService.getService().getBytecodeProvider().getClassNode(targetClassName);
            if (dialogue ? LegendaryTextsShape.hasMethod(target, LegendaryTextsContract.DIALOGUE_LINE)
                    : LegendaryTextsShape.callsOneOf(target, calls)) {
                return true;
            }
            LOG.warn("Legendary Monuments {}, Cobblemon {}: {} changed, its texts stay in English",
                    version(LegendaryTextsContract.MOD_ID), version("cobblemon"), targetClassName);
        } catch (ClassNotFoundException | IOException | RuntimeException unreadable) {
            LOG.warn("Legendary Monuments {}, Cobblemon {}: cannot read {}, its texts stay in English",
                    version(LegendaryTextsContract.MOD_ID), version("cobblemon"), targetClassName, unreadable);
        }
        return false;
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        // The two other mixins are on the game and on Cobblemon: they prove nothing about the mod's classes.
        if (CALLS.containsKey(simpleName(mixinClassName)) && patched.compareAndSet(false, true)) {
            LOG.info("patched Legendary Monuments {}: its English texts can be translated", version(LegendaryTextsContract.MOD_ID));
        }
    }

    private static String simpleName(String className) {
        return className.substring(className.lastIndexOf('.') + 1);
    }
}
