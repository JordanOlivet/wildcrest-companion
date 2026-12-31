package io.lakio.wildcrest.companion.mixin;

import io.lakio.wildcrest.companion.endfreeze.EndFreezeContract;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Better End's mountains and lakes keep the heights they read in a map made for several threads: one piece spans many chunks,
 * and C2ME's threads fill its map at once, which breaks a {@code HashMap} (ADR-014).
 * Applied only where it fits ({@code EndFreezeMixinPlugin}).
 */
@Pseudo
@Mixin(targets = {EndFreezeContract.MOUNTAIN_PIECE, EndFreezeContract.LAKE_PIECE}, remap = false)
abstract class BetterEndSharedHeightsMixin {

    @Shadow(remap = false)
    @Final
    @Mutable
    private Map<Integer, Number> heightmap;

    /** A piece has two constructors: a new one, and one read from a saved chunk. */
    @Inject(method = "<init>*", at = @At("RETURN"), require = 2, allow = 2)
    private void wildcrest$keepHeightsForSeveralThreads(CallbackInfo callback) {
        this.heightmap = new ConcurrentHashMap<>();
    }
}
