package dev.oculifelis.ganys.block;

import dev.oculifelis.ganys.GanysEnd;
import dev.oculifelis.ganys.menu.FilteringHopperMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ContainerOrHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

/**
 * A hopper with five slots and up to five filter slots. A plain filter lets only the filter items in; an exclusive one lets
 * everything in but them. It pulls from the inventory above (or items lying on top) and pushes one item at a time where it
 * faces, waiting its kind's cooldown between moves. The creative speedy hopper deletes what it takes and hands out copies of
 * what it holds without running out.
 */
public class FilteringHopperBlockEntity extends BaseContainerBlockEntity implements Hopper {
    public static final int SIZE = 5;
    public static final int MAX_FILTERS = 5;

    private NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private final SimpleContainer filters = new SimpleContainer(MAX_FILTERS) {
        @Override
        public void setChanged() {
            super.setChanged();
            FilteringHopperBlockEntity.this.setChanged();
        }

        @Override
        public boolean stillValid(net.minecraft.world.entity.player.Player player) {
            return FilteringHopperBlockEntity.this.stillValid(player);
        }
    };
    private int cooldown;

    public FilteringHopperBlockEntity(BlockPos pos, BlockState state) {
        super(GanysEnd.FILTERING_HOPPER_ENTITY.get(), pos, state);
    }

    public FilteringHopperBlock.Kind kind() {
        return getBlockState().getBlock() instanceof FilteringHopperBlock block ? block.kind() : FilteringHopperBlock.Kind.SPEEDY;
    }

    public Container filters() {
        return filters;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FilteringHopperBlockEntity be) {
        if (--be.cooldown > 0) return;
        be.cooldown = 0;
        if (state.hasProperty(HopperBlock.ENABLED) && !state.getValue(HopperBlock.ENABLED)) return;
        FilteringHopperBlock.Kind kind = be.kind();
        boolean moved = kind == FilteringHopperBlock.Kind.CREATIVE ? be.creativeTick(level, state) : be.pull(level) | be.push(level, state);
        if (moved) {
            be.cooldown = kind.cooldown;
            be.setChanged();
        }
    }

    /** Whether the filter lets this item in. */
    public boolean passes(ItemStack stack) {
        FilteringHopperBlock.Kind kind = kind();
        if (kind.filters == 0) return true;
        for (int i = 0; i < kind.filters; i++) {
            ItemStack filter = filters.getItem(i);
            if (!filter.isEmpty() && ItemStack.isSameItemSameComponents(filter, stack)) return !kind.exclusive;
        }
        return kind.exclusive;
    }

    void entityInside(ItemEntity item) {
        if (cooldown > 0 || kind() == FilteringHopperBlock.Kind.CREATIVE) return;
        if (passes(item.getItem()) && HopperBlockEntity.addItem(this, item)) {
            cooldown = kind().cooldown;
            setChanged();
        }
    }

    private static @Nullable ResourceHandler<ItemResource> handler(ContainerOrHandler found, Direction side) {
        if (found.isEmpty()) return null;
        if (found.itemHandler() != null) return found.itemHandler();
        Container container = found.container();
        return container instanceof WorldlyContainer worldly ? new WorldlyContainerWrapper(worldly, side) : VanillaContainerWrapper.of(container);
    }

    /** The first slot that can take one more of this item, or -1. */
    private int roomFor(ItemStack stack) {
        for (int i = 0; i < SIZE; i++) {
            ItemStack there = items.get(i);
            if (!there.isEmpty() && ItemStack.isSameItemSameComponents(there, stack) && there.getCount() < there.getMaxStackSize()) return i;
        }
        for (int i = 0; i < SIZE; i++) if (items.get(i).isEmpty()) return i;
        return -1;
    }

    private void putOne(int slot, ItemStack stack) {
        ItemStack there = items.get(slot);
        if (there.isEmpty()) items.set(slot, stack.copyWithCount(1));
        else there.grow(1);
    }

    /** Takes one allowed item from the inventory above, or else picks up allowed items lying on top. */
    private boolean pull(Level level) {
        ResourceHandler<ItemResource> source = handler(HopperBlockEntity.getContainerOrHandlerAt(level, worldPosition.above(), Direction.DOWN), Direction.DOWN);
        if (source != null) {
            for (int i = 0; i < source.size(); i++) {
                ItemResource resource = source.getResource(i);
                if (resource.isEmpty() || source.getAmountAsLong(i) <= 0) continue;
                ItemStack stack = resource.toStack();
                if (!passes(stack)) continue;
                int slot = roomFor(stack);
                if (slot < 0) continue;
                try (Transaction tx = Transaction.openRoot()) {
                    if (source.extract(i, resource, 1, tx) == 1) {
                        tx.commit();
                        putOne(slot, stack);
                        return true;
                    }
                }
            }
            return false;
        }
        boolean took = false;
        for (ItemEntity item : HopperBlockEntity.getItemsAtAndAbove(level, this)) {
            if (passes(item.getItem()) && HopperBlockEntity.addItem(this, item)) took = true;
        }
        return took;
    }

