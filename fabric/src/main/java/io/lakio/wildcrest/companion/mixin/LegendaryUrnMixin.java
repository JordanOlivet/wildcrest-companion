package io.lakio.wildcrest.companion.mixin;

import io.lakio.wildcrest.companion.legendarytexts.LegendaryTexts;
import io.lakio.wildcrest.companion.legendarytexts.LegendaryTextsContract;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The urns' messages have a translation, but the names they put in it are in English (ADR-016).
 */
@Pseudo
@Mixin(targets = {
        "com.jorgaomc.legendarymonuments.events.UrnEventHandler",
        "com.jorgaomc.legendarymonuments.items.UrnItem"
}, remap = false)
abstract class LegendaryUrnMixin {

    @Redirect(method = "*", at = @At(value = "INVOKE", target = LegendaryTextsContract.TRANSLATABLE))
    private static MutableComponent wildcrest$translatableNames(String key, Object[] values) {
        return LegendaryTexts.translatable(key, values);
    }
}
