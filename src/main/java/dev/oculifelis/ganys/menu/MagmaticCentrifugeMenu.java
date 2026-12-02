package dev.oculifelis.ganys.menu;

import dev.oculifelis.ganys.GanysMachines;
import dev.oculifelis.ganys.block.MagmaticCentrifugeBlockEntity;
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

/** Magmatic centrifuge slots: lava bucket in, empty bucket out, two materials, four results, then the player inventory. */
public class MagmaticCentrifugeMenu extends AbstractContainerMenu {
    private static final int SIZE = MagmaticCentrifugeBlockEntity.SIZE;
    private final Container container;
    private final ContainerData data;

    public MagmaticCentrifugeMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(SIZE), new SimpleContainerData(3));
    }

    public MagmaticCentrifugeMenu(int id, Inventory inventory, Container container, ContainerData data) {
        super(GanysMachines.MAGMATIC_CENTRIFUGE_MENU.get(), id);
        checkContainerSize(container, SIZE);
        checkContainerDataCount(data, 3);
        this.container = container;
        this.data = data;
        container.startOpen(inventory.player);
        addSlot(new Slot(container, MagmaticCentrifugeBlockEntity.FULL_BUCKET, 153, 31) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.LAVA_BUCKET);
            }
        });
        addSlot(output(MagmaticCentrifugeBlockEntity.EMPTY_BUCKET, 153, 111));
        addSlot(new Slot(container, MagmaticCentrifugeBlockEntity.MATERIAL_1, 30, 69));
        addSlot(new Slot(container, MagmaticCentrifugeBlockEntity.MATERIAL_2, 128, 69));
        addSlot(output(4, 71, 62));
        addSlot(output(5, 89, 62));
        addSlot(output(6, 71, 80));
        addSlot(output(7, 89, 80));
        PlayerSlots.add(this::addSlot, inventory, 8, 156);
        addDataSlots(data);
    }

    private Slot output(int index, int x, int y) {
        return new Slot(container, index, x, y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        };
    }

    public int lava() {
        return data.get(0);
    }

    public int angle() {
        return data.get(1);
    }

    public int turns() {
        return data.get(2);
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
                if (!moveItemStackTo(stack, SIZE, SIZE + 36, true)) return ItemStack.EMPTY;
            } else if (stack.is(Items.LAVA_BUCKET)) {
                if (!moveItemStackTo(stack, MagmaticCentrifugeBlockEntity.FULL_BUCKET, MagmaticCentrifugeBlockEntity.FULL_BUCKET + 1, false)) return ItemStack.EMPTY;
            } else if (!moveItemStackTo(stack, MagmaticCentrifugeBlockEntity.MATERIAL_1, MagmaticCentrifugeBlockEntity.MATERIAL_2 + 1, false)) {
                if (index < SIZE + 27) {
                    if (!moveItemStackTo(stack, SIZE + 27, SIZE + 36, false)) return ItemStack.EMPTY;
                } else if (!moveItemStackTo(stack, SIZE, SIZE + 27, false)) {
                    return ItemStack.EMPTY;
                }
            }
            if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            else slot.setChanged();
            if (stack.getCount() == moved.getCount()) return ItemStack.EMPTY;
            slot.onTake(player, stack);
        }
        return moved;
    }
}
