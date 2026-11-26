package dev.oculifelis.ganys.item;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

/**
 * A water bucket that never runs dry. It places water like the vanilla one, tops up a cauldron, fills any block with a
 * fluid handler by one bucket, and works from a dispenser, always staying where it is.
 */
public class InfiniteBucketItem extends BucketItem {
    /** Always shimmers, as in the original. */
    @Override
    public boolean isFoil(net.minecraft.world.item.ItemStack stack) {
        return true;
    }

    public InfiniteBucketItem(Properties properties) {
        super(Fluids.WATER, properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        return fillBlock(ctx.getLevel(), ctx.getClickedPos(), ctx.getClickedFace()) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    /** Fills a cauldron or a fluid tank at pos. */
    public static boolean fillBlock(Level level, BlockPos pos, Direction side) {
        BlockState state = level.getBlockState(pos);
        if (state.is(Blocks.CAULDRON) || state.is(Blocks.WATER_CAULDRON)) {
            if (!level.isClientSide()) {
                level.setBlockAndUpdate(pos, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3));
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
            }
            return true;
        }
        var handler = net.minecraftforge.fluids.FluidUtil.getFluidHandler(level, pos, side).resolve().orElse(null);
        if (handler == null) return false;
        if (!level.isClientSide()) {
            if (handler.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE) > 0) {
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
        }
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (hit.getType() != HitResult.Type.BLOCK) return InteractionResultHolder.pass(player.getItemInHand(hand));
        BlockPos pos = hit.getBlockPos();
        Direction dir = hit.getDirection();
        BlockPos beside = pos.relative(dir);
        if (!level.mayInteract(player, pos) || !player.mayUseItemAt(beside, dir, stack)) return InteractionResultHolder.fail(player.getItemInHand(hand));
        BlockPos place = canBlockContainFluid(level, pos, level.getBlockState(pos)) ? pos : beside;
        if (!emptyContents(player, level, place, hit, stack)) return InteractionResultHolder.fail(player.getItemInHand(hand));
        if (player instanceof ServerPlayer sp) CriteriaTriggers.PLACED_BLOCK.trigger(sp, place, stack);
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }

    public static final DefaultDispenseItemBehavior DISPENSE = new DefaultDispenseItemBehavior() {
        @Override
        public ItemStack execute(BlockSource source, ItemStack dispensed) {
            Direction facing = source.getBlockState().getValue(DispenserBlock.FACING);
            BlockPos target = source.getPos().relative(facing);
            if (!fillBlock(source.getLevel(), target, facing.getOpposite()) && dispensed.getItem() instanceof InfiniteBucketItem bucket) {
                bucket.emptyContents(null, source.getLevel(), target, null, dispensed);
            }
            return dispensed;
        }
    };
}
