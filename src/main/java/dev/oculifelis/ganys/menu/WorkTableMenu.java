package dev.oculifelis.ganys.menu;

import dev.oculifelis.ganys.GanysWorks;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * Work table screens: one or two 3x3 crafting grids whose items stay in the table (or in the portable table's item)
 * when the screen is closed. Each grid has its own result slot.
 */
public class WorkTableMenu extends AbstractContainerMenu {
    private final Container backing;
    private final int grids;
    private final Player player;
    private final Grid[] views;
    private final ResultContainer[] results;
    private final ItemStack[] snapshot;
    /** Hotbar slot holding the portable table, or -1 for a placed table. */
    private final int heldSlot;

    /** Client side of a placed table. */
    public WorkTableMenu(int id, Inventory inventory, int grids) {
        this(grids == 2 ? GanysWorks.DUAL_WORK_TABLE_MENU.get() : GanysWorks.WORK_TABLE_MENU.get(), id, inventory, grids,
                new SimpleContainer(9 * grids), -1);
    }

    /** Server side of a placed table. */
    public WorkTableMenu(int id, Inventory inventory, int grids, Container table) {
        this(grids == 2 ? GanysWorks.DUAL_WORK_TABLE_MENU.get() : GanysWorks.WORK_TABLE_MENU.get(), id, inventory, grids, table, -1);
    }

    /** Client side of the portable dual work table. */
    public static WorkTableMenu portable(int id, Inventory inventory, int slot) {
        return new WorkTableMenu(GanysWorks.PORTABLE_DUAL_WORK_TABLE_MENU.get(), id, inventory, 2, new SimpleContainer(18), slot);
    }

    /** Server side of the portable dual work table: the grids are loaded from the held item. */
    public static WorkTableMenu portableServer(int id, Inventory inventory, int slot) {
        SimpleContainer items = new SimpleContainer(18);
        NonNullList<ItemStack> list = NonNullList.withSize(18, ItemStack.EMPTY);
        inventory.getItem(slot).getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(list);
        for (int i = 0; i < 18; i++) items.setItem(i, list.get(i));
        return new WorkTableMenu(GanysWorks.PORTABLE_DUAL_WORK_TABLE_MENU.get(), id, inventory, 2, items, slot);
    }

    private WorkTableMenu(MenuType<?> type, int id, Inventory inventory, int grids, Container backing, int heldSlot) {
        super(type, id);
        checkContainerSize(backing, 9 * grids);
        this.backing = backing;
        this.grids = grids;
        this.player = inventory.player;
        this.heldSlot = heldSlot;
        this.views = new Grid[grids];
        this.results = new ResultContainer[grids];
        this.snapshot = new ItemStack[9 * grids];
        java.util.Arrays.fill(snapshot, ItemStack.EMPTY);
        backing.startOpen(player);
        for (int g = 0; g < grids; g++) {
            views[g] = new Grid(g * 9);
            results[g] = new ResultContainer();
            int gridX = grids == 1 ? 30 : g == 0 ? 12 : 105;
            int resultX = grids == 1 ? 124 : g == 0 ? 75 : 168;
            addSlot(new ResultSlot(player, views[g], results[g], 0, resultX, 35));
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    addSlot(new Slot(views[g], j + i * 3, gridX + j * 18, 17 + i * 18));
                }
            }
        }
        int left = grids == 1 ? 8 : 19;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                addSlot(new Slot(inventory, j + (i + 1) * 9, left + j * 18, 84 + i * 18));
            }
        }
        for (int j = 0; j < 9; j++) {
            addSlot(j == heldSlot ? new Slot(inventory, j, left + j * 18, 142) {
                @Override
                public boolean mayPickup(Player player) {
                    return false;
                }

                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            } : new Slot(inventory, j, left + j * 18, 142));
        }
        if (!player.level().isClientSide()) {
            for (int g = 0; g < grids; g++) refresh(g);
        }
    }

    public int grids() {
        return grids;
    }

    public boolean portable() {
        return heldSlot >= 0;
    }

    private int invStart() {
        return grids * 10;
    }

    private void refresh(int g) {
        if (!(player instanceof ServerPlayer serverPlayer) || !(player.level() instanceof ServerLevel level)) return;
        CraftingInput input = views[g].asCraftInput();
        ItemStack result = ItemStack.EMPTY;
        Optional<RecipeHolder<CraftingRecipe>> recipe = level.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level);
        if (recipe.isPresent() && results[g].setRecipeUsed(serverPlayer, recipe.get())) {
            ItemStack made = recipe.get().value().assemble(input);
            if (made.isItemEnabled(level.enabledFeatures())) result = made;
        }
        results[g].setItem(0, result);
        int slot = g * 10;
        setRemoteSlot(slot, result);
        serverPlayer.connection.send(new ClientboundContainerSetSlotPacket(containerId, incrementStateId(), slot, result));
        for (int i = 0; i < 9; i++) snapshot[g * 9 + i] = backing.getItem(g * 9 + i).copy();
    }

    private void save() {
        if (heldSlot < 0 || player.level().isClientSide()) return;
        ItemStack held = player.getInventory().getItem(heldSlot);
        if (!held.is(GanysWorks.PORTABLE_DUAL_WORK_TABLE.get())) return;
        List<ItemStack> items = new ArrayList<>(18);
        for (int i = 0; i < 18; i++) items.add(backing.getItem(i).copy());
        held.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
    }

    @Override
    public void slotsChanged(Container container) {
        for (int g = 0; g < grids; g++) {
            if (views[g] == container) refresh(g);
        }
        save();
    }

    @Override
    public void broadcastChanges() {
        if (!player.level().isClientSide()) {
            boolean changed = false;
            for (int g = 0; g < grids; g++) {
                for (int i = 0; i < 9; i++) {
                    if (!ItemStack.matches(snapshot[g * 9 + i], backing.getItem(g * 9 + i))) {
                        refresh(g);
                        changed = true;
                        break;
                    }
                }
            }
            if (changed) save();
        }
        super.broadcastChanges();
    }

    @Override
    public void clicked(int slotIndex, int buttonNum, ContainerInput input, Player player) {
        if (heldSlot >= 0 && input == ContainerInput.SWAP && buttonNum == heldSlot) return;
        super.clicked(slotIndex, buttonNum, input, player);
    }

    @Override
    public boolean stillValid(Player player) {
        if (heldSlot >= 0) return player.getInventory().getItem(heldSlot).is(GanysWorks.PORTABLE_DUAL_WORK_TABLE.get());
        return backing.stillValid(player);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        save();
        backing.stopOpen(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack moved = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return moved;
        ItemStack stack = slot.getItem();
        moved = stack.copy();
        int inv = invStart();
        int end = inv + 36;
        if (index < inv && index % 10 == 0) {
            stack.getItem().onCraftedBy(stack, player);
            if (!moveItemStackTo(stack, inv, end, true)) return ItemStack.EMPTY;
            slot.onQuickCraft(stack, moved);
        } else if (index >= inv) {
            boolean placed = false;
            for (int g = 0; g < grids && !placed; g++) placed = moveItemStackTo(stack, g * 10 + 1, g * 10 + 10, false);
            if (!placed) {
                if (index < inv + 27) {
                    if (!moveItemStackTo(stack, inv + 27, end, false)) return ItemStack.EMPTY;
                } else if (!moveItemStackTo(stack, inv, inv + 27, false)) {
                    return ItemStack.EMPTY;
                }
            }
        } else if (!moveItemStackTo(stack, inv, end, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == moved.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        if (index < inv && index % 10 == 0) player.drop(stack, false, net.minecraft.util.Prediction.SERVER_ONLY);
        return moved;
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack carried, Slot target) {
        return !(target.container instanceof ResultContainer) && super.canTakeItemForPickAll(carried, target);
    }

    /** One 3x3 grid seen as a crafting container over its part of the table's slots. */
    private final class Grid implements CraftingContainer {
        private final int offset;

        Grid(int offset) {
            this.offset = offset;
        }

        @Override
        public int getWidth() {
            return 3;
        }

        @Override
        public int getHeight() {
            return 3;
        }

        @Override
        public List<ItemStack> getItems() {
            List<ItemStack> list = new ArrayList<>(9);
            for (int i = 0; i < 9; i++) list.add(backing.getItem(offset + i));
            return List.copyOf(list);
        }

        @Override
        public void fillStackedContents(StackedItemContents contents) {
            for (int i = 0; i < 9; i++) contents.accountSimpleStack(backing.getItem(offset + i));
        }

        @Override
        public int getContainerSize() {
            return 9;
        }

        @Override
        public boolean isEmpty() {
            for (int i = 0; i < 9; i++) if (!backing.getItem(offset + i).isEmpty()) return false;
            return true;
        }

        @Override
        public ItemStack getItem(int slot) {
            return backing.getItem(offset + slot);
        }

        @Override
        public ItemStack removeItem(int slot, int count) {
            ItemStack taken = backing.removeItem(offset + slot, count);
            if (!taken.isEmpty()) slotsChanged(this);
            return taken;
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            return backing.removeItemNoUpdate(offset + slot);
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            backing.setItem(offset + slot, stack);
            slotsChanged(this);
        }

        @Override
        public void setChanged() {
            backing.setChanged();
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public void clearContent() {
            for (int i = 0; i < 9; i++) backing.setItem(offset + i, ItemStack.EMPTY);
        }
    }
}
