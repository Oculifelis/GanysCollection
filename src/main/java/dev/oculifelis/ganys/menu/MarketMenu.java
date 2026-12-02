package dev.oculifelis.ganys.menu;

import dev.oculifelis.ganys.GanysMachines;
import dev.oculifelis.ganys.block.MarketBlockEntity;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Market slots: the product and six prices are ghost slots only the owner can set (click with an item to show a copy,
 * click again to clear); then six payment slots, the purchase slot and the player inventory. Data slot 0 says whether
 * the viewer is the owner.
 */
public class MarketMenu extends AbstractContainerMenu {
    private static final int SIZE = MarketBlockEntity.SIZE;
    private final Container container;
    private final ContainerData data;

    public MarketMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(SIZE), new SimpleContainerData(1));
    }

    public MarketMenu(int id, Inventory inventory, Container container, ContainerData data) {
        super(GanysMachines.MARKET_MENU.get(), id);
        checkContainerSize(container, SIZE);
        checkContainerDataCount(data, 1);
        this.container = container;
        this.data = data;
        container.startOpen(inventory.player);
        addSlot(new GhostSlot(container, MarketBlockEntity.PRODUCT, 12, 29));
        for (int i = 0; i < MarketBlockEntity.PRICES; i++)
            addSlot(new GhostSlot(container, MarketBlockEntity.FIRST_PRICE + i, 55 + i * 18, 29));
        for (int i = 0; i < MarketBlockEntity.PRICES; i++) {
            int index = MarketBlockEntity.FIRST_PAYMENT + i;
            addSlot(new Slot(container, index, 8 + i * 18, 71) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return pays(index, stack);
                }
            });
        }
        addSlot(new Slot(container, MarketBlockEntity.PURCHASE, 141, 71) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        addStandardInventorySlots(inventory, 8, 110);
        addDataSlots(data);
    }

    private boolean pays(int slot, ItemStack stack) {
        return MarketBlockEntity.same(container.getItem(slot - MarketBlockEntity.PRICES), stack);
    }

    public boolean isOwner() {
        return data.get(0) == 1;
    }

    @Override
    public void clicked(int slotIndex, int button, ContainerInput input, Player player) {
        if (slotIndex >= 0 && slotIndex < slots.size() && slots.get(slotIndex) instanceof GhostSlot slot) {
            if (isOwner()) {
                if (slot.hasItem()) slot.set(ItemStack.EMPTY);
                else if (!getCarried().isEmpty()) slot.set(getCarried().copy());
            }
            return;
        }
        super.clicked(slotIndex, button, input, player);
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
        Slot slot = slots.get(index);
        if (index < MarketBlockEntity.FIRST_PAYMENT || !slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack moved = stack.copy();
        if (index >= SIZE) {
            boolean merged = false;
            for (int i = MarketBlockEntity.FIRST_PAYMENT; i < MarketBlockEntity.PURCHASE && !stack.isEmpty(); i++) {
                if (pays(i, stack) && moveItemStackTo(stack, i, i + 1, false)) merged = true;
            }
            if (!merged) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, SIZE, SIZE + 36, true)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == moved.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return moved;
    }

    /** A picture of an item: it can be set by the owner but never taken or filled by hand. */
    public static class GhostSlot extends Slot {
        public GhostSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public boolean mayPickup(Player player) {
            return false;
        }
    }
}
