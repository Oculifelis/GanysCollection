package dev.oculifelis.ganys.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Lava held in a metal casing. It glows, sets anything touching it alight and starts fires in burnable blocks nearby
 * the way lava does.
 */
public class DenseLavaCellBlock extends Block {
    public static final MapCodec<DenseLavaCellBlock> CODEC = simpleCodec(DenseLavaCellBlock::new);
    private static final VoxelShape COLLISION = Block.box(0, 0, 0, 16, 14, 16);

    public DenseLavaCellBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends DenseLavaCellBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return COLLISION;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean isPrecise) {
        if (!level.isClientSide()) entity.igniteForSeconds(5.0F);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.canSpreadFireAround(pos)) return;
        int passes = random.nextInt(3);
        BlockPos test = pos;
        for (int i = 0; i < passes; i++) {
            test = test.offset(random.nextInt(3) - 1, 1, random.nextInt(3) - 1);
            if (!level.isLoaded(test)) return;
            if (hasFlammableNeighbour(level, test)) {
                if (level.getBlockState(test).canBeReplaced()) level.setBlockAndUpdate(test, BaseFireBlock.getState(level, test));
                return;
            }
        }
        if (passes == 0) {
            for (int i = 0; i < 3; i++) {
                test = test.offset(random.nextInt(3) - 1, 0, random.nextInt(3) - 1);
                if (!level.isLoaded(test)) return;
                if (level.isEmptyBlock(test.above()) && level.getBlockState(test).ignitedByLava()) {
                    level.setBlockAndUpdate(test.above(), BaseFireBlock.getState(level, test.above()));
                }
            }
        }
    }

    private static boolean hasFlammableNeighbour(ServerLevel level, BlockPos pos) {
        for (Direction d : Direction.values()) {
            BlockPos p = pos.relative(d);
            if (level.isLoaded(p) && level.getBlockState(p).ignitedByLava()) return true;
        }
        return false;
    }
}
