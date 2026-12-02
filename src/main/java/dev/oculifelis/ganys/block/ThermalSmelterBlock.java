package dev.oculifelis.ganys.block;

import com.mojang.serialization.MapCodec;
import dev.oculifelis.ganys.GanysMachines;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** The thermal smelter block: lit while lava source blocks touch it. */
public class ThermalSmelterBlock extends NetherMachineBlock {
    public static final MapCodec<ThermalSmelterBlock> CODEC = simpleCodec(ThermalSmelterBlock::new);

    public ThermalSmelterBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends ThermalSmelterBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ThermalSmelterBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, GanysMachines.THERMAL_SMELTER_ENTITY.get(), ThermalSmelterBlockEntity::serverTick);
    }
}
