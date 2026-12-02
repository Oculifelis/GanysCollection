package dev.oculifelis.ganys.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraftforge.common.IPlantable;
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
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Soil that holds crops like farmland, never dries out or gets trampled, and gives the plant on top an extra growth
 * tick each time it is randomly ticked itself.
 */
public class FertilisedSoilBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 15, 16);

    public FertilisedSoilBlock(Properties properties) {
        super(properties);
    }


    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    public boolean canSustainPlant(BlockState state, BlockGetter level, BlockPos soilPos, Direction facing, IPlantable plantable) {
        Block block = plantable.getPlant(level, soilPos.relative(facing)).getBlock();
        if (block instanceof CropBlock || block instanceof StemBlock || block instanceof AttachedStemBlock) return true;
        return super.canSustainPlant(state, level, soilPos, facing, plantable);
    }

    /** Ticks the plant on top, as the original did for any plant. */
    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos above = pos.above();
        BlockState plant = level.getBlockState(above);
        Block block = plant.getBlock();
        if ((block instanceof BushBlock || block instanceof SugarCaneBlock || block instanceof CactusBlock) && plant.isRandomlyTicking()) {
            plant.randomTick(level, above, random);
        }
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return new ItemStack(Items.DIRT);
    }
}
