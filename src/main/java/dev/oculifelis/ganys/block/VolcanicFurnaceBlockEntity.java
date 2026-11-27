package dev.oculifelis.ganys.block;

import dev.oculifelis.ganys.GanysMachines;
import dev.oculifelis.ganys.VolcanicMelting;
import dev.oculifelis.ganys.menu.VolcanicFurnaceMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

/**
 * The volcanic furnace melts items into lava, using the amounts in the {@code volcanic_melting} data map, and stores up to
 * 16 buckets. It melts 1 mB a tick, or 200 mB a tick for each focused lava cell touching it. Empty buckets in the bucket
 * slot come out full. Pipes can drain the tank, and over half full it pushes lava into a tank above it.
 */
public class VolcanicFurnaceBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {
    public static final int MELT = 0;
    public static final int BUCKET = 1;
    public static final int OUTPUT = 2;
    public static final int SIZE = 3;
    public static final int CAPACITY = 16000;
    public static final int BUCKET_VOLUME = 1000;
    private static final int[] ALL = {MELT, BUCKET, OUTPUT};

    private NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private final LavaTank tank = new LavaTank(CAPACITY, false, true, this::setChanged);
    private int meltTime;
    private int currentMeltTime;
    private int cellCount = -1;
    private int fillRate = 1;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int id) {
            return switch (id) {
                case 0 -> tank.amount();
                case 1 -> meltTime & 0xFFFF;
                case 2 -> meltTime >>> 16;
                case 3 -> currentMeltTime & 0xFFFF;
                default -> currentMeltTime >>> 16;
            };
        }

        @Override
        public void set(int id, int value) {
            switch (id) {
                case 0 -> tank.set(value);
                case 1 -> meltTime = (meltTime & 0xFFFF0000) | (value & 0xFFFF);
                case 2 -> meltTime = (meltTime & 0xFFFF) | ((value & 0xFFFF) << 16);
                case 3 -> currentMeltTime = (currentMeltTime & 0xFFFF0000) | (value & 0xFFFF);
                default -> currentMeltTime = (currentMeltTime & 0xFFFF) | ((value & 0xFFFF) << 16);
            }
        }

        @Override
        public int getCount() {
            return 5;
        }
    };

    public VolcanicFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(GanysMachines.VOLCANIC_FURNACE_ENTITY.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, VolcanicFurnaceBlockEntity be) {
        if (be.cellCount < 0) {
            be.cellCount = FocusedLavaCellBlock.getCellCount(level, pos);
            be.fillRate = be.cellCount > 0 ? 200 * be.cellCount : 1;
            return;
        }
        boolean changed = be.ejectLava(level, pos);
        changed |= be.meltItems();
        changed |= be.fillBuckets();
        boolean lit = be.tank.amount() > 0;
        if (state.getValue(NetherMachineBlock.LIT) != lit) level.setBlock(pos, state.setValue(NetherMachineBlock.LIT, lit), Block.UPDATE_ALL);
        if (changed) be.setChanged();
    }

    /** Called when a neighbour changes, so the next tick counts the focused lava cells again. */
    public void recountCells() {
        cellCount = -1;
    }

    private boolean ejectLava(Level level, BlockPos pos) {
        if (tank.amount() <= CAPACITY / 2 || !level.getRandom().nextBoolean()) return false;
        ResourceHandler<FluidResource> above = level.getCapability(Capabilities.Fluid.BLOCK, pos.above(), Direction.DOWN);
        if (above == null) return false;
        int offered = Math.min(fillRate * 2, tank.amount());
        try (Transaction tx = Transaction.openRoot()) {
            int moved = above.insert(LavaTank.LAVA, offered, tx);
            tx.commit();
            if (moved <= 0) return false;
            tank.set(tank.amount() - moved);
            return true;
        }
    }

    private boolean meltItems() {
        if (meltTime <= 0) {
            ItemStack stack = items.get(MELT);
            int amount = VolcanicMelting.amount(stack);
            if (amount <= 0) return false;
            ItemStackTemplate t = stack.getCraftingRemainder();
            ItemStack remainder = t == null ? ItemStack.EMPTY : t.create();
            if (!remainder.isEmpty()) {
                ItemStack slot = items.get(BUCKET);
                if (slot.isEmpty()) items.set(BUCKET, remainder);
                else if (ItemStack.isSameItemSameComponents(slot, remainder) && slot.getCount() + remainder.getCount() <= slot.getMaxStackSize())
                    slot.grow(remainder.getCount());
                else return false;
            }
            currentMeltTime = meltTime = amount;
            stack.shrink(1);
            return true;
        }
        int amount = Math.min(fillRate, meltTime);
        if (tank.space() < amount) return false;
        meltTime -= amount;
        tank.set(tank.amount() + amount);
        return true;
    }

    private boolean fillBuckets() {
        if (!items.get(BUCKET).is(Items.BUCKET) || tank.amount() < BUCKET_VOLUME || !items.get(OUTPUT).isEmpty()) return false;
        tank.set(tank.amount() - BUCKET_VOLUME);
        items.get(BUCKET).shrink(1);
        items.set(OUTPUT, new ItemStack(Items.LAVA_BUCKET));
        return true;
    }

    public LavaTank tank() {
        return tank;
    }

    public int meltTime() {
        return meltTime;
    }

    public int fillRate() {
        return fillRate;
    }

    public ContainerData data() {
        return data;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.ganyscollection.volcanic_furnace");
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    public int getContainerSize() {
        return SIZE;
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return new VolcanicFurnaceMenu(id, inventory, this, data);
    }

    public static boolean meltable(ItemStack stack) {
        return VolcanicMelting.amount(stack) > 0;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == MELT ? meltable(stack) : slot == BUCKET && stack.is(Items.BUCKET);
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return ALL;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot == OUTPUT;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, items);
        tank.set(input.getIntOr("lava", 0));
        meltTime = input.getIntOr("melt_time", 0);
        currentMeltTime = input.getIntOr("current_melt_time", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
        output.putInt("lava", tank.amount());
        output.putInt("melt_time", meltTime);
        output.putInt("current_melt_time", currentMeltTime);
    }
}
