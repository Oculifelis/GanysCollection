package dev.oculifelis.ganys.block;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import dev.oculifelis.ganys.GanysMachines;
import dev.oculifelis.ganys.menu.ThermalSmelterMenu;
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
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import dev.oculifelis.ganys.util.ValueInput;
import dev.oculifelis.ganys.util.ValueOutput;
import org.jetbrains.annotations.Nullable;

/**
 * The thermal smelter runs furnace recipes with no fuel. Lava source blocks touching any of its six sides heat it, and
 * each lava side cuts the smelting time by 100 ticks from 1300. It checks one side a tick, as the original did.
 */
public class ThermalSmelterBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {
    public static final int INPUT = 0;
    public static final int OUTPUT = 1;
    public static final int SIZE = 2;
    public static final int BASE_TIME = 1300;
    public static final int TIME_PER_SIDE = 100;
    private static final int[] ALL = {INPUT, OUTPUT};
    private static final Direction[] DIRECTIONS = Direction.values();

    private NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private final RecipeManager.CachedCheck<SingleRecipeInput, SmeltingRecipe> check = RecipeManager.createCheck(RecipeType.SMELTING);
    private int cookTime;
    private int lavaSides;
    private int nextSide;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int id) {
            return id == 0 ? cookTime : speed();
        }

        @Override
        public void set(int id, int value) {
            if (id == 0) cookTime = value;
            else lavaSides = (1 << Math.max(0, Math.min(6, value))) - 1;
        }

        @Override
        public int getCount() {
            return 2;
        }
    };

    public ThermalSmelterBlockEntity(BlockPos pos, BlockState state) {
        super(GanysMachines.THERMAL_SMELTER_ENTITY.get(), pos, state);
    }

    public static int smeltTime(int speed) {
        return BASE_TIME - TIME_PER_SIDE * speed;
    }

    public int speed() {
        return Integer.bitCount(lavaSides);
    }

    public int cookTime() {
        return cookTime;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ThermalSmelterBlockEntity be) {
        if (!(level instanceof ServerLevel server)) return;
        Direction side = DIRECTIONS[be.nextSide];
        be.nextSide = (be.nextSide + 1) % DIRECTIONS.length;
        int bit = 1 << side.ordinal();
        if (level.getFluidState(pos.relative(side)).isSourceOfType(Fluids.LAVA)) be.lavaSides |= bit;
        else be.lavaSides &= ~bit;

        int speed = be.speed();
        int before = be.cookTime;
        if (be.items.get(INPUT).isEmpty() || speed == 0) {
            be.cookTime = 0;
        } else {
            int max = smeltTime(speed);
            if (++be.cookTime >= max) {
                ItemStack result = be.result(server);
                if (result.isEmpty()) be.cookTime = 0;
                else if (be.fits(result)) {
                    be.smelt(result);
                    be.cookTime = 0;
                } else be.cookTime = max;
            }
        }
        boolean lit = speed > 0;
        if (state.getValue(NetherMachineBlock.LIT) != lit) level.setBlock(pos, state.setValue(NetherMachineBlock.LIT, lit), Block.UPDATE_ALL);
        if (before != be.cookTime) be.setChanged();
    }

    private ItemStack result(ServerLevel level) {
        SingleRecipeInput input = new SingleRecipeInput(items.get(INPUT));
        Optional<RecipeHolder<SmeltingRecipe>> recipe = check.getRecipeFor(input, level);
        return recipe.map(r -> r.value().assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    private boolean fits(ItemStack result) {
        ItemStack out = items.get(OUTPUT);
        return out.isEmpty() || ItemStack.isSameItemSameComponents(out, result)
                && out.getCount() + result.getCount() <= Math.min(getMaxStackSize(), out.getMaxStackSize());
    }

    private void smelt(ItemStack result) {
        ItemStack out = items.get(OUTPUT);
        if (out.isEmpty()) items.set(OUTPUT, result.copy());
        else out.grow(result.getCount());
        items.get(INPUT).shrink(1);
    }

    public static boolean smeltable(Level level, ItemStack stack) {
        return level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(stack.copyWithCount(1)), level).isPresent();
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.ganyscollection.thermal_smelter");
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
        return new ThermalSmelterMenu(id, inventory, this, data);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == INPUT && (level == null || smeltable(level, stack));
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return ALL;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot == OUTPUT;
    }

    @Override
    protected void loadAdditional(CompoundTag nbtTag, HolderLookup.Provider nbtRegistries) {
        super.loadAdditional(nbtTag, nbtRegistries);
        ValueInput input = new ValueInput(nbtTag, nbtRegistries);
        items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        input.loadAll(items);
        cookTime = input.getIntOr("cook_time", 0);
        lavaSides = input.getIntOr("lava_sides", 0);
    }

    @Override
    protected void saveAdditional(CompoundTag nbtTag, HolderLookup.Provider nbtRegistries) {
        super.saveAdditional(nbtTag, nbtRegistries);
        ValueOutput output = new ValueOutput(nbtTag, nbtRegistries);
        output.saveAll(items);
        output.putInt("cook_time", cookTime);
        output.putInt("lava_sides", lavaSides);
    }
}
