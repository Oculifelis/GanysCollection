package dev.oculifelis.ganys.recipe;

import com.mojang.serialization.MapCodec;
import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.item.StorageCaseItem;
import java.util.function.Supplier;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Storage cases. Packing: eight of one item (same components, stacking to at least eight) around any plank makes a case of
 * that item. Unpacking: a case alone in the grid gives the eight items back.
 */
public final class StorageCaseRecipe {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, GanysCollection.MOD_ID);

    public static final class Pack extends CustomRecipe {
        public static final Pack INSTANCE = new Pack();
        public static final RecipeSerializer<Pack> SERIALIZER = new Serializer<>(MapCodec.unit(INSTANCE),
                StreamCodec.<RegistryFriendlyByteBuf, Pack>unit(INSTANCE));

        private Pack() {
            super(CraftingBookCategory.MISC);
        }

        static ItemStack contents(CraftingInput input) {
            if (input.width() != 3 || input.height() != 3 || input.ingredientCount() != 9) return ItemStack.EMPTY;
            if (!input.getItem(1, 1).is(ItemTags.PLANKS)) return ItemStack.EMPTY;
            ItemStack first = input.getItem(0, 0);
            if (first.getMaxStackSize() < StorageCaseItem.PER_CASE) return ItemStack.EMPTY;
            for (int i = 0; i < 9; i++)
                if (i != 4 && !ItemStack.isSameItemSameComponents(first, input.getItem(i))) return ItemStack.EMPTY;
            return first;
        }

        @Override
        public boolean matches(CraftingInput input, Level level) {
            return !contents(input).isEmpty();
        }

        @Override
        public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
            ItemStack contents = contents(input);
            return contents.isEmpty() ? ItemStack.EMPTY : StorageCaseItem.of(contents);
        }

        @Override
        public boolean canCraftInDimensions(int width, int height) {
            return width >= 3 && height >= 3;
        }

        @Override
        public RecipeSerializer<Pack> getSerializer() {
            return SERIALIZER;
        }
    }

    public static final class Unpack extends CustomRecipe {
        public static final Unpack INSTANCE = new Unpack();
        public static final RecipeSerializer<Unpack> SERIALIZER = new Serializer<>(MapCodec.unit(INSTANCE),
                StreamCodec.<RegistryFriendlyByteBuf, Unpack>unit(INSTANCE));

        private Unpack() {
            super(CraftingBookCategory.MISC);
        }

        static ItemStack contents(CraftingInput input) {
            if (input.ingredientCount() != 1) return ItemStack.EMPTY;
            for (ItemStack s : input.items()) {
                if (s.isEmpty()) continue;
                if (!(s.getItem() instanceof StorageCaseItem)) return ItemStack.EMPTY;
                ItemStack inner = StorageCaseItem.stored(s);
                return inner == null ? ItemStack.EMPTY : inner;
            }
            return ItemStack.EMPTY;
        }

        @Override
        public boolean matches(CraftingInput input, Level level) {
            return !contents(input).isEmpty();
        }

        @Override
        public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
            ItemStack inner = contents(input);
            return inner.isEmpty() ? ItemStack.EMPTY : inner.copyWithCount(StorageCaseItem.PER_CASE);
        }

        @Override
        public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
            return NonNullList.withSize(input.size(), ItemStack.EMPTY);
        }

        @Override
        public boolean canCraftInDimensions(int width, int height) {
            return width * height >= 1;
        }

        @Override
        public RecipeSerializer<Unpack> getSerializer() {
            return SERIALIZER;
        }
    }

    public static final Supplier<RecipeSerializer<Pack>> PACK = SERIALIZERS.register("storage_case", () -> Pack.SERIALIZER);
    public static final Supplier<RecipeSerializer<Unpack>> UNPACK = SERIALIZERS.register("storage_case_unpack", () -> Unpack.SERIALIZER);

    private StorageCaseRecipe() {
    }
}
