package dev.oculifelis.ganys.menu;

import dev.oculifelis.ganys.GanysEnd;
import dev.oculifelis.ganys.block.FilteringHopperBlockEntity;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The original filtering hopper GUI: five hopper slots, then one filter slot (or five on the advanced hoppers) that show a
 * copy of the clicked item, and the player inventory. Data slot 0 says whether the filter is exclusive.
 */
public class FilteringHopperMenu extends AbstractContainerMenu {
    private final Container container;
    private final int filterCount;
    private final ContainerData data;

    public static FilteringHopperMenu basic(int id, Inventory inventory) {
        return new FilteringHopperMenu(GanysEnd.FILTERING_HOPPER_MENU.get(), id, inventory, new SimpleContainer(FilteringHopperBlockEntity.SIZE),
                new SimpleContainer(FilteringHopperBlockEntity.MAX_FILTERS), 1, false);
    }

    public static FilteringHopperMenu advanced(int id, Inventory inventory) {
        return new FilteringHopperMenu(GanysEnd.ADVANCED_FILTERING_HOPPER_MENU.get(), id, inventory, new SimpleContainer(FilteringHopperBlockEntity.SIZE),
                new SimpleContainer(FilteringHopperBlockEntity.MAX_FILTERS), FilteringHopperBlockEntity.MAX_FILTERS, false);
    }

    public FilteringHopperMenu(MenuType<?> type, int id, Inventory inventory, Container container, Container filters, int filterCount, boolean exclusive) {
        super(type, id);
        checkContainerSize(container, FilteringHopperBlockEntity.SIZE);
        this.container = container;
        this.filterCount = filterCount;
        SimpleContainerData data = new SimpleContainerData(1);
        data.set(0, exclusive ? 1 : 0);
        this.data = data;
        container.startOpen(inventory.player);
        for (int i = 0; i < FilteringHopperBlockEntity.SIZE; i++) addSlot(new Slot(container, i, 44 + i * 18, 26) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return true;
            }
        });
        if (filterCount == 1) addSlot(new MarketMenu.GhostSlot(filters, 0, 80, 53));
        else for (int i = 0; i < filterCount; i++) addSlot(new MarketMenu.GhostSlot(filters, i, 62 + i * 18, 53));
        addStandardInventorySlots(inventory, 8, 84);
        addDataSlots(data);
    }

    public boolean exclusive() {
        return data.get(0) == 1;
    }

    public int filterCount() {
        return filterCount;
    }

    @Override
    public void clicked(int slotIndex, int button, ContainerInput input, Player player) {
        if (slotIndex >= 0 && slotIndex < slots.size() && slots.get(slotIndex) instanceof MarketMenu.GhostSlot slot) {
            if (slot.hasItem()) slot.set(ItemStack.EMPTY);
            else if (!getCarried().isEmpty()) slot.set(getCarried().copyWithCount(1));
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
        int hopper = FilteringHopperBlockEntity.SIZE;
        int first = hopper + filterCount;
        Slot slot = slots.get(index);
        if (!slot.hasItem() || (index >= hopper && index < first)) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack moved = stack.copy();
        if (index < hopper) {
            if (!moveItemStackTo(stack, first, first + 36, true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, hopper, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return moved;
    }
}
