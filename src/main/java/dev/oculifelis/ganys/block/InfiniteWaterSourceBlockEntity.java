package dev.oculifelis.ganys.block;

import dev.oculifelis.ganys.GanysEnd;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/** Pushes a bucket of water into every neighbouring tank each tick and fills cauldrons beside the block. */
public class InfiniteWaterSourceBlockEntity extends BlockEntity {
    public InfiniteWaterSourceBlockEntity(BlockPos pos, BlockState state) {
        super(GanysEnd.INFINITE_WATER_SOURCE_ENTITY.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, InfiniteWaterSourceBlockEntity be) {
        for (Direction side : Direction.values()) {
            BlockPos at = pos.relative(side);
            if (!level.isLoaded(at)) continue;
            BlockState there = level.getBlockState(at);
            if (there.is(Blocks.CAULDRON) || (there.is(Blocks.WATER_CAULDRON) && there.getValue(LayeredCauldronBlock.LEVEL) < LayeredCauldronBlock.MAX_FILL_LEVEL)) {
                level.setBlockAndUpdate(at, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, LayeredCauldronBlock.MAX_FILL_LEVEL));
                continue;
            }
            if (there.is(GanysEnd.INFINITE_WATER_SOURCE.get())) continue;
            ResourceHandler<FluidResource> handler = level.getCapability(Capabilities.Fluid.BLOCK, at, side.getOpposite());
            if (handler == null) continue;
            try (Transaction tx = Transaction.openRoot()) {
                int moved = 0;
                for (int i = 0; i < handler.size() && moved < InfiniteWaterHandler.BUCKET; i++)
                    moved += handler.insert(i, InfiniteWaterHandler.WATER, InfiniteWaterHandler.BUCKET - moved, tx);
                if (moved > 0) tx.commit();
            }
        }
    }
}
