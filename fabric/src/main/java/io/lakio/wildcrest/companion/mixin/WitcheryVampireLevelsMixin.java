package io.lakio.wildcrest.companion.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.sterner.witchery.handler.vampire.VampireLeveling;
import io.lakio.wildcrest.companion.witcheryfaults.WitcheryFaults;
import io.lakio.wildcrest.companion.witcheryfaults.WitcheryFaultsContract;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * A vampire of level 2 has a quest, so its villagers count toward level 3 (ADR-017): Witchery's table of what each
 * level asks for starts at level 3. Applied only where it fits ({@code WitcheryFaultsMixinPlugin}).
 */
@Pseudo
@Mixin(targets = WitcheryFaultsContract.VAMPIRE_LEVELS, remap = false)
abstract class WitcheryVampireLevelsMixin {

    @ModifyExpressionValue(method = WitcheryFaultsContract.STATIC_INITIALIZER,
            at = @At(value = "INVOKE", target = WitcheryFaultsContract.MAP_OF))
    private static Map<Integer, VampireLeveling.Requirement> wildcrest$withLevelTwo(Map<Integer, VampireLeveling.Requirement> requirements) {
        return WitcheryFaults.completed(requirements, () -> new VampireLeveling.Requirement(
                ResourceLocation.fromNamespaceAndPath(WitcheryFaultsContract.MOD_ID, WitcheryFaultsContract.FORGOTTEN_PAGE),
                null, null, null, null, null, null));
    }
}
