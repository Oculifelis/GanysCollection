package dev.oculifelis.ganys.block;

import net.minecraft.nbt.CompoundTag;
import dev.oculifelis.ganys.GanysSurface;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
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
    public Component getDefaultName() {
        return Component.translatable("container.ganyscollection.void_crate");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return ChestMenu.sixRows(id, inventory, this);
    }

    @Override
    public int getContainerSize() {
        return STORAGE + 1;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : items) if (!stack.isEmpty()) return false;
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot < STORAGE ? items.get(slot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        if (slot >= STORAGE) return ItemStack.EMPTY;
        ItemStack out = ContainerHelper.removeItem(items, slot, count);
        if (!out.isEmpty()) setChanged();
        return out;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return slot < STORAGE ? ContainerHelper.takeItem(items, slot) : ItemStack.EMPTY;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot >= STORAGE) return;
        items.set(slot, stack);
        if (stack.getCount() > getMaxStackSize()) stack.setCount(getMaxStackSize());
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        items.clear();
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items = NonNullList.withSize(STORAGE, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items);
    }

    @Override
    public void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, items);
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
