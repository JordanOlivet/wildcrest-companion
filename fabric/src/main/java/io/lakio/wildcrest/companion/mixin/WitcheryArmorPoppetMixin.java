package io.lakio.wildcrest.companion.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.sterner.witchery.handler.poppet.PoppetType;
import io.lakio.wildcrest.companion.witcheryfaults.WitcheryFaultsContract;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

/**
 * The armor poppet breaks on its last save (ADR-017): Witchery asks it to save any item about to break, itself
 * included, and it would answer without end. Only the wear is guarded: what a cursed poppet then does to the player's
 * other items can still be saved. Applied only where it fits ({@code WitcheryFaultsMixinPlugin}).
 */
@Pseudo
@Mixin(targets = WitcheryFaultsContract.POPPETS, remap = false)
abstract class WitcheryArmorPoppetMixin {

    /** The kind of poppet being worn down, on the server's thread. */
    @Unique
    private PoppetType wildcrest$wearing;

    @WrapMethod(method = WitcheryFaultsContract.WEAR_POPPET)
    private ItemStack wildcrest$noneWhileItWears(LivingEntity owner, PoppetType poppet, DamageSource source, int wear,
            Operation<ItemStack> find) {
        if (owner.level().isClientSide) {
            return find.call(owner, poppet, source, wear);
        }
        if (poppet == wildcrest$wearing) {
            return null;
        }
        PoppetType outer = wildcrest$wearing;
        wildcrest$wearing = poppet;
        try {
            return find.call(owner, poppet, source, wear);
        } finally {
            wildcrest$wearing = outer;
        }
    }
}
