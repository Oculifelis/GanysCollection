package dev.oculifelis.ganys.menu;

import dev.oculifelis.ganys.GanysMachines;
import dev.oculifelis.ganys.block.ThermalSmelterBlockEntity;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.FurnaceResultSlot;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Thermal smelter slots: the input, the furnace output, then the player inventory. */
public class ThermalSmelterMenu extends AbstractContainerMenu {
    private static final int SIZE = ThermalSmelterBlockEntity.SIZE;
    private final Container container;
    private final ContainerData data;
    private final Level level;

    public ThermalSmelterMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(SIZE), new SimpleContainerData(2));
    }

    public ThermalSmelterMenu(int id, Inventory inventory, Container container, ContainerData data) {
        super(GanysMachines.THERMAL_SMELTER_MENU.get(), id);
        checkContainerSize(container, SIZE);
        checkContainerDataCount(data, 2);
        this.container = container;
        this.data = data;
        this.level = inventory.player.level();
        container.startOpen(inventory.player);
        addSlot(new Slot(container, ThermalSmelterBlockEntity.INPUT, 56, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return ThermalSmelterBlockEntity.smeltable(level, stack);
            }
        });
        addSlot(new FurnaceResultSlot(inventory.player, container, ThermalSmelterBlockEntity.OUTPUT, 116, 35));
        PlayerSlots.add(this::addSlot, inventory, 8, 84);
        addDataSlots(data);
    }

    public int cookTime() {
        return data.get(0);
    }

    public int speed() {
        return data.get(1);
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
                if (!moveItemStackTo(stack, SIZE, SIZE + 36, index == ThermalSmelterBlockEntity.OUTPUT)) return ItemStack.EMPTY;
                if (index == ThermalSmelterBlockEntity.OUTPUT) slot.onQuickCraft(stack, moved);
            } else if (ThermalSmelterBlockEntity.smeltable(level, stack)) {
                if (!moveItemStackTo(stack, ThermalSmelterBlockEntity.INPUT, ThermalSmelterBlockEntity.INPUT + 1, false)) return ItemStack.EMPTY;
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
