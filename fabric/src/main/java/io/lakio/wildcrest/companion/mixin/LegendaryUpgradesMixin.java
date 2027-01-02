package io.lakio.wildcrest.companion.mixin;

import io.lakio.wildcrest.companion.legendarytexts.LegendaryTexts;
import io.lakio.wildcrest.companion.legendarytexts.LegendaryTextsContract;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The Arc Phone's upgrade messages have a translation, but the application's name they put in it is in English (ADR-016).
 */
@Pseudo
@Mixin(targets = {
        "com.jorgaomc.legendarymonuments.screens.SystemUpgradesScreen"
}, remap = false)
abstract class LegendaryUpgradesMixin {

    @Redirect(method = "*", at = @At(value = "INVOKE", target = LegendaryTextsContract.TRANSLATABLE))
    private static MutableComponent wildcrest$translatableNames(String key, Object[] values) {
        return LegendaryTexts.translatable(key, values);
    }
}
