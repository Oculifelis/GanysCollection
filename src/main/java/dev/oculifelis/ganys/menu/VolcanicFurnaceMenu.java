package dev.oculifelis.ganys.menu;

import dev.oculifelis.ganys.GanysMachines;
import dev.oculifelis.ganys.block.VolcanicFurnaceBlockEntity;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Volcanic furnace slots: the melting slot, the bucket slot, the filled bucket output, then the player inventory. */
public class VolcanicFurnaceMenu extends AbstractContainerMenu {
    private static final int SIZE = VolcanicFurnaceBlockEntity.SIZE;
    private final Container container;
    private final ContainerData data;

    public VolcanicFurnaceMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(SIZE), new SimpleContainerData(5));
    }

    public VolcanicFurnaceMenu(int id, Inventory inventory, Container container, ContainerData data) {
        super(GanysMachines.VOLCANIC_FURNACE_MENU.get(), id);
        checkContainerSize(container, SIZE);
        checkContainerDataCount(data, 5);
        this.container = container;
        this.data = data;
        container.startOpen(inventory.player);
        addSlot(new Slot(container, VolcanicFurnaceBlockEntity.MELT, 48, 36) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return VolcanicFurnaceBlockEntity.meltable(stack);
            }
        });
        addSlot(new Slot(container, VolcanicFurnaceBlockEntity.BUCKET, 136, 17) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.BUCKET);
            }
        });
        addSlot(new Slot(container, VolcanicFurnaceBlockEntity.OUTPUT, 136, 53) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        PlayerSlots.add(this::addSlot, inventory, 8, 84);
        addDataSlots(data);
    }

    public int lava() {
        return data.get(0);
    }

    public int meltTime() {
        return (data.get(1) & 0xFFFF) | ((data.get(2) & 0xFFFF) << 16);
    }

    public int currentMeltTime() {
        return (data.get(3) & 0xFFFF) | ((data.get(4) & 0xFFFF) << 16);
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        container.stopOpen(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack moved = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            moved = stack.copy();
            if (index < SIZE) {
                if (!moveItemStackTo(stack, SIZE, SIZE + 36, index == VolcanicFurnaceBlockEntity.OUTPUT)) return ItemStack.EMPTY;
            } else if (stack.is(Items.BUCKET)) {
                if (!moveItemStackTo(stack, VolcanicFurnaceBlockEntity.BUCKET, VolcanicFurnaceBlockEntity.BUCKET + 1, false)) return ItemStack.EMPTY;
            } else if (VolcanicFurnaceBlockEntity.meltable(stack)) {
                if (!moveItemStackTo(stack, VolcanicFurnaceBlockEntity.MELT, VolcanicFurnaceBlockEntity.MELT + 1, false)) return ItemStack.EMPTY;
            } else if (index < SIZE + 27) {
                if (!moveItemStackTo(stack, SIZE + 27, SIZE + 36, false)) return ItemStack.EMPTY;
            } else if (!moveItemStackTo(stack, SIZE, SIZE + 27, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            else slot.setChanged();
            if (stack.getCount() == moved.getCount()) return ItemStack.EMPTY;
            slot.onTake(player, stack);
        }
        return moved;
    }
}
