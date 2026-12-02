package dev.oculifelis.ganys.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jetbrains.annotations.Nullable;

/**
 * A pillar stacked on top of a chest (up to 16 high) that reaches down to it: using the pillar opens the chest, and hoppers
 * and pipes on the pillar move items in and out of the chest.
 */
public class ChestPropellantBlock extends BaseEntityBlock {
    public static final MapCodec<ChestPropellantBlock> CODEC = simpleCodec(ChestPropellantBlock::new);
    public static final int MAX_PILE_SIZE = 17;
    private static final VoxelShape SHAPE = Block.box(1.12, 0, 1.12, 14.88, 16, 14.88);

    public ChestPropellantBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<ChestPropellantBlock> codec() {
        return CODEC;
    }

    /** The first block under the pillar that holds items and is not another propellant, or null. */
    public static @Nullable BlockPos target(Level level, BlockPos pos) {
        for (int i = 1; i < MAX_PILE_SIZE; i++) {
            BlockPos p = pos.below(i);
            BlockState s = level.getBlockState(p);
            if (s.getBlock() instanceof ChestPropellantBlock) continue;
            if (level.getCapability(Capabilities.ItemHandler.BLOCK, p, s, level.getBlockEntity(p), null) != null) return p;
            return null;
        }
        return null;
    }

    private static BlockHitResult moved(BlockHitResult hit, BlockPos from, BlockPos to) {
        Vec3 shift = Vec3.atLowerCornerOf(to.subtract(from));
        return new BlockHitResult(hit.getLocation().add(shift), hit.getDirection(), to, false);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (stack.is(asItem())) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        BlockPos target = target(level, pos);
        if (target == null) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        return level.getBlockState(target).useItemOn(stack, level, player, hand, moved(hit, pos, target));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        BlockPos target = target(level, pos);
        if (target == null) return InteractionResult.PASS;
        return level.getBlockState(target).useWithoutItem(level, player, moved(hit, pos, target));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ChestPropellantBlockEntity(pos, state);
    }
}
