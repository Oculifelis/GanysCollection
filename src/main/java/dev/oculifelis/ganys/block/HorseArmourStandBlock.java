package dev.oculifelis.ganys.block;

import dev.oculifelis.ganys.GanysSurface;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import javax.annotation.Nullable;

/**
 * A wooden horse on a stone plinth that shows one horse armour. It takes four spaces: one wide, two long and two high.
 * Part 0 is the front bottom and holds the block entity; bit 1 marks the back half, bit 2 the top half.
 */
public class HorseArmourStandBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, 3);
    private static final VoxelShape BOTTOM = Block.box(0, 0, 0, 16, 16, 16);
    private static final VoxelShape TOP = Block.box(3, 0, 3, 13, 12, 13);

    public HorseArmourStandBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PART, 0));
    }


    @Override
    public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
    }

    private static boolean back(int part) {
        return (part & 1) != 0;
    }

    private static boolean top(int part) {
        return (part & 2) != 0;
    }

    /** Where the part holding the block entity sits, seen from a part at this spot. */
    public static BlockPos mainPos(BlockPos pos, BlockState state) {
        int part = state.getValue(PART);
        BlockPos p = top(part) ? pos.below() : pos;
        return back(part) ? p.relative(state.getValue(FACING)) : p;
    }

    public static BlockPos partPos(BlockPos main, Direction facing, int part) {
        BlockPos p = back(part) ? main.relative(facing.getOpposite()) : main;
        return top(part) ? p.above() : p;
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        for (int part = 1; part < 4; part++) {
            BlockPos p = partPos(pos, facing, part);
            if (level.isOutsideBuildHeight(p) || !level.getWorldBorder().isWithinBounds(p) || !level.getBlockState(p).canBeReplaced(context))
                return null;
        }
        return defaultBlockState().setValue(FACING, facing);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide()) return;
        Direction facing = state.getValue(FACING);
        for (int part = 1; part < 4; part++) level.setBlock(partPos(pos, facing, part), state.setValue(PART, part), Block.UPDATE_ALL);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction dir, BlockState neighbourState, LevelAccessor level, BlockPos pos,
                                     BlockPos neighbourPos) {
        int part = state.getValue(PART);
        Direction facing = state.getValue(FACING);
        Direction vertical = top(part) ? Direction.DOWN : Direction.UP;
        Direction along = back(part) ? facing : facing.getOpposite();
        int want = dir == vertical ? part ^ 2 : dir == along ? part ^ 1 : -1;
        if (want < 0) return super.updateShape(state, dir, neighbourState, level, pos, neighbourPos);
        return neighbourState.is(this) && neighbourState.getValue(FACING) == facing && neighbourState.getValue(PART) == want
                ? state : Blocks.AIR.defaultBlockState();
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && player.isCreative() && state.getValue(PART) != 0) {
            BlockPos main = mainPos(pos, state);
            BlockState mainState = level.getBlockState(main);
            if (mainState.is(this) && mainState.getValue(PART) == 0) {
                level.setBlock(main, Blocks.AIR.defaultBlockState(), 35);
                level.levelEvent(player, 2001, main, Block.getId(mainState));
            }
        }
        super.playerWillDestroy(level, pos, state, player);
    }

        protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(mainPos(pos, state)) instanceof HorseArmourStandBlockEntity stand) || !stand.getArmour().isEmpty()
                || !stack.is(GanysSurface.HORSE_ARMOUR_STAND_ARMOUR)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide()) stand.setArmour(player.getAbilities().instabuild ? stack.copyWithCount(1) : stack.split(1));
        return ItemInteractionResult.SUCCESS;
    }

        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(mainPos(pos, state)) instanceof HorseArmourStandBlockEntity stand) || stand.getArmour().isEmpty())
            return InteractionResult.PASS;
        if (!level.isClientSide()) {
            ItemStack armour = stand.getArmour();
            stand.setArmour(ItemStack.EMPTY);
            if (!player.addItem(armour)) player.drop(armour, false);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return top(state.getValue(PART)) ? TOP : BOTTOM;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PART) == 0 ? new HorseArmourStandBlockEntity(pos, state) : null;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof HorseArmourStandBlockEntity stand)
            stand.dropArmour(pos);
        super.onRemove(state, level, pos, newState, moved);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemInteractionResult r = useItemOn(player.getItemInHand(hand), state, level, pos, player, hand, hit);
        if (r != ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION) return r.result();
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        return useWithoutItem(state, level, pos, player, hit);
    }
}
