package dev.oculifelis.ganys.block;

import com.mojang.serialization.MapCodec;
import dev.oculifelis.ganys.GanysEnd;
import dev.oculifelis.ganys.config.GanysConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/** An open ender toggler: invisible, walk-through and unbreakable, with a few portal sparks. It closes when unpowered. */
public class EnderTogglerAirBlock extends Block {
    public static final MapCodec<EnderTogglerAirBlock> CODEC = simpleCodec(EnderTogglerAirBlock::new);

    public EnderTogglerAirBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends EnderTogglerAirBlock> codec() {
        return CODEC;
    }

    static void open(Level level, BlockPos pos) {
        level.setBlock(pos, GanysEnd.ENDER_TOGGLER_AIR.get().defaultBlockState(), Block.UPDATE_ALL);
        teleportSound(level, pos);
    }

    static void close(Level level, BlockPos pos) {
        level.setBlock(pos, GanysEnd.ENDER_TOGGLER.get().defaultBlockState(), Block.UPDATE_ALL);
        teleportSound(level, pos);
    }

    private static void teleportSound(Level level, BlockPos pos) {
        if (GanysConfig.enderTogglerSound())
            level.playSound(null, pos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 0.5F, 1.0F);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean moved) {
        if (!level.isClientSide()) level.scheduleTick(pos, this, EnderTogglerBlock.DELAY);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!EnderTogglerBlock.shouldOpen(level, pos)) close(level, pos);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return true;
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return new ItemStack(GanysEnd.ENDER_TOGGLER.get());
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        for (int i = 0; i < 2; i++) {
            double x = pos.getX() + 0.5, y = pos.getY() + 0.5, z = pos.getZ() + 0.5;
            boolean alongX = random.nextBoolean();
            double offset = (random.nextDouble() - 0.5) * 0.9;
            level.addParticle(ParticleTypes.PORTAL, alongX ? x + offset : x, y + (random.nextDouble() - 0.5) * 0.9, alongX ? z : z + offset,
                    0.0, 0.0, 0.0);
        }
    }
}
