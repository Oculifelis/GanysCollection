package dev.oculifelis.ganys.block;

import dev.oculifelis.ganys.GanysTags;
import dev.oculifelis.ganys.GanysItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeHooks;

/** A crop that grows only on tilled netherrack and needs no light. Bone meal adds one age. */
public class NetherCropBlock extends CropBlock {

    public NetherCropBlock(Properties properties) {
        super(properties);
    }


    @Override
    public ItemLike getBaseSeedId() {
        return GanysItems.seedOf(this);
    }

    @Override
    public boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(GanysTags.NETHER_CROP_SOIL);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return mayPlaceOn(level.getBlockState(pos.below()), level, pos.below());
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.isAreaLoaded(pos, 1)) return;
        int age = getAge(state);
        if (age < getMaxAge()) {
            float speed = getGrowthSpeed(this, level, pos);
            if (ForgeHooks.onCropsGrowPre(level, pos, state, random.nextInt((int) (25.0F / speed) + 1) == 0)) {
                level.setBlock(pos, getStateForAge(age + 1), 2);
                ForgeHooks.onCropsGrowPost(level, pos, state);
            }
        }
    }

    @Override
    public int getBonemealAgeIncrease(Level level) {
        return 1;
    }
}
