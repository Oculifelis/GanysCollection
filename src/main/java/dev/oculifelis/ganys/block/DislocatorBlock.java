package dev.oculifelis.ganys.block;

import net.minecraft.world.level.block.state.properties.DirectionProperty;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.oculifelis.ganys.GanysMachines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import dev.oculifelis.ganys.block.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import javax.annotation.Nullable;

/**
 * The dislocator and sensoring dislocator. Placed like a piston, facing the block it breaks; drops go to the inventory
 * behind it. The sensoring one takes a filter like the block detector.
 */
public class DislocatorBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    private final boolean sensoring;

    public DislocatorBlock(Properties properties, boolean sensoring) {
        super(properties);
        this.sensoring = sensoring;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    public boolean sensoring() {
        return sensoring;
    }


    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite());
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos orientation, boolean movedByPiston) {
        if (!sensoring && level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof DislocatorBlockEntity be) {
            be.onRedstone(server, state, level.hasNeighborSignal(pos));
        }
    }

        protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!sensoring) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        return setFilter(stack, level, pos, player);
    }

        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!sensoring) return InteractionResult.PASS;
        return showFilter(level, pos, player);
    }

    static ItemInteractionResult setFilter(ItemStack stack, Level level, BlockPos pos, Player player) {
        if (stack.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof DislocatorBlockEntity be) {
            be.setFilter(stack);
            player.displayClientMessage(Component.translatable("block.ganyscollection.block_detector.set", stack.getHoverName()), true);
        }
        return ItemInteractionResult.SUCCESS;
    }

    static InteractionResult showFilter(Level level, BlockPos pos, Player player) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof DislocatorBlockEntity be) {
            if (player.isShiftKeyDown()) {
                be.setFilter(ItemStack.EMPTY);
                player.displayClientMessage(Component.translatable("block.ganyscollection.block_detector.cleared"), true);
            } else if (be.filter().isEmpty()) {
                player.displayClientMessage(Component.translatable("block.ganyscollection.block_detector.empty"), true);
            } else {
                player.displayClientMessage(Component.translatable("block.ganyscollection.block_detector.set", be.filter().getHoverName()), true);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DislocatorBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() || !sensoring ? null
                : createTickerHelper(type, GanysMachines.DISLOCATOR_ENTITY.get(), DislocatorBlockEntity::serverTick);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemInteractionResult r = useItemOn(player.getItemInHand(hand), state, level, pos, player, hand, hit);
        if (r != ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION) return r.result();
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        return useWithoutItem(state, level, pos, player, hit);
    }
}
