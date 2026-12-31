package io.lakio.wildcrest.companion.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.lakio.wildcrest.companion.endfreeze.EndFreezeContract;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

/**
 * Better End's features that keep what they place in a field or in shared objects place one at a time, as its other
 * scattered plants do: C2ME's threads share them, and one would change the state under another (ADR-014).
 * Applied only where it fits ({@code EndFreezeMixinPlugin}).
 */
@Pseudo
@Mixin(targets = {EndFreezeContract.WALL_FEATURE, EndFreezeContract.INVERTED_FEATURE, EndFreezeContract.BUILDING_FEATURE,
        EndFreezeContract.ISLAND_FEATURE, EndFreezeContract.ORE_LAYER_FEATURE, EndFreezeContract.GLOWSHROOM_FEATURE}, remap = false)
abstract class BetterEndSharedFeatureMixin {

    /** One lock a patched class, not one a feature: two features of one base share its static state (the walls' directions). */
    @Unique
    private static final Object wildcrest$PLACING = new Object();

    @WrapMethod(method = EndFreezeContract.PLACE)
    private boolean wildcrest$placeOneAtATime(FeaturePlaceContext<?> context, Operation<Boolean> place) {
        synchronized (wildcrest$PLACING) {
            return place.call(context);
        }
    }
}
