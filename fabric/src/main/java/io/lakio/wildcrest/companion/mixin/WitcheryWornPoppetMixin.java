package io.lakio.wildcrest.companion.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.lakio.wildcrest.companion.witcheryfaults.WitcheryFaultsContract;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * A worn poppet wears down in its slot, as one held in the hand does (ADR-017): Witchery takes it off the player as soon
 * as it looks for one, and wears down a copy that nothing keeps. What asks for it wears down the stack it is given, so
 * that stack has to be the worn one. Applied only where it fits ({@code WitcheryFaultsMixinPlugin}).
 */
@Pseudo
@Mixin(targets = WitcheryFaultsContract.ACCESSORIES, remap = false)
abstract class WitcheryWornPoppetMixin {

    @WrapOperation(method = WitcheryFaultsContract.CHECK_POPPET, at = @At(value = "INVOKE", target = WitcheryFaultsContract.COPY))
    private ItemStack wildcrest$giveTheWornOne(ItemStack worn, Operation<ItemStack> copy) {
        return worn;
    }

    @WrapOperation(method = WitcheryFaultsContract.CHECK_POPPET, at = @At(value = "INVOKE", target = WitcheryFaultsContract.SHRINK))
    private void wildcrest$leaveItWorn(ItemStack worn, int count, Operation<Void> shrink) {
    }
}
