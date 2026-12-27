package io.lakio.wildcrest.companion.mixin;

import io.lakio.wildcrest.companion.charmkiln.CharmKiln;
import io.lakio.wildcrest.companion.charmkiln.CharmKilnContract;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The recipe book types Charm adds are all there, the kiln's among them, however early the game reads them (ADR-013).
 * Applied only where it fits ({@code CharmKilnMixinPlugin}).
 */
@Pseudo
@Mixin(targets = CharmKilnContract.REGISTRY, remap = false)
abstract class CharmRecipeBookTypesMixin {

    @Inject(method = CharmKilnContract.TYPE_NAMES, at = @At("RETURN"), cancellable = true, require = 1, allow = 1)
    private static void wildcrest$completeTypes(CallbackInfoReturnable<List<String>> callback) {
        callback.setReturnValue(CharmKiln.completed(callback.getReturnValue()));
    }
}
