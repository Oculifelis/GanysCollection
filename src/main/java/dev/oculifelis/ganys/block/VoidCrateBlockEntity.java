package dev.oculifelis.ganys.block;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import dev.oculifelis.ganys.GanysSurface;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Six rows of storage plus one hidden last slot that destroys whatever is put in it. Hoppers and pipes fill the storage
 * first and then lose the overflow into that slot, so the crate never backs up.
 */
public class VoidCrateBlockEntity extends BaseContainerBlockEntity {
    public static final int STORAGE = 54;
    private NonNullList<ItemStack> items = NonNullList.withSize(STORAGE, ItemStack.EMPTY);

    public VoidCrateBlockEntity(BlockPos pos, BlockState state) {
        super(GanysSurface.VOID_CRATE_ENTITY.get(), pos, state);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.ganyscollection.void_crate");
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
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return ChestMenu.sixRows(id, inventory, this);
    }

    @Override
    public int getContainerSize() {
        return STORAGE + 1;
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot < STORAGE ? super.getItem(slot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        return slot < STORAGE ? super.removeItem(slot, count) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return slot < STORAGE ? super.removeItemNoUpdate(slot) : ItemStack.EMPTY;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot < STORAGE) super.setItem(slot, stack);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items = NonNullList.withSize(STORAGE, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items, registries);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
    }

    /** Comparator level from the storage slots only, so the hidden void slot never counts and a full crate reads 15. */
    public int comparatorSignal() {
        float fill = 0.0F;
        boolean any = false;
        for (ItemStack stack : items) {
            if (stack.isEmpty()) continue;
            fill += (float) stack.getCount() / Math.min(getMaxStackSize(), stack.getMaxStackSize());
            any = true;
        }
        return any ? Mth.floor(fill / STORAGE * 14.0F) + 1 : 0;
    }
}
