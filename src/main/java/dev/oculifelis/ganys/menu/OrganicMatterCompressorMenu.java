package dev.oculifelis.ganys.menu;

import dev.oculifelis.ganys.GanysMachines;
import dev.oculifelis.ganys.OrganicMatter;
import dev.oculifelis.ganys.block.OrganicMatterCompressorBlockEntity;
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

/** Organic matter compressor slots: a 3x3 matter grid, the coal slot, the output, then the player inventory. */
public class OrganicMatterCompressorMenu extends AbstractContainerMenu {
    private static final int SIZE = OrganicMatterCompressorBlockEntity.SIZE;
    private final Container container;
    private final ContainerData data;

    public OrganicMatterCompressorMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(SIZE), new SimpleContainerData(2));
    }

    public OrganicMatterCompressorMenu(int id, Inventory inventory, Container container, ContainerData data) {
        super(GanysMachines.ORGANIC_MATTER_COMPRESSOR_MENU.get(), id);
        checkContainerSize(container, SIZE);
        checkContainerDataCount(data, 2);
        this.container = container;
        this.data = data;
        container.startOpen(inventory.player);
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                addSlot(new Slot(container, j + i * 3, 34 + j * 18, 18 + i * 18) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return OrganicMatter.yield(stack) > 0;
                    }
                });
            }
        }
        addSlot(new Slot(container, OrganicMatterCompressorBlockEntity.COAL, 126, 17) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.COAL);
            }
        });
        addSlot(new Slot(container, OrganicMatterCompressorBlockEntity.OUTPUT, 126, 53) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        PlayerSlots.add(this::addSlot, inventory, 8, 84);
        addDataSlots(data);
    }

    public int time() {
        return data.get(0);
    }

    public int matter() {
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
                if (!moveItemStackTo(stack, SIZE, SIZE + 36, index == OrganicMatterCompressorBlockEntity.OUTPUT)) return ItemStack.EMPTY;
            } else if (stack.is(Items.COAL)) {
                if (!moveItemStackTo(stack, OrganicMatterCompressorBlockEntity.COAL, OrganicMatterCompressorBlockEntity.COAL + 1, false)) return ItemStack.EMPTY;
            } else if (OrganicMatter.yield(stack) > 0) {
                if (!moveItemStackTo(stack, 0, OrganicMatterCompressorBlockEntity.MATTER_SLOTS, false)) return ItemStack.EMPTY;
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
