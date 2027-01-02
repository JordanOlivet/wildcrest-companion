package io.lakio.wildcrest.companion.mixin;

import io.lakio.wildcrest.companion.legendarytexts.LegendaryTexts;
import io.lakio.wildcrest.companion.legendarytexts.LegendaryTextsContract;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * The Arc Phone draws some of its English texts as plain strings, and measures them first: both read the translation
 * (ADR-016). Not every screen makes every call, so only the first is required.
 */
@Pseudo
@Mixin(targets = {
        "com.jorgaomc.legendarymonuments.screens.LegendaryTrackingScreen",
        "com.jorgaomc.legendarymonuments.screens.QuestsScreen",
        "com.jorgaomc.legendarymonuments.screens.SystemUpgradesScreen"
}, remap = false)
abstract class LegendaryDrawnTextsMixin {

    @ModifyArg(method = "*", at = @At(value = "INVOKE", target = LegendaryTextsContract.DRAW))
    private static String wildcrest$drawn(String english) {
        return LegendaryTexts.drawn(english);
    }

    @ModifyArg(method = "*", at = @At(value = "INVOKE", target = LegendaryTextsContract.DRAW_CENTERED), require = 0)
    private static String wildcrest$centered(String english) {
        return LegendaryTexts.drawn(english);
    }

    @ModifyArg(method = "*", at = @At(value = "INVOKE", target = LegendaryTextsContract.WIDTH), require = 0)
    private static String wildcrest$measured(String english) {
        return LegendaryTexts.drawn(english);
    }

    @ModifyArg(method = "*", at = @At(value = "INVOKE", target = LegendaryTextsContract.CUT_TO_WIDTH), require = 0)
    private static String wildcrest$cut(String english) {
        return LegendaryTexts.drawn(english);
    }
}