    /** Pushes one item into whatever the hopper faces. */
    private boolean push(Level level, BlockState state) {
        Direction facing = state.getValue(HopperBlock.FACING);
        ResourceHandler<ItemResource> target = handler(HopperBlockEntity.getContainerOrHandlerAt(level, worldPosition.relative(facing), facing.getOpposite()), facing.getOpposite());
        if (target == null) return false;
        for (int i = 0; i < SIZE; i++) {
            ItemStack stack = items.get(i);
            if (stack.isEmpty()) continue;
            try (Transaction tx = Transaction.openRoot()) {
                if (target.insert(ItemResource.of(stack), 1, tx) == 1) {
                    tx.commit();
                    stack.shrink(1);
                    if (stack.isEmpty()) items.set(i, ItemStack.EMPTY);
                    return true;
                }
            }
        }
        return false;
    }

    /** Voids everything above and fills what it faces with copies of its own stacks. */
    private boolean creativeTick(Level level, BlockState state) {
        boolean worked = false;
        for (ItemEntity item : HopperBlockEntity.getItemsAtAndAbove(level, this)) {
            item.discard();
            worked = true;
        }
        ResourceHandler<ItemResource> source = handler(HopperBlockEntity.getContainerOrHandlerAt(level, worldPosition.above(), Direction.DOWN), Direction.DOWN);
        if (source != null) {
            for (int i = 0; i < source.size(); i++) {
                ItemResource resource = source.getResource(i);
                long amount = source.getAmountAsLong(i);
                if (resource.isEmpty() || amount <= 0) continue;
                try (Transaction tx = Transaction.openRoot()) {
                    if (source.extract(i, resource, (int) Math.min(amount, Integer.MAX_VALUE), tx) > 0) {
                        tx.commit();
                        worked = true;
                        break;
                    }
                }
            }
        }
        Direction facing = state.getValue(HopperBlock.FACING);
        ResourceHandler<ItemResource> target = handler(HopperBlockEntity.getContainerOrHandlerAt(level, worldPosition.relative(facing), facing.getOpposite()), facing.getOpposite());
        if (target != null) {
            for (ItemStack stack : items) {
                if (stack.isEmpty()) continue;
                try (Transaction tx = Transaction.openRoot()) {
                    if (target.insert(ItemResource.of(stack), stack.getCount(), tx) > 0) {
                        tx.commit();
                        worked = true;
                    }
                }
            }
        }
        return worked;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return passes(stack);
    }

    @Override
    public double getLevelX() {
        return worldPosition.getX() + 0.5;
    }

    @Override
    public double getLevelY() {
        return worldPosition.getY() + 0.5;
    }

    @Override
    public double getLevelZ() {
        return worldPosition.getZ() + 0.5;
    }

    @Override
    public boolean isGridAligned() {
        return true;
    }

    @Override
    protected Component getDefaultName() {
        return getBlockState().getBlock().getName();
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
    public int getContainerSize() {
        return SIZE;
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        int count = kind().filters;
        if (count == 0) return new HopperMenu(id, inventory, this);
        return new FilteringHopperMenu(count > 1 ? GanysEnd.ADVANCED_FILTERING_HOPPER_MENU.get() : GanysEnd.FILTERING_HOPPER_MENU.get(),
                id, inventory, this, filters, count, kind().exclusive);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, items);
        NonNullList<ItemStack> list = NonNullList.withSize(MAX_FILTERS, ItemStack.EMPTY);
        input.child("filters").ifPresent(child -> ContainerHelper.loadAllItems(child, list));
        for (int i = 0; i < MAX_FILTERS; i++) filters.setItem(i, list.get(i));
        cooldown = input.getIntOr("cooldown", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
        NonNullList<ItemStack> list = NonNullList.withSize(MAX_FILTERS, ItemStack.EMPTY);
        for (int i = 0; i < MAX_FILTERS; i++) list.set(i, filters.getItem(i));
        ContainerHelper.saveAllItems(output.child("filters"), list);
        output.putInt("cooldown", cooldown);
    }
}
