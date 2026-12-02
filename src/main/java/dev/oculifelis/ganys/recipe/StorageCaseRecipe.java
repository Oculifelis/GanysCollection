package dev.oculifelis.ganys.recipe;

import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.item.StorageCaseItem;
import dev.oculifelis.ganys.reg.DeferredRegister;
import java.util.function.Supplier;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * Storage cases. Packing: eight of one item (same tags, stacking to at least eight) around any plank makes a case of that
 * item. Unpacking: a case alone in the grid gives the eight items back.
 */
public final class StorageCaseRecipe {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, GanysCollection.MOD_ID);

    private static int filled(CraftingContainer input) {
        int n = 0;
        for (int i = 0; i < input.getContainerSize(); i++) if (!input.getItem(i).isEmpty()) n++;
        return n;
    }

    public static final class Pack extends CustomRecipe {
        public Pack(ResourceLocation id, CraftingBookCategory category) {
            super(id, category);
        }

        static ItemStack contents(CraftingContainer input) {
            if (input.getWidth() != 3 || input.getHeight() != 3 || filled(input) != 9) return ItemStack.EMPTY;
            if (!input.getItem(4).is(ItemTags.PLANKS)) return ItemStack.EMPTY;
            ItemStack first = input.getItem(0);
            if (first.getMaxStackSize() < StorageCaseItem.PER_CASE) return ItemStack.EMPTY;
            for (int i = 0; i < 9; i++)
                if (i != 4 && !ItemStack.isSameItemSameTags(first, input.getItem(i))) return ItemStack.EMPTY;
            return first;
        }

        @Override
        public boolean matches(CraftingContainer input, Level level) {
            return !contents(input).isEmpty();
        }

        @Override
        public ItemStack assemble(CraftingContainer input, RegistryAccess registries) {
            ItemStack contents = contents(input);
            return contents.isEmpty() ? ItemStack.EMPTY : StorageCaseItem.of(contents);
        }

        @Override
        public boolean canCraftInDimensions(int width, int height) {
            return width >= 3 && height >= 3;
        }

        @Override
        public RecipeSerializer<?> getSerializer() {
            return PACK.get();
        }
    }

    public static final class Unpack extends CustomRecipe {
        public Unpack(ResourceLocation id, CraftingBookCategory category) {
            super(id, category);
        }

        static ItemStack contents(CraftingContainer input) {
            if (filled(input) != 1) return ItemStack.EMPTY;
            for (int i = 0; i < input.getContainerSize(); i++) {
                ItemStack s = input.getItem(i);
                if (s.isEmpty()) continue;
                if (!(s.getItem() instanceof StorageCaseItem)) return ItemStack.EMPTY;
                ItemStack inner = StorageCaseItem.stored(s);
                return inner == null ? ItemStack.EMPTY : inner;
            }
            return ItemStack.EMPTY;
        }

        @Override
        public boolean matches(CraftingContainer input, Level level) {
            return !contents(input).isEmpty();
        }

        @Override
        public ItemStack assemble(CraftingContainer input, RegistryAccess registries) {
            ItemStack inner = contents(input);
            return inner.isEmpty() ? ItemStack.EMPTY : inner.copyWithCount(StorageCaseItem.PER_CASE);
        }

        @Override
        public NonNullList<ItemStack> getRemainingItems(CraftingContainer input) {
            return NonNullList.withSize(input.getContainerSize(), ItemStack.EMPTY);
        }

        @Override
        public boolean canCraftInDimensions(int width, int height) {
            return width * height >= 1;
        }

        @Override
        public RecipeSerializer<?> getSerializer() {
            return UNPACK.get();
        }
    }

    public static final Supplier<RecipeSerializer<Pack>> PACK = SERIALIZERS.register("storage_case",
            () -> new SimpleCraftingRecipeSerializer<>(Pack::new));
    public static final Supplier<RecipeSerializer<Unpack>> UNPACK = SERIALIZERS.register("storage_case_unpack",
            () -> new SimpleCraftingRecipeSerializer<>(Unpack::new));

    private StorageCaseRecipe() {
    }
}
