package dev.oculifelis.ganys.block;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import dev.oculifelis.ganys.GanysWorks;
import dev.oculifelis.ganys.menu.WorkTableMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import dev.oculifelis.ganys.util.ValueInput;
import dev.oculifelis.ganys.util.ValueOutput;

/** Holds the work table's grid: nine slots, or eighteen for the dual table. */
public class WorkTableBlockEntity extends BaseContainerBlockEntity {
    private final int grids;
    private NonNullList<ItemStack> items;

    public WorkTableBlockEntity(BlockPos pos, BlockState state) {
        super(GanysWorks.WORK_TABLE_ENTITY.get(), pos, state);
        this.grids = state.getBlock() instanceof WorkTableBlock table && table.dual() ? 2 : 1;
        this.items = NonNullList.withSize(9 * grids, ItemStack.EMPTY);
    }

    public int grids() {
        return grids;
    }

    @Override
    protected Component getDefaultName() {
        return getBlockState().getBlock().getName();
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
        return 9 * grids;
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return new WorkTableMenu(id, inventory, grids, this);
    }

    @Override
    protected void loadAdditional(CompoundTag nbtTag, HolderLookup.Provider nbtRegistries) {
        super.loadAdditional(nbtTag, nbtRegistries);
        ValueInput input = new ValueInput(nbtTag, nbtRegistries);
        items = NonNullList.withSize(9 * grids, ItemStack.EMPTY);
        input.loadAll(items);
    }

    @Override
    protected void saveAdditional(CompoundTag nbtTag, HolderLookup.Provider nbtRegistries) {
        super.saveAdditional(nbtTag, nbtRegistries);
        ValueOutput output = new ValueOutput(nbtTag, nbtRegistries);
        output.saveAll(items);
    }
}
