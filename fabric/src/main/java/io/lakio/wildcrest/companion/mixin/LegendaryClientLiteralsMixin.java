package io.lakio.wildcrest.companion.mixin;

import io.lakio.wildcrest.companion.legendarytexts.LegendaryTexts;
import io.lakio.wildcrest.companion.legendarytexts.LegendaryTextsContract;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * {@link LegendaryLiteralsMixin} for the classes of the client: the Arc Phone's screens and the sanctuary's (ADR-016).
 */
@Pseudo
@Mixin(targets = {
        "com.jorgaomc.legendarymonuments.client.SanctuaryScreen",
        "com.jorgaomc.legendarymonuments.client.SanctuaryScreen$1",
        "com.jorgaomc.legendarymonuments.client.SanctuaryScreen$2",
        "com.jorgaomc.legendarymonuments.packets.SanctuaryPacketRegistrarClient",
        "com.jorgaomc.legendarymonuments.screens.ArcPhoneScreen",
        "com.jorgaomc.legendarymonuments.screens.KeyItemsScreen",
        "com.jorgaomc.legendarymonuments.screens.QuestsScreen",
        "com.jorgaomc.legendarymonuments.screens.RegiStatueScreen",
        "com.jorgaomc.legendarymonuments.screens.SystemUpgradesScreen"
}, remap = false)
abstract class LegendaryClientLiteralsMixin {

    @Redirect(method = "*", at = @At(value = "INVOKE", target = LegendaryTextsContract.LITERAL))
    private static MutableComponent wildcrest$translatable(String english) {
        return LegendaryTexts.literal(english);
    }
}
