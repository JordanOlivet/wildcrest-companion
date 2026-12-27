package io.lakio.wildcrest.companion.mixin;

import io.lakio.wildcrest.companion.charmkiln.CharmKiln;
import io.lakio.wildcrest.companion.charmkiln.CharmKilnContract;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import svenhjol.charm.feature.kilns.Kilns;

/**
 * A fired item taken from Charm's kiln with a shift-click gives Charm's advancement, as a plain click does (ADR-013).
 * Applied only where it fits ({@code CharmKilnMixinPlugin}).
 */
@Pseudo
@Mixin(targets = CharmKilnContract.MENU, remap = false)
abstract class CharmKilnMenuMixin {

    @Shadow
    @Final
    private static Kilns KILNS;

    // At the head, as Charm's own test: once the click is done, the slot is empty.
    @Inject(method = CharmKilnContract.CLICKED, at = @At("HEAD"), require = 1, allow = 1)
    private void wildcrest$countShiftClick(int slot, int button, ClickType click, Player player, CallbackInfo callback) {
        if (player.level().isClientSide || slot != CharmKilnContract.RESULT_SLOT) {
            return;
        }
        boolean filled = ((AbstractContainerMenu) (Object) this).getSlot(slot).hasItem();
        if (CharmKiln.missedByCharm(slot, click == ClickType.QUICK_MOVE, filled)) {
            KILNS.advancements.firedItem(player);
        }
    }
}
