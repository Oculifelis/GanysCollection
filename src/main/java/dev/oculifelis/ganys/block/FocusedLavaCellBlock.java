package dev.oculifelis.ganys.block;

import com.mojang.serialization.MapCodec;
import dev.oculifelis.ganys.GanysWorks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;

/** A dense lava cell set in quartz to aim its heat. Furnaces that use focused cells count them with {@link #getCellCount}. */
public class FocusedLavaCellBlock extends Block {
    public static final MapCodec<FocusedLavaCellBlock> CODEC = simpleCodec(FocusedLavaCellBlock::new);

    public FocusedLavaCellBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends FocusedLavaCellBlock> codec() {
        return CODEC;
    }

    /** How many focused lava cells touch this position on its six faces. */
    public static int getCellCount(BlockGetter level, BlockPos pos) {
        int count = 0;
        for (Direction d : Direction.values()) {
            if (level.getBlockState(pos.relative(d)).is(GanysWorks.FOCUSED_LAVA_CELL.get())) count++;
        }
        return count;
    }
}
