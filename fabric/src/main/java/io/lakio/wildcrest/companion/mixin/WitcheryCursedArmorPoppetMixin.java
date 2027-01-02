package io.lakio.wildcrest.companion.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.lakio.wildcrest.companion.witcheryfaults.WitcheryFaults;
import io.lakio.wildcrest.companion.witcheryfaults.WitcheryFaultsContract;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * An item a cursed armor poppet breaks, breaks as any other (ADR-017): Witchery damages it without naming its slot, and
 * the game, which tells the players near which slot broke, stops. Applied only where it fits
 * ({@code WitcheryFaultsMixinPlugin}).
 */
@Pseudo
@Mixin(targets = WitcheryFaultsContract.ARMOR_POPPET, remap = false)
abstract class WitcheryCursedArmorPoppetMixin {

    @WrapOperation(method = WitcheryFaultsContract.CORRUPTED_SAVE, at = @At(value = "INVOKE", target = WitcheryFaultsContract.HURT_EQUIPPED))
    private void wildcrest$nameTheSlot(ItemStack item, int damage, LivingEntity owner, EquipmentSlot none, Operation<Void> hurt) {
        hurt.call(item, damage, owner, WitcheryFaults.slotOf(item, EquipmentSlot.values(), owner::getItemBySlot));
    }
}
