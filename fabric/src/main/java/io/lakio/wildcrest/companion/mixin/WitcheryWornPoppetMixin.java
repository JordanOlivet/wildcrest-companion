package io.lakio.wildcrest.companion.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.lakio.wildcrest.companion.witcheryfaults.WitcheryFaultsContract;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * A worn armor poppet wears down in its slot, as one held in the hand does (ADR-017): Witchery takes it off the player
 * and wears down a copy that nothing keeps. The other poppets stay as they ship.
 * Applied only where it fits ({@code WitcheryFaultsMixinPlugin}).
 */
@Pseudo
@Mixin(targets = WitcheryFaultsContract.ACCESSORIES, remap = false)
abstract class WitcheryWornPoppetMixin {

    @Unique
    private static final ResourceLocation wildcrest$ARMOR_POPPET =
            ResourceLocation.fromNamespaceAndPath(WitcheryFaultsContract.MOD_ID, WitcheryFaultsContract.ARMOR_POPPET);

    @WrapOperation(method = WitcheryFaultsContract.CHECK_POPPET, at = @At(value = "INVOKE", target = WitcheryFaultsContract.COPY))
    private ItemStack wildcrest$giveTheWornOne(ItemStack worn, Operation<ItemStack> copy, @Local(argsOnly = true) Item poppet) {
        return wildcrest$isArmorPoppet(poppet) ? worn : copy.call(worn);
    }

    @WrapOperation(method = WitcheryFaultsContract.CHECK_POPPET, at = @At(value = "INVOKE", target = WitcheryFaultsContract.SHRINK))
    private void wildcrest$leaveItWorn(ItemStack worn, int count, Operation<Void> shrink, @Local(argsOnly = true) Item poppet) {
        if (!wildcrest$isArmorPoppet(poppet)) {
            shrink.call(worn, count);
        }
    }

    @Unique
    private static boolean wildcrest$isArmorPoppet(Item poppet) {
        return BuiltInRegistries.ITEM.getKey(poppet).equals(wildcrest$ARMOR_POPPET);
    }
}
