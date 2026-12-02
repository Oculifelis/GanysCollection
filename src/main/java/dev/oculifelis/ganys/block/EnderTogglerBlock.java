package dev.oculifelis.ganys.block;

import com.mojang.serialization.MapCodec;
import dev.oculifelis.ganys.GanysEnd;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import javax.annotation.Nullable;

/**
 * The ender toggler. A redstone signal turns it into a see-through, walk-through space; a column of togglers stacked on top
 * of a powered one opens with it, from the bottom up, and closes again when the signal stops.
 */
public class EnderTogglerBlock extends Block {
    static final int DELAY = 1;

    public EnderTogglerBlock(Properties properties) {
        super(properties);
    }


    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        if (!old.is(GanysEnd.ENDER_TOGGLER_AIR.get())) level.scheduleTick(pos, this, DELAY);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos orientation, boolean moved) {
        if (!level.isClientSide()) level.scheduleTick(pos, this, DELAY);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (shouldOpen(level, pos)) EnderTogglerAirBlock.open(level, pos);
    }

    /** Open when powered, or when the space below is an open toggler. */
    static boolean shouldOpen(Level level, BlockPos pos) {
        return level.hasNeighborSignal(pos) || level.getBlockState(pos.below()).is(GanysEnd.ENDER_TOGGLER_AIR.get());
    }
}
