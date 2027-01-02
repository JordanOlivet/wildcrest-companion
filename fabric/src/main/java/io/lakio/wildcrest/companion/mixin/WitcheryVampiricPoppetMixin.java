package io.lakio.wildcrest.companion.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.lakio.wildcrest.companion.witcheryfaults.WitcheryFaultsContract;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

/**
 * A vampiric poppet answers once to a blow (ADR-017): it hurts the player it is bound to, who is the one it is found on,
 * and would answer to that blow too, without end when each is stronger than the last. Applied only where it fits
 * ({@code WitcheryFaultsMixinPlugin}).
 */
@Pseudo
@Mixin(targets = WitcheryFaultsContract.VAMPIRIC_POPPET, remap = false)
abstract class WitcheryVampiricPoppetMixin {

    /** Who is being hurt with the poppet answering, on the server's thread. */
    @Unique
    private final Set<LivingEntity> wildcrest$answeredFor = new HashSet<>();

    @WrapMethod(method = WitcheryFaultsContract.SHARE_DAMAGE)
    private float wildcrest$once(LivingEntity target, DamageSource source, float damage, Operation<Float> share) {
        if (!wildcrest$answeredFor.add(target)) {
            return damage;
        }
        try {
            return share.call(target, source, damage);
        } finally {
            wildcrest$answeredFor.remove(target);
        }
    }
}
