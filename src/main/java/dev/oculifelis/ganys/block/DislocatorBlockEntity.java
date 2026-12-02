package dev.oculifelis.ganys.block;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import dev.oculifelis.ganys.GanysMachines;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import dev.oculifelis.ganys.util.ValueInput;
import dev.oculifelis.ganys.util.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

/**
 * Dislocators break blocks and push the drops into an inventory. The plain one breaks the block in front on a rising
 * redstone edge and fills the inventory behind it. The sensoring one checks the block in front every 10 ticks against its
 * filter and breaks it while unpowered. The cubic one checks all six sides every 5 ticks and fills a random neighbouring
 * inventory. Drops with no room are dropped where the block was.
 */
public class DislocatorBlockEntity extends BlockEntity {
    private ItemStack filter = ItemStack.EMPTY;
    private boolean activated;
    private int cooldown;

    public DislocatorBlockEntity(BlockPos pos, BlockState state) {
        super(GanysMachines.DISLOCATOR_ENTITY.get(), pos, state);
    }

    public ItemStack filter() {
        return filter;
    }

    public void setFilter(ItemStack stack) {
        filter = stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1);
        setChanged();
    }

    /** Plain dislocator: called on a neighbour change. */
    public void onRedstone(ServerLevel level, BlockState state, boolean powered) {
        if (powered && !activated) {
            Direction facing = state.getValue(DislocatorBlock.FACING);
            breakInto(level, worldPosition, worldPosition.relative(facing), worldPosition.relative(facing.getOpposite()), facing);
        }
        if (activated != powered) {
            activated = powered;
            setChanged();
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, DislocatorBlockEntity be) {
        if (!(level instanceof ServerLevel server)) return;
        boolean cubic = state.getBlock() instanceof CubicDislocatorBlock;
        if (!cubic && !(state.getBlock() instanceof DislocatorBlock d && d.sensoring())) return;
        if (be.cooldown > 0) {
            be.cooldown--;
            return;
        }
        be.cooldown = cubic ? 5 : 10;
        if (be.filter.isEmpty() || level.getBestNeighborSignal(pos) > 0) return;
        if (cubic) {
            for (Direction d : Direction.values()) {
                BlockPos target = pos.relative(d);
                if (BlockDetectorBlockEntity.matches(level, target, be.filter)) {
                    Direction out = Direction.values()[level.getRandom().nextInt(6)];
                    breakInto(server, pos, target, pos.relative(out), out.getOpposite());
                }
            }
        } else {
            Direction facing = state.getValue(DislocatorBlock.FACING);
            BlockPos target = pos.relative(facing);
            if (BlockDetectorBlockEntity.matches(level, target, be.filter)) {
                breakInto(server, pos, target, pos.relative(facing.getOpposite()), facing);
            }
        }
    }

    /** True when a dislocator may break this block: not air, not unbreakable, not a fluid. */
    public static boolean breakable(Level level, BlockPos target) {
        BlockState state = level.getBlockState(target);
        if (state.isAir() || state.getBlock() instanceof LiquidBlock) return false;
        return state.getDestroySpeed(level, target) >= 0.0F;
    }

    /**
     * Breaks {@code target}, putting each drop into the inventory at {@code inventory} (through its face {@code side}) and
     * dropping what does not fit.
     */
    public static boolean breakInto(ServerLevel level, BlockPos self, BlockPos target, BlockPos inventory, Direction side) {
        if (!breakable(level, target)) return false;
        BlockState state = level.getBlockState(target);
        BlockEntity targetBe = level.getBlockEntity(target);
        List<ItemStack> drops = new ArrayList<>(Block.getDrops(state, level, target, targetBe));
        level.destroyBlock(target, false);
        @Nullable IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, inventory, side);
        for (ItemStack drop : drops) {
            ItemStack rest = handler == null ? drop : ItemHandlerHelper.insertItem(handler, drop, false);
            if (!rest.isEmpty()) Block.popResource(level, target, rest);
        }
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag nbtTag, HolderLookup.Provider nbtRegistries) {
        super.saveAdditional(nbtTag, nbtRegistries);
        ValueOutput out = new ValueOutput(nbtTag, nbtRegistries);
        out.store("filter", ItemStack.OPTIONAL_CODEC, filter);
        out.putBoolean("activated", activated);
    }

    @Override
    protected void loadAdditional(CompoundTag nbtTag, HolderLookup.Provider nbtRegistries) {
        super.loadAdditional(nbtTag, nbtRegistries);
        ValueInput in = new ValueInput(nbtTag, nbtRegistries);
        filter = in.read("filter", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        activated = in.getBooleanOr("activated", false);
    }
}
