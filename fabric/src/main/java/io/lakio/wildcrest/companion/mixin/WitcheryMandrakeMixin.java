package io.lakio.wildcrest.companion.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.lakio.wildcrest.companion.witcheryfaults.WitcheryFaults;
import io.lakio.wildcrest.companion.witcheryfaults.WitcheryFaultsContract;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * A mandrake wakes by day and dozes by night on any day (ADR-017): it compares the ticks since the world began with
 * the hours of one day. Applied only where it fits ({@code WitcheryFaultsMixinPlugin}).
 */
@Pseudo
@Mixin(targets = WitcheryFaultsContract.MANDRAKE, remap = false)
abstract class WitcheryMandrakeMixin {

    @ModifyExpressionValue(method = WitcheryFaultsContract.RANDOM_TICK,
            at = @At(value = "INVOKE", target = WitcheryFaultsContract.GET_DAY_TIME), require = WitcheryFaultsContract.DAY_TIME_READS)
    private long wildcrest$hourOfTheDay(long dayTime) {
        return WitcheryFaults.hourOf(dayTime);
    }
}
