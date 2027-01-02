package io.lakio.wildcrest.companion.mixin;

import com.cobblemon.mod.common.api.dialogue.ActiveDialogue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.lakio.wildcrest.companion.legendarytexts.LegendaryTexts;
import io.lakio.wildcrest.companion.legendarytexts.LegendaryTextsContract;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * A dialogue line computed by a script, as those of Legendary Monuments' trainers, gets a translation key (ADR-016). The
 * lines of other dialogues get one too: without a translation they show as they are.
 */
@Pseudo
@Mixin(targets = LegendaryTextsContract.DIALOGUE_TEXT, remap = false)
abstract class CobblemonDialogueTextMixin {

    @ModifyReturnValue(method = LegendaryTextsContract.DIALOGUE_LINE, at = @At("RETURN"))
    private MutableComponent wildcrest$translatable(MutableComponent line, ActiveDialogue dialogue) {
        return LegendaryTexts.text(line.getString(), dialogue.getPlayerEntity().getGameProfile().getName());
    }
}
