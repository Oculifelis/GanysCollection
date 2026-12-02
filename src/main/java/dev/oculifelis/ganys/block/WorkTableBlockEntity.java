package dev.oculifelis.ganys.block;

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
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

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
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items = NonNullList.withSize(9 * grids, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, items);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
    }
}
