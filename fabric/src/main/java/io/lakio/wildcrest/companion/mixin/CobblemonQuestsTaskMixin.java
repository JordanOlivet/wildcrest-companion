package io.lakio.wildcrest.companion.mixin;

import com.cobblemon.mod.common.api.pokedex.PokedexEntryProgress;
import io.lakio.wildcrest.companion.cobblemonquests.CobblemonQuestsContract;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * A Cobblemon Quests task counts the species registered as caught through a state Cobblemon 1.8 renamed (ADR-009):
 * the read takes the new name. Applied only where it fits ({@code CobblemonQuestsMixinPlugin}).
 */
@Pseudo
@Mixin(targets = CobblemonQuestsContract.TASK, remap = false)
abstract class CobblemonQuestsTaskMixin {

    @Redirect(method = CobblemonQuestsContract.REGISTERED,
            at = @At(value = "FIELD", target = CobblemonQuestsContract.CAUGHT, opcode = Opcodes.GETSTATIC),
            require = 1, allow = 1)
    private PokedexEntryProgress wildcrest$caught() {
        return PokedexEntryProgress.OWNED;
    }
}
