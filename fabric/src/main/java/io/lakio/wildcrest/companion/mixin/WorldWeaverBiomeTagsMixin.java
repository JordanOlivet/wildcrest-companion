package io.lakio.wildcrest.companion.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import io.lakio.wildcrest.companion.datapackreload.DatapackReload;
import io.lakio.wildcrest.companion.datapackreload.DatapackReloadContract;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * WorldWeaver keeps its biomes after the game has loaded their tags (ADR-018). It forgets them there, as if a world
 * loaded its tags once: a {@code /reload} loads them again and the biomes do not, so it met a null pointer and failed.
 * Applied only where it fits ({@code DatapackReloadMixinPlugin}).
 */
@Pseudo
@Mixin(targets = DatapackReloadContract.BIOME_MANAGER, remap = false)
abstract class WorldWeaverBiomeTagsMixin {

    /** Another world replaces them by itself: WorldWeaver makes them anew for each new biome registry. */
    @WrapWithCondition(method = DatapackReloadContract.ON_BOOTSTRAP_TAGS,
            at = @At(value = "INVOKE", target = DatapackReloadContract.INVALIDATE_CONTEXT))
    private static boolean wildcrest$keepTheBiomes(ResourceKey<?> biomeRegistry) {
        DatapackReload.logKept();
        return false;
    }
}
