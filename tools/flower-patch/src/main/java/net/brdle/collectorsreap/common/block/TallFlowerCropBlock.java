package net.brdle.collectorsreap.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** Method carrier only. The packager transplants updateShape into the exact baseline class. */
public abstract class TallFlowerCropBlock extends TallBushCropBlock {
    protected TallFlowerCropBlock(Properties properties) { super(properties); }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        // Short seedlings are valid single blocks. Keep the existing soil/survival behavior.
        if (isTall(state)) {
            DoubleBlockHalf half = state.getValue(HALF);
            Direction counterpart = half == DoubleBlockHalf.LOWER ? Direction.UP : Direction.DOWN;
            if (direction == counterpart
                    && (!neighbor.is(this) || neighbor.getValue(HALF) == half)) {
                // Normal neighbor destruction handles the lower-only loot table exactly once.
                return Blocks.AIR.defaultBlockState();
            }
        }
        return super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }
}
