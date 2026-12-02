package dev.oculifelis.ganys.block;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import dev.oculifelis.ganys.GanysMachines;
import dev.oculifelis.ganys.menu.MarketMenu;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import dev.oculifelis.ganys.util.ValueInput;
import dev.oculifelis.ganys.util.ValueOutput;
import org.jetbrains.annotations.Nullable;

/**
 * The market sells one product from its owner's ender chest. The owner sets the product and up to six prices with ghost
 * slots; a buyer (or a hopper) puts the payment in, and when every price is met the product comes out of the owner's ender
 * chest into the purchase slot. Payments wait in a profit buffer and move into the owner's ender chest one stack a tick.
 * Sales need the owner online, as in the original. After a minute with no sale it only checks every three seconds until
 * something changes.
 */
public class MarketBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {
    public static final int PRODUCT = 0;
    public static final int FIRST_PRICE = 1;
    public static final int FIRST_PAYMENT = 7;
    public static final int PRICES = 6;
    public static final int PURCHASE = 13;
    public static final int SIZE = 14;
    private static final int[] FACES = {7, 8, 9, 10, 11, 12, 13};

    private NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private final List<ItemStack> profits = new ArrayList<>();
    private @Nullable UUID owner;
    private String ownerName = "";
    private boolean sleeping;
    private int tries;

