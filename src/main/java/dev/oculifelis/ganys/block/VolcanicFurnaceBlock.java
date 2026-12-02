package dev.oculifelis.ganys.block;

import com.mojang.serialization.MapCodec;
import dev.oculifelis.ganys.GanysMachines;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;
import org.jspecify.annotations.Nullable;

/** The volcanic furnace block: glows while its tank holds lava and recounts focused lava cells when a neighbour changes. */
public class VolcanicFurnaceBlock extends NetherMachineBlock {
    public static final MapCodec<VolcanicFurnaceBlock> CODEC = simpleCodec(VolcanicFurnaceBlock::new);

    public VolcanicFurnaceBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends VolcanicFurnaceBlock> codec() {
        return CODEC;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean moved) {
        super.neighborChanged(state, level, pos, block, orientation, moved);
        if (level.getBlockEntity(pos) instanceof VolcanicFurnaceBlockEntity be) be.recountCells();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new VolcanicFurnaceBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, GanysMachines.VOLCANIC_FURNACE_ENTITY.get(), VolcanicFurnaceBlockEntity::serverTick);
    }
}
