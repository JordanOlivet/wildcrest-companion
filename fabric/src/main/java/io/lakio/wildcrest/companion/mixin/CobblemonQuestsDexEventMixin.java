package io.lakio.wildcrest.companion.mixin;

import com.cobblemon.mod.common.api.pokedex.PokedexEntryProgress;
import io.lakio.wildcrest.companion.cobblemonquests.CobblemonQuestsContract;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Cobblemon Quests' Pokédex listener reads two states Cobblemon 1.8 renamed, and the read of a missing field stops
 * the server (ADR-009): each read is replaced by the state's new name. Applied only where it fits
 * ({@code CobblemonQuestsMixinPlugin}).
 */
@Pseudo
@Mixin(targets = CobblemonQuestsContract.EVENT_HANDLER, remap = false)
abstract class CobblemonQuestsDexEventMixin {

    @Redirect(method = CobblemonQuestsContract.DEX_CHANGED,
            at = @At(value = "FIELD", target = CobblemonQuestsContract.CAUGHT, opcode = Opcodes.GETSTATIC),
            require = 1, allow = 1)
    private PokedexEntryProgress wildcrest$caught() {
        return PokedexEntryProgress.OWNED;
    }

    @Redirect(method = CobblemonQuestsContract.DEX_CHANGED,
            at = @At(value = "FIELD", target = CobblemonQuestsContract.ENCOUNTERED, opcode = Opcodes.GETSTATIC),
            require = 2, allow = 2)
    private PokedexEntryProgress wildcrest$encountered() {
        return PokedexEntryProgress.SEEN;
    }
}
