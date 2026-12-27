package io.lakio.wildcrest.companion.mixin;

import com.cobblemon.mod.common.api.riding.RidingProperties;
import com.cobblemon.mod.common.api.riding.Seat;
import io.lakio.wildcrest.companion.mountseats.MountSeats;
import io.lakio.wildcrest.companion.mountseats.MountSeatsContract;
import java.util.List;
import java.util.Map;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Riding properties read from a species file name their unnamed seats at the first read (ADR-011).
 * Applied only where it fits ({@code MountSeatsMixinPlugin}).
 */
@Pseudo
@Mixin(targets = MountSeatsContract.RIDING_PROPERTIES, remap = false)
abstract class CobblemonRidingPropertiesMixin {

    @Shadow
    @Final
    @Mutable
    private List<Seat> seats;

    @Shadow
    @Final
    private List<?> conditions;

    @Shadow
    @Final
    private Map<?, ?> behaviours;

    @Inject(method = MountSeatsContract.GET_SEATS, at = @At("HEAD"), require = 1, allow = 1)
    private void wildcrest$nameSeats(CallbackInfoReturnable<List<Seat>> callback) {
        // The constructor refuses null conditions, which a species file can write: such a mount stays as it is.
        if (conditions != null && MountSeats.needNames(seats, Seat::getLocator)) {
            // Cobblemon's own constructor does the naming: a remote client builds its seats with it, so the names agree.
            // An immutable copy, since in single player the server and the client threads share these properties.
            seats = List.copyOf(new RidingProperties(seats, conditions, behaviours).getSeats());
            MountSeats.logNamed();
        }
    }
}
