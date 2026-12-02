package dev.oculifelis.ganys.block;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import dev.oculifelis.ganys.GanysMachines;
import dev.oculifelis.ganys.OrganicMatter;
import dev.oculifelis.ganys.config.GanysConfig;
import dev.oculifelis.ganys.menu.OrganicMatterCompressorMenu;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import dev.oculifelis.ganys.util.ValueInput;
import dev.oculifelis.ganys.util.ValueOutput;
import org.jetbrains.annotations.Nullable;

/**
 * The organic matter compressor: nine matter slots, a coal slot and an output. It takes one item at a time from the
 * matter slots until it holds 144 matter, then burns one coal over 900 ticks to press a coal block. It only works deep
 * underground (at or below the configured height, 15 by default).
 */
public class OrganicMatterCompressorBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {
    public static final int MATTER_SLOTS = 9;
    public static final int COAL = 9;
    public static final int OUTPUT = 10;
    public static final int SIZE = 11;
    public static final int MATTER_PER_BLOCK = 144;
    public static final int PRESS_TIME = 900;
    private static final int[] ALL = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10};

    private NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private int matter;
    private int time = PRESS_TIME;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int id) {
            return id == 0 ? time : matter;
        }

        @Override
        public void set(int id, int value) {
            if (id == 0) time = value;
            else matter = value;
        }

        @Override
        public int getCount() {
            return 2;
        }
    };

    public OrganicMatterCompressorBlockEntity(BlockPos pos, BlockState state) {
        super(GanysMachines.ORGANIC_MATTER_COMPRESSOR_ENTITY.get(), pos, state);
    }

    public int matter() {
        return matter;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, OrganicMatterCompressorBlockEntity be) {
        if (pos.getY() > GanysConfig.compressorMaxY()) return;
        ItemStack out = be.items.get(OUTPUT);
        if (!out.isEmpty() && (!out.is(Items.COAL_BLOCK) || out.getCount() >= out.getMaxStackSize())) return;
        boolean changed = false;
        if (be.matter < MATTER_PER_BLOCK) {
            for (int i = 0; i < MATTER_SLOTS; i++) {
                ItemStack stack = be.items.get(i);
                int y = OrganicMatter.yield(stack);
                if (y <= 0) continue;
                be.matter += y;
                stack.shrink(1);
                changed = true;
                if (be.matter >= MATTER_PER_BLOCK) break;
            }
        }
        if (be.matter >= MATTER_PER_BLOCK) {
            ItemStack coal = be.items.get(COAL);
            if (coal.is(Items.COAL)) {
                if (--be.time <= 0) {
                    if (out.isEmpty()) be.items.set(OUTPUT, new ItemStack(Items.COAL_BLOCK));
                    else out.grow(1);
                    coal.shrink(1);
                    be.time = PRESS_TIME;
                    be.matter -= MATTER_PER_BLOCK;
                }
                changed = true;
            } else {
                be.time = PRESS_TIME;
            }
        }
        if (changed) be.setChanged();
    }

    public ContainerData data() {
        return data;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.ganyscollection.organic_matter_compressor");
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
        return new OrganicMatterCompressorMenu(id, inventory, this, data);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot == OUTPUT) return false;
        if (slot == COAL) return stack.is(Items.COAL);
        return OrganicMatter.yield(stack) > 0;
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
    protected void loadAdditional(CompoundTag nbtTag, HolderLookup.Provider nbtRegistries) {
        super.loadAdditional(nbtTag, nbtRegistries);
        ValueInput input = new ValueInput(nbtTag, nbtRegistries);
        items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        input.loadAll(items);
        matter = input.getIntOr("organic_matter", 0);
        time = input.getIntOr("time", PRESS_TIME);
    }

    @Override
    protected void saveAdditional(CompoundTag nbtTag, HolderLookup.Provider nbtRegistries) {
        super.saveAdditional(nbtTag, nbtRegistries);
        ValueOutput output = new ValueOutput(nbtTag, nbtRegistries);
        output.saveAll(items);
        output.putInt("organic_matter", matter);
        output.putInt("time", time);
    }
}