    public MarketBlockEntity(BlockPos pos, BlockState state) {
        super(GanysMachines.MARKET_ENTITY.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, MarketBlockEntity be) {
        if (!be.sleeping || level.getGameTime() % 60 == 0) {
            if (be.checkPurchase()) {
                be.makePurchase();
                be.tries = 0;
                be.sleeping = false;
                be.markChanged();
            } else if (++be.tries >= 20 * 60) {
                be.sleeping = true;
            }
        }
        be.addBufferToEnderChest();
    }

    public void setOwner(UUID owner, String name) {
        this.owner = owner;
        this.ownerName = name;
        setChanged();
    }

    public @Nullable UUID owner() {
        return owner;
    }

    public String ownerName() {
        return ownerName;
    }

    public boolean isOwner(Player player) {
        return owner != null && owner.equals(player.getUUID());
    }

    public List<ItemStack> profits() {
        return profits;
    }

    public void open(Player player) {
        if (owner == null) setOwner(player.getUUID(), player.getName().getString());  // placed by a command or a structure
        boolean isOwner = isOwner(player);
        SimpleContainerData data = new SimpleContainerData(1);
        data.set(0, isOwner ? 1 : 0);
        player.openMenu(new SimpleMenuProvider((id, inv, p) -> new MarketMenu(id, inv, this, data), Component.literal(ownerName)));
    }

    /** The owner's ender inventory, or null when the owner is offline. */
    public @Nullable Container ender() {
        ServerPlayer player = OnlinePlayers.get(level != null ? level.getServer() : null, owner);
        return player != null ? player.getEnderChestInventory() : null;
    }

    public static boolean same(ItemStack a, ItemStack b) {
        return !a.isEmpty() && !b.isEmpty() && ItemStack.isSameItemSameComponents(a, b);
    }

    private boolean checkPurchase() {
        ItemStack product = items.get(PRODUCT);
        if (product.isEmpty() || !hasStock()) return false;
        ItemStack out = items.get(PURCHASE);
        if (!out.isEmpty()) {
            if (!same(out, product)) return false;
            int size = out.getCount() + product.getCount();
            if (size > getMaxStackSize() || size > out.getMaxStackSize()) return false;
        }
        boolean anyPrice = false;
        for (int i = 0; i < PRICES; i++) {
            ItemStack price = items.get(FIRST_PRICE + i);
            ItemStack payment = items.get(FIRST_PAYMENT + i);
            if (price.isEmpty() && payment.isEmpty()) continue;
            if (price.isEmpty() || payment.isEmpty()) return false;
            if (price.getCount() > payment.getCount() || !same(price, payment)) return false;
            anyPrice = true;
        }
        return anyPrice;
    }

    private boolean hasStock() {
        Container ender = ender();
        if (ender == null) return false;
        ItemStack product = items.get(PRODUCT);
        int total = 0;
        for (int i = 0; i < ender.getContainerSize(); i++) {
            ItemStack stack = ender.getItem(i);
            if (same(product, stack) && (total += stack.getCount()) >= product.getCount()) return true;
        }
        return false;
    }

    private void makePurchase() {
        for (int i = 0; i < PRICES; i++) {
            ItemStack payment = items.get(FIRST_PAYMENT + i);
            if (payment.isEmpty()) continue;
            ItemStack price = items.get(FIRST_PRICE + i);
            payment.shrink(price.getCount());
            if (payment.isEmpty()) items.set(FIRST_PAYMENT + i, ItemStack.EMPTY);
            profits.add(price.copy());
        }
        ItemStack product = items.get(PRODUCT);
        Container ender = ender();
        int left = product.getCount();
        if (ender != null) {
            for (int i = 0; i < ender.getContainerSize() && left > 0; i++) {
                ItemStack stack = ender.getItem(i);
                if (!same(product, stack)) continue;
                int take = Math.min(left, stack.getCount());
                stack.shrink(take);
                if (stack.isEmpty()) ender.setItem(i, ItemStack.EMPTY);
                left -= take;
            }
            ender.setChanged();
        }
        ItemStack out = items.get(PURCHASE);
        if (out.isEmpty()) items.set(PURCHASE, product.copy());
        else out.grow(product.getCount());
    }

    private void addBufferToEnderChest() {
        if (profits.isEmpty()) return;
        Container ender = ender();
        if (ender == null) return;
        for (int p = 0; p < profits.size(); p++) {
            ItemStack profit = profits.get(p);
            int before = profit.getCount();
            insert(ender, profit);
            if (profit.isEmpty()) profits.remove(p);
            if (profit.getCount() != before) {
                ender.setChanged();
                super.setChanged();
                return;
            }
        }
    }

    private static void insert(Container target, ItemStack stack) {
        for (int i = 0; i < target.getContainerSize() && !stack.isEmpty(); i++) {
            ItemStack there = target.getItem(i);
            if (!there.isEmpty() && ItemStack.isSameItemSameComponents(there, stack)) {
                int move = Math.min(stack.getCount(), Math.min(target.getMaxStackSize(), there.getMaxStackSize()) - there.getCount());
                if (move > 0) {
                    there.grow(move);
                    stack.shrink(move);
                }
            }
        }
        for (int i = 0; i < target.getContainerSize() && !stack.isEmpty(); i++) {
            if (target.getItem(i).isEmpty()) {
                target.setItem(i, stack.split(Math.min(stack.getCount(), target.getMaxStackSize())));
            }
        }
    }

    private void markChanged() {
        super.setChanged();
    }

    /** Any change wakes the market so it checks for a sale again. */
    @Override
    public void setChanged() {
        super.setChanged();
        sleeping = false;
        tries = 0;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.ganyscollection.market");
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
        return new MarketMenu(id, inventory, this, new SimpleContainerData(1));
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot >= FIRST_PAYMENT && slot < FIRST_PAYMENT + PRICES && same(items.get(slot - PRICES), stack);
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return FACES;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot == PURCHASE;
    }

    /** Breaking it drops the payments, the purchase and any profits still waiting; the shown product and prices are only pictures. */
    public void dropContents(BlockPos pos) {
        for (int i = PRODUCT; i < FIRST_PAYMENT; i++) items.set(i, ItemStack.EMPTY);
        if (level != null) Containers.dropContents(level, pos, this);
        if (level != null) {
            for (ItemStack profit : profits) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), profit);
            profits.clear();
        }
    }

    @Override
    protected void loadAdditional(CompoundTag nbtTag, HolderLookup.Provider nbtRegistries) {
        super.loadAdditional(nbtTag, nbtRegistries);
        ValueInput input = new ValueInput(nbtTag, nbtRegistries);
        items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        input.loadAll(items);
        owner = input.read("owner", UUIDUtil.CODEC).orElse(null);
        ownerName = input.getStringOr("owner_name", "");
        profits.clear();
        input.listOrEmpty("profits", ItemStack.CODEC).forEach(profits::add);
    }

    @Override
    protected void saveAdditional(CompoundTag nbtTag, HolderLookup.Provider nbtRegistries) {
        super.saveAdditional(nbtTag, nbtRegistries);
        ValueOutput output = new ValueOutput(nbtTag, nbtRegistries);
        output.saveAll(items);
        output.storeNullable("owner", UUIDUtil.CODEC, owner);
        output.putString("owner_name", ownerName);
        ValueOutput.TypedOutputList<ItemStack> list = output.list("profits", ItemStack.CODEC);
        for (ItemStack profit : profits) if (!profit.isEmpty()) list.add(profit);
    }
}
