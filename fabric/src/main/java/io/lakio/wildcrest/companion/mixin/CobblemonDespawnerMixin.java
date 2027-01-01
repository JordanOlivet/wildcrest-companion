package io.lakio.wildcrest.companion.mixin;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.lakio.wildcrest.companion.rarestay.RareStay;
import io.lakio.wildcrest.companion.rarestay.RareStayContract;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * A rare wild Pokémon stays ten minutes before Cobblemon's rule can remove it (ADR-015). Asked each tick for every
 * wild Pokémon, the rule is left to answer first: its rarity is read only for one it is about to remove.
 * Applied only where it fits ({@code RareStayMixinPlugin}).
 */
@Pseudo
@Mixin(targets = RareStayContract.DESPAWNER, remap = false)
abstract class CobblemonDespawnerMixin {

    @ModifyReturnValue(method = RareStayContract.SHOULD_DESPAWN, at = @At("RETURN"))
    private boolean wildcrest$keepTheRare(boolean despawns, Entity entity) {
        if (!despawns || !(entity instanceof PokemonEntity creature)) {
            return despawns;
        }
        Pokemon pokemon = creature.getPokemon();
        if (!RareStay.stays(creature.getTicksLived(), pokemon.isWild(), pokemon.getShiny(), label -> pokemon.hasLabels(label))) {
            return true;
        }
        RareStay.logKept();
        return false;
    }
}
