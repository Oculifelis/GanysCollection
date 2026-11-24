package dev.oculifelis.ganys.block;

import net.minecraft.world.ItemInteractionResult;
import com.mojang.serialization.MapCodec;
import dev.oculifelis.ganys.GanysSurface;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

/**
 * A single chest of soul sand. Items that touch it are pulled inside, anything else on it is slowed, and
 * right-clicking it with an item puts that stack in; it opens when nothing fits or the hand is empty.
 */
public class SoulChestBlock extends ChestBlock {
    public static final MapCodec<SoulChestBlock> CODEC = simpleCodec(SoulChestBlock::new);

    public SoulChestBlock(Properties properties) {
        super(properties, () -> GanysSurface.SOUL_CHEST_ENTITY.get());
    }

    @Override
    public MapCodec<SoulChestBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite()).setValue(TYPE, ChestType.SINGLE)
                .setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).getType() == Fluids.WATER);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbourState, LevelAccessor level, BlockPos pos,
                                     BlockPos neighbourPos) {
        return super.updateShape(state, direction, neighbourState, level, pos, neighbourPos).setValue(TYPE, ChestType.SINGLE);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SoulChestBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide()) return ItemInteractionResult.SUCCESS;
        if (level.getBlockEntity(pos) instanceof SoulChestBlockEntity chest) {
            ItemStack left = ItemHandlerHelper.insertItemStacked(new InvWrapper(chest), stack.copy(), false);
            if (left.getCount() < stack.getCount()) {
                player.setItemInHand(hand, left);
                return ItemInteractionResult.SUCCESS;
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity instanceof ItemEntity item) {
            if (level.isClientSide() || !item.isAlive() || item.getItem().isEmpty()) return;
            if (level.getBlockEntity(pos) instanceof SoulChestBlockEntity chest) {
                ItemStack left = ItemHandlerHelper.insertItemStacked(new InvWrapper(chest), item.getItem().copy(), false);
                if (left.isEmpty()) item.discard();
                else item.setItem(left);
            }
        } else {
            entity.setDeltaMovement(entity.getDeltaMovement().multiply(0.4, 1.0, 0.4));
        }
    }
}
