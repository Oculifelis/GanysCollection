package dev.oculifelis.ganys.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.oculifelis.ganys.GanysComponents;
import dev.oculifelis.ganys.GanysEnd;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import dev.oculifelis.ganys.block.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import javax.annotation.Nullable;

/**
 * The block shifter and entity shifter. Tag one with a tagged ender tag to link it to a receiver. While unpowered it pulls
 * the block (or the mobs and items) standing on the receiver onto itself; while powered it sends what stands on it to the
 * receiver.
 */
public class ShifterBlock extends BaseEntityBlock {

    private final boolean entities;

    public ShifterBlock(boolean entities, Properties properties) {
        super(properties);
        this.entities = entities;
    }

    public boolean entities() {
        return entities;
    }


    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

        protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
                                          BlockHitResult hit) {
        if (!stack.is(GanysEnd.ENDER_TAG.get())) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        GlobalPos target = GanysComponents.taggedInventory(stack);
        if (target == null || (target.dimension() == level.dimension() && target.pos().equals(pos))) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof ShifterBlockEntity shifter) {
            shifter.setReceiver(target);
            level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.3F, 0.6F);
        }
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos orientation, boolean moving) {
        if (level instanceof ServerLevel && level.getBlockEntity(pos) instanceof ShifterBlockEntity shifter)
            shifter.setPowered(level.hasNeighborSignal(pos));
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable net.minecraft.world.entity.LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.getBlockEntity(pos) instanceof ShifterBlockEntity shifter) shifter.setPowered(level.hasNeighborSignal(pos));
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ShifterBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, GanysEnd.SHIFTER_ENTITY.get(), ShifterBlockEntity::serverTick);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemInteractionResult r = useItemOn(player.getItemInHand(hand), state, level, pos, player, hand, hit);
        if (r != ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION) return r.result();
        return InteractionResult.PASS;
    }
}
