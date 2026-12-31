package io.lakio.wildcrest.companion.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.lakio.wildcrest.companion.endfreeze.EndFreezeContract;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Cobbleloots reads no chunk for a block outside the world's height (ADR-014). It tests a spot from the event of a chunk
 * being finished: Lithium's {@code getBlockState} fetches the chunk before it looks at the height, where the game looks
 * at the height first, and under C2ME the server thread then waits for the chunk it is finishing.
 * Applied only where it fits ({@code EndFreezeMixinPlugin}).
 */
@Pseudo
@Mixin(targets = EndFreezeContract.FILTERS, remap = false)
abstract class CobblelootsBlockFilterMixin {

    @WrapOperation(method = EndFreezeContract.BLOCK_FILTER, at = @At(value = "INVOKE", target = EndFreezeContract.READ_BLOCK),
            require = EndFreezeContract.BLOCK_READS, allow = EndFreezeContract.BLOCK_READS)
    private static BlockState wildcrest$readInsideTheWorld(ServerLevel level, BlockPos pos, Operation<BlockState> read) {
        return level.isOutsideBuildHeight(pos) ? Blocks.VOID_AIR.defaultBlockState() : read.call(level, pos);
    }
}
