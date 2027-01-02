package io.lakio.wildcrest.companion.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.sterner.witchery.entity.BroomEntity;
import dev.sterner.witchery.registry.WitcheryKeyMappings;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The line shown on mounting a broom names Witchery's key, the one that gets its rider off, instead of the crouch key
 * (ADR-017). Applied only where it fits ({@code WitcheryFaultsMixinPlugin}).
 */
@Mixin(ClientPacketListener.class)
abstract class WitcheryBroomHintMixin {

    @WrapOperation(method = "handleSetEntityPassengersPacket",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;getTranslatedKeyMessage()Lnet/minecraft/network/chat/Component;"))
    private Component wildcrest$broomKey(KeyMapping crouch, Operation<Component> keyName) {
        // An Object first: the stub of the broom is no entity, so the compiler would refuse the test.
        Object vehicle = Minecraft.getInstance().player.getVehicle();
        return keyName.call(vehicle instanceof BroomEntity ? WitcheryKeyMappings.INSTANCE.getBROOM_DISMOUNT_KEYMAPPING() : crouch);
    }
}
