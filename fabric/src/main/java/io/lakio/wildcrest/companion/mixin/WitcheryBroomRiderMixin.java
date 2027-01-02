package io.lakio.wildcrest.companion.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.sterner.witchery.mixin_logic.PlayerMixinLogic;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Crouching brings the broom down and leaves its rider on it (ADR-017): Witchery holds the rule, and its Fabric build
 * forgets to ask it. Once the broom is down, crouching gets the rider off: Witchery's key for that shares its default, X,
 * with one of the game's, and may never answer. Applied only where it fits ({@code WitcheryFaultsMixinPlugin}).
 */
@Mixin(Player.class)
abstract class WitcheryBroomRiderMixin {

    @ModifyReturnValue(method = "wantsToStopRiding", at = @At("RETURN"))
    private boolean wildcrest$staysOnTheBroom(boolean wantsToStop) {
        Player rider = (Player) (Object) this;
        return wantsToStop && (PlayerMixinLogic.INSTANCE.wantsStopRiding(true, rider) || wildcrest$isDown(rider.getVehicle()));
    }

    /** The client flies a ridden broom and the server is only told where it is: what lies just below is read, not its "on the ground". */
    @Unique
    private static boolean wildcrest$isDown(Entity broom) {
        return !broom.level().noCollision(broom, broom.getBoundingBox().move(0, -0.1, 0));
    }
}
