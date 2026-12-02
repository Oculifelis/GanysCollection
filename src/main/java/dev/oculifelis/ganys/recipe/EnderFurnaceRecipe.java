package dev.oculifelis.ganys.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.oculifelis.ganys.GanysWorks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * An ender furnace recipe: one to four ingredients, matched in any slot order, each taking exactly one of the filled input
 * slots. Empty slots are ignored and every filled slot must be used, as in the original.
 */
public record EnderFurnaceRecipe(List<Ingredient> ingredients, ItemStackTemplate result) implements Recipe<EnderFurnaceRecipe.Input> {
    public static final MapCodec<EnderFurnaceRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.lazyInitialized(() -> Ingredient.CODEC.listOf(1, 4)).fieldOf("ingredients").forGetter(EnderFurnaceRecipe::ingredients),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(EnderFurnaceRecipe::result))
            .apply(i, EnderFurnaceRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, EnderFurnaceRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), EnderFurnaceRecipe::ingredients,
            ItemStackTemplate.STREAM_CODEC, EnderFurnaceRecipe::result,
            EnderFurnaceRecipe::new);
    public static final RecipeSerializer<EnderFurnaceRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    /** The four input slots of the furnace. */
    public record Input(List<ItemStack> stacks) implements RecipeInput {
        @Override
        public ItemStack getItem(int index) {
            return stacks.get(index);
        }

        @Override
        public int size() {
            return stacks.size();
        }
    }

    @Override
    public boolean matches(Input input, Level level) {
        List<ItemStack> filled = new ArrayList<>();
        for (ItemStack s : input.stacks()) if (!s.isEmpty()) filled.add(s);
        if (filled.size() != ingredients.size()) return false;
        return assign(filled, 0, new boolean[filled.size()]);
    }

    private boolean assign(List<ItemStack> filled, int ingredient, boolean[] used) {
        if (ingredient == ingredients.size()) return true;
        Ingredient want = ingredients.get(ingredient);
        for (int i = 0; i < filled.size(); i++) {
            if (used[i] || !want.test(filled.get(i))) continue;
            used[i] = true;
            if (assign(filled, ingredient + 1, used)) return true;
            used[i] = false;
        }
        return false;
    }

    @Override
    public ItemStack assemble(Input input) {
        return result.create();
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public RecipeSerializer<? extends Recipe<Input>> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public RecipeType<? extends Recipe<Input>> getType() {
        return GanysWorks.ENDER_FURNACE_RECIPE.get();
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.FURNACE_MISC;
    }
}
