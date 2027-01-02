package io.lakio.wildcrest.companion.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import io.lakio.wildcrest.companion.witcheryfaults.WitcheryFaults;
import io.lakio.wildcrest.companion.witcheryfaults.WitcheryFaultsContract;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * A cursed armor poppet damages another item than the one it saves, and the item it breaks, breaks as any other
 * (ADR-017): Witchery draws the saved one too, and damages the item drawn without naming its slot, while the game, which
 * tells the players near which slot broke, stops. Applied only where it fits ({@code WitcheryFaultsMixinPlugin}).
 */
@Pseudo
@Mixin(targets = WitcheryFaultsContract.ARMOR_POPPET, remap = false)
abstract class WitcheryCursedArmorPoppetMixin {

    /** The item being saved is worn out until the poppet has answered: the game wears it before it breaks it. */
    @WrapOperation(method = WitcheryFaultsContract.CORRUPTED_SAVE, at = @At(value = "INVOKE", target = WitcheryFaultsContract.IS_EMPTY))
    private boolean wildcrest$spareTheSavedOne(ItemStack item, Operation<Boolean> isEmpty) {
        return isEmpty.call(item) || item.getDamageValue() >= item.getMaxDamage();
    }

    @WrapOperation(method = WitcheryFaultsContract.CORRUPTED_SAVE, at = @At(value = "INVOKE", target = WitcheryFaultsContract.HURT_EQUIPPED))
    private void wildcrest$nameTheSlot(ItemStack item, int damage, LivingEntity owner, EquipmentSlot none, Operation<Void> hurt,
            @Share("name") LocalRef<String> name) {
        name.set(item.getDescriptionId());
        hurt.call(item, damage, owner, WitcheryFaults.slotOf(item, EquipmentSlot.values(), owner::getItemBySlot));
    }

    /** The name read before the damage: a broken item is air, and the message would say so. */
    @WrapOperation(method = WitcheryFaultsContract.CORRUPTED_SAVE, at = @At(value = "INVOKE", target = WitcheryFaultsContract.ITEM_NAME))
    private String wildcrest$nameTheDamagedOne(ItemStack item, Operation<String> descriptionId, @Share("name") LocalRef<String> name) {
        return name.get();
    }
}
