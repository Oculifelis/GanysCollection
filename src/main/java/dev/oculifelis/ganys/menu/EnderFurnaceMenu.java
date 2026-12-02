package dev.oculifelis.ganys.menu;

import dev.oculifelis.ganys.EnderFurnaceFuel;
import dev.oculifelis.ganys.GanysWorks;
import dev.oculifelis.ganys.block.EnderFurnaceBlockEntity;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Ender furnace screen slots: fuel, four inputs in a square, one output, then the player inventory. */
public class EnderFurnaceMenu extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;

    public EnderFurnaceMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(EnderFurnaceBlockEntity.SIZE), new SimpleContainerData(3));
    }

    public EnderFurnaceMenu(int id, Inventory inventory, Container container, ContainerData data) {
        super(GanysWorks.ENDER_FURNACE_MENU.get(), id);
        checkContainerSize(container, EnderFurnaceBlockEntity.SIZE);
        checkContainerDataCount(data, 3);
        this.container = container;
        this.data = data;
        container.startOpen(inventory.player);
        addSlot(new Slot(container, EnderFurnaceBlockEntity.FUEL, 13, 44) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return EnderFurnaceFuel.burnTime(stack) > 0;
            }
        });
        addSlot(new Slot(container, 1, 51, 26));
        addSlot(new Slot(container, 2, 69, 26));
        addSlot(new Slot(container, 3, 51, 44));
        addSlot(new Slot(container, 4, 69, 44));
        addSlot(new Slot(container, EnderFurnaceBlockEntity.OUTPUT, 128, 34) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        PlayerSlots.add(this::addSlot, inventory, 8, 84);
        addDataSlots(data);
    }

    public int burnScaled(int scale) {
        int current = data.get(1);
        return current == 0 ? 0 : data.get(0) * scale / current;
    }

    public int cookScaled(int scale) {
        return data.get(2) * scale / EnderFurnaceBlockEntity.COOK_TIME;
    }

    public boolean isLit() {
        return data.get(0) > 0;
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
            int size = EnderFurnaceBlockEntity.SIZE;
            if (index == EnderFurnaceBlockEntity.OUTPUT) {
                if (!moveItemStackTo(stack, size, size + 36, true)) return ItemStack.EMPTY;
                slot.onQuickCraft(stack, moved);
            } else if (index >= size) {
                if (EnderFurnaceFuel.burnTime(stack) > 0) {
                    if (!moveItemStackTo(stack, 0, 1, false) && !moveItemStackTo(stack, 1, 5, false)) return ItemStack.EMPTY;
                } else if (!moveItemStackTo(stack, 1, 5, false)) {
                    if (index < size + 27) {
                        if (!moveItemStackTo(stack, size + 27, size + 36, false)) return ItemStack.EMPTY;
                    } else if (!moveItemStackTo(stack, size, size + 27, false)) {
                        return ItemStack.EMPTY;
                    }
                }
            } else if (!moveItemStackTo(stack, size, size + 36, false)) {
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
