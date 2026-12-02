package dev.oculifelis.ganys.block;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import dev.oculifelis.ganys.GanysMachines;
import dev.oculifelis.ganys.GanysWorks;
import dev.oculifelis.ganys.menu.MagmaticCentrifugeMenu;
import dev.oculifelis.ganys.recipe.MagmaticCentrifugeRecipe;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import dev.oculifelis.ganys.util.ValueInput;
import dev.oculifelis.ganys.util.ValueOutput;
import org.jetbrains.annotations.Nullable;

/**
 * The magmatic centrifuge spins two materials with lava into new items, using {@code magmatic_centrifuge} recipes. A valid
 * pair turns the core one degree a tick, and after three full turns (1080 ticks) the recipe runs. Lava comes from lava
 * buckets in the bucket slot or from pipes, up to 16 buckets. A redstone signal stops it.
 */
public class MagmaticCentrifugeBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {
    public static final int FULL_BUCKET = 0;
    public static final int EMPTY_BUCKET = 1;
    public static final int MATERIAL_1 = 2;
    public static final int MATERIAL_2 = 3;
    public static final int FIRST_RESULT = 4;
    public static final int RESULTS = 4;
    public static final int SIZE = 8;
    public static final int CAPACITY = 16000;
    public static final int BUCKET_VOLUME = 1000;
    public static final int TURNS = 3;
    private static final int[] BOTTOM = {4, 5, 6, 7, EMPTY_BUCKET};
    private static final int[] TOP = {MATERIAL_1, MATERIAL_2};
    private static final int[] SIDES = {FULL_BUCKET};

    private NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private final LavaTank tank = new LavaTank(CAPACITY, true, false, this::setChanged);
    private int angle;
    private int turns;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int id) {
            return switch (id) {
                case 0 -> tank.amount();
                case 1 -> angle;
                default -> turns;
            };
        }

        @Override
        public void set(int id, int value) {
            switch (id) {
                case 0 -> tank.set(value);
                case 1 -> angle = value;
                default -> turns = value;
            }
        }

        @Override
        public int getCount() {
            return 3;
        }
    };

    public MagmaticCentrifugeBlockEntity(BlockPos pos, BlockState state) {
        super(GanysMachines.MAGMATIC_CENTRIFUGE_ENTITY.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, MagmaticCentrifugeBlockEntity be) {
        if (!(level instanceof ServerLevel server) || level.hasNeighborSignal(pos)) return;
        be.fillFromBucket();
        Optional<RecipeHolder<MagmaticCentrifugeRecipe>> recipe = be.recipe(server);
        boolean valid = recipe.isPresent() && be.tank.amount() >= recipe.get().value().lava();
        if (valid) {
            if (++be.angle >= 360) {
                be.angle -= 360;
                be.turns++;
            }
        } else {
            be.turns = 0;
            if (be.angle != 0) be.angle = Math.max(0, be.angle - 6);
        }
        if (be.turns >= TURNS) {
            if (valid) be.centrifuge(recipe.get().value());
            be.turns = 0;
        }
        be.setChanged();
    }

    private Optional<RecipeHolder<MagmaticCentrifugeRecipe>> recipe(ServerLevel level) {
        if (items.get(MATERIAL_1).isEmpty() || items.get(MATERIAL_2).isEmpty()) return Optional.empty();
        return level.getServer().getRecipeManager().getRecipeFor(GanysWorks.MAGMATIC_CENTRIFUGE_RECIPE.get(), input(), level);
    }

    private MagmaticCentrifugeRecipe.Input input() {
        return new MagmaticCentrifugeRecipe.Input(items.get(MATERIAL_1), items.get(MATERIAL_2));
    }

    private void fillFromBucket() {
        if (tank.space() < BUCKET_VOLUME || !items.get(FULL_BUCKET).is(Items.LAVA_BUCKET)) return;
        ItemStack empty = items.get(EMPTY_BUCKET);
        if (empty.isEmpty()) items.set(EMPTY_BUCKET, new ItemStack(Items.BUCKET));
        else if (empty.is(Items.BUCKET) && empty.getCount() < empty.getMaxStackSize()) empty.grow(1);
        else return;
        tank.set(tank.amount() + BUCKET_VOLUME);
        items.get(FULL_BUCKET).shrink(1);
    }

    private void centrifuge(MagmaticCentrifugeRecipe recipe) {
        if (tank.amount() < recipe.lava()) return;
        List<ItemStack> results = recipe.createResults();
        List<Integer> taken = new ArrayList<>();
        for (ItemStack result : results) {
            int slot = freeSlot(result, taken);
            if (slot < 0) return;
            taken.add(slot);
        }
        for (int i = 0; i < results.size(); i++) {
            ItemStack result = results.get(i);
            ItemStack there = items.get(taken.get(i));
            if (there.isEmpty()) items.set(taken.get(i), result.copy());
            else there.grow(result.getCount());
        }
        tank.set(tank.amount() - recipe.lava());
        boolean straight = recipe.straight(input());
        items.get(MATERIAL_1).shrink(straight ? recipe.firstCount() : recipe.secondCount());
        items.get(MATERIAL_2).shrink(straight ? recipe.secondCount() : recipe.firstCount());
    }

    private int freeSlot(ItemStack stack, List<Integer> taken) {
        for (int i = FIRST_RESULT; i < FIRST_RESULT + RESULTS; i++) {
            if (taken.contains(i)) continue;
            ItemStack there = items.get(i);
            if (there.isEmpty() || ItemStack.isSameItemSameComponents(there, stack) && there.getCount() + stack.getCount() <= there.getMaxStackSize()) return i;
        }
        return -1;
    }

    public LavaTank tank() {
        return tank;
    }

    public int angle() {
        return angle;
    }

    public int turns() {
        return turns;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.ganyscollection.magmatic_centrifuge");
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
        return new MagmaticCentrifugeMenu(id, inventory, this, data);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == FULL_BUCKET ? stack.is(Items.LAVA_BUCKET) : slot == MATERIAL_1 || slot == MATERIAL_2;
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return side == Direction.DOWN ? BOTTOM : side == Direction.UP ? TOP : SIDES;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot == EMPTY_BUCKET || slot >= FIRST_RESULT;
    }

    @Override
    protected void loadAdditional(CompoundTag nbtTag, HolderLookup.Provider nbtRegistries) {
        super.loadAdditional(nbtTag, nbtRegistries);
        ValueInput input = new ValueInput(nbtTag, nbtRegistries);
        items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        input.loadAll(items);
        tank.set(input.getIntOr("lava", 0));
        angle = input.getIntOr("angle", 0);
        turns = input.getIntOr("turns", 0);
    }

    @Override
    protected void saveAdditional(CompoundTag nbtTag, HolderLookup.Provider nbtRegistries) {
        super.saveAdditional(nbtTag, nbtRegistries);
        ValueOutput output = new ValueOutput(nbtTag, nbtRegistries);
        output.saveAll(items);
        output.putInt("lava", tank.amount());
        output.putInt("angle", angle);
        output.putInt("turns", turns);
    }
}
