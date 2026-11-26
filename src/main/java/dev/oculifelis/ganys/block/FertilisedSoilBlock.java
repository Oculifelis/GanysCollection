package dev.oculifelis.ganys.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TriState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.AttachedStemBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Soil that holds crops like farmland, never dries out or gets trampled, and gives the plant on top an extra growth
 * tick each time it is randomly ticked itself.
 */
public class FertilisedSoilBlock extends Block {
    public static final MapCodec<FertilisedSoilBlock> CODEC = simpleCodec(FertilisedSoilBlock::new);
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 15, 16);

    public FertilisedSoilBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends FertilisedSoilBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    public TriState canSustainPlant(BlockState state, BlockGetter level, BlockPos soilPos, Direction facing, BlockState plant) {
        Block block = plant.getBlock();
        if (block instanceof CropBlock || block instanceof StemBlock || block instanceof AttachedStemBlock) return TriState.TRUE;
        return TriState.DEFAULT;
    }

    /** Ticks the plant on top, as the original did for any plant. */
    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos above = pos.above();
        BlockState plant = level.getBlockState(above);
        Block block = plant.getBlock();
        if ((block instanceof VegetationBlock || block instanceof SugarCaneBlock || block instanceof CactusBlock) && plant.isRandomlyTicking()) {
            plant.randomTick(level, above, random);
        }
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return new ItemStack(Items.DIRT);
    }
}
