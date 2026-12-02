package dev.oculifelis.ganys.block;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import dev.oculifelis.ganys.EnderFurnaceFuel;
import dev.oculifelis.ganys.GanysWorks;
import dev.oculifelis.ganys.menu.EnderFurnaceMenu;
import dev.oculifelis.ganys.recipe.EnderFurnaceRecipe;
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
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import dev.oculifelis.ganys.util.ValueInput;
import dev.oculifelis.ganys.util.ValueOutput;
import org.jetbrains.annotations.Nullable;

/**
 * The ender furnace: one fuel slot, four input slots and one output. A recipe takes one of each filled input slot and
 * cooks for 200 ticks. Fuel is only lit while something can be made. Hoppers feed inputs from the top, fuel from the
 * sides and take the output from below.
 */
public class EnderFurnaceBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {
    public static final int FUEL = 0;
    public static final int FIRST_INPUT = 1;
    public static final int INPUTS = 4;
    public static final int OUTPUT = 5;
    public static final int SIZE = 6;
    public static final int COOK_TIME = 200;
    private static final int[] TOP = {1, 2, 3, 4};
    private static final int[] BOTTOM = {OUTPUT};
    private static final int[] SIDES = {FUEL};

    private NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private int burnTime;
    private int currentBurnTime;
    private int cookTime;
    private boolean dirty = true;
    private @Nullable RecipeHolder<EnderFurnaceRecipe> cached;
    private boolean canSmelt;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int id) {
            return switch (id) {
                case 0 -> burnTime;
                case 1 -> currentBurnTime;
                default -> cookTime;
            };
        }

        @Override
        public void set(int id, int value) {
            switch (id) {
                case 0 -> burnTime = value;
                case 1 -> currentBurnTime = value;
                default -> cookTime = value;
            }
        }

        @Override
        public int getCount() {
            return 3;
        }
    };

    public EnderFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(GanysWorks.ENDER_FURNACE_ENTITY.get(), pos, state);
    }

    private static ItemStack remainderOf(ItemStack stack) {
        return stack.getCraftingRemainingItem();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, EnderFurnaceBlockEntity be) {
        if (!(level instanceof ServerLevel server)) return;
        boolean changed = false;
        if (be.burnTime > 0) be.burnTime--;
        if (be.canSmelt(server) && be.burnTime <= 0) {
            be.currentBurnTime = be.burnTime = EnderFurnaceFuel.burnTime(be.items.get(FUEL));
            if (be.burnTime > 0) {
                ItemStack fuel = be.items.get(FUEL);
                ItemStack remainder = remainderOf(fuel);
                fuel.shrink(1);
                if (fuel.isEmpty() && !remainder.isEmpty()) be.items.set(FUEL, remainder);
                changed = true;
            }
        }
        if (be.burnTime > 0 && be.canSmelt(server)) {
            if (++be.cookTime >= COOK_TIME) {
                be.cookTime = 0;
                be.smelt(server);
                changed = true;
            }
        } else {
            be.cookTime = 0;
        }
        boolean lit = be.burnTime > 0;
        if (state.getValue(EnderFurnaceBlock.LIT) != lit) {
            level.setBlock(pos, state.setValue(EnderFurnaceBlock.LIT, lit), Block.UPDATE_ALL);
            changed = true;
        }
        if (changed) be.setChanged();
    }

    public static Optional<RecipeHolder<EnderFurnaceRecipe>> recipeFor(ServerLevel level, List<ItemStack> inputs) {
        EnderFurnaceRecipe.Input input = new EnderFurnaceRecipe.Input(inputs);
        if (input.isEmpty()) return Optional.empty();
        return level.getServer().getRecipeManager().getRecipeFor(GanysWorks.ENDER_FURNACE_RECIPE.get(), input, level);
    }

    private List<ItemStack> inputs() {
        return items.subList(FIRST_INPUT, FIRST_INPUT + INPUTS);
    }

    private boolean canSmelt(ServerLevel level) {
        if (dirty) {
            dirty = false;
            cached = recipeFor(level, inputs()).orElse(null);
            if (cached == null) {
                canSmelt = false;
            } else {
                ItemStack result = cached.value().assemble(new EnderFurnaceRecipe.Input(inputs()), level.registryAccess());
                ItemStack out = items.get(OUTPUT);
                canSmelt = !result.isEmpty() && (out.isEmpty() || ItemStack.isSameItemSameComponents(out, result)
                        && out.getCount() + result.getCount() <= Math.min(getMaxStackSize(), out.getMaxStackSize()));
            }
        }
        return canSmelt;
    }

    private void smelt(ServerLevel level) {
        if (cached == null) return;
        ItemStack result = cached.value().assemble(new EnderFurnaceRecipe.Input(inputs()), level.registryAccess());
        ItemStack out = items.get(OUTPUT);
        if (out.isEmpty()) items.set(OUTPUT, result);
        else out.grow(result.getCount());
        for (int i = FIRST_INPUT; i < FIRST_INPUT + INPUTS; i++) {
            ItemStack in = items.get(i);
            if (in.isEmpty()) continue;
            ItemStack remainder = remainderOf(in);
            in.shrink(1);
            if (in.isEmpty() && !remainder.isEmpty()) items.set(i, remainder);
        }
        dirty = true;
    }

    @Override
    public void setChanged() {
        dirty = true;
        super.setChanged();
    }

    public ContainerData data() {
        return data;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.ganyscollection.ender_furnace");
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
        dirty = true;
    }

    @Override
    public int getContainerSize() {
        return SIZE;
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return new EnderFurnaceMenu(id, inventory, this, data);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot == OUTPUT) return false;
        if (slot == FUEL) return EnderFurnaceFuel.burnTime(stack) > 0;
        return true;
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
        return true;
    }

    @Override
    protected void loadAdditional(CompoundTag nbtTag, HolderLookup.Provider nbtRegistries) {
        super.loadAdditional(nbtTag, nbtRegistries);
        ValueInput input = new ValueInput(nbtTag, nbtRegistries);
        items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        input.loadAll(items);
        burnTime = input.getIntOr("burn_time", 0);
        currentBurnTime = input.getIntOr("current_burn_time", 0);
        cookTime = input.getIntOr("cook_time", 0);
        dirty = true;
    }

    @Override
    protected void saveAdditional(CompoundTag nbtTag, HolderLookup.Provider nbtRegistries) {
        super.saveAdditional(nbtTag, nbtRegistries);
        ValueOutput output = new ValueOutput(nbtTag, nbtRegistries);
        output.saveAll(items);
        output.putInt("burn_time", burnTime);
        output.putInt("current_burn_time", currentBurnTime);
        output.putInt("cook_time", cookTime);
    }
}
