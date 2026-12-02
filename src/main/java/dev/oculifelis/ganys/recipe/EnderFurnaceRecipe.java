package dev.oculifelis.ganys.recipe;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import dev.oculifelis.ganys.GanysWorks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * An ender furnace recipe: one to four ingredients, matched in any slot order, each taking exactly one of the filled input
 * slots. Empty slots are ignored and every filled slot must be used, as in the original.
 */
public record EnderFurnaceRecipe(ResourceLocation id, List<Ingredient> ingredients, ItemStack result) implements Recipe<EnderFurnaceRecipe.Input> {
    public static final RecipeSerializer<EnderFurnaceRecipe> SERIALIZER = RecipeJson.serializer((id, json) -> {
        List<Ingredient> list = new ArrayList<>();
        for (JsonElement e : GsonHelper.getAsJsonArray(json, "ingredients")) {
            Ingredient ing = Ingredient.fromJson(e, false);
            if (ing.isEmpty()) throw new JsonParseException("Empty ingredient");
            list.add(ing);
        }
        if (list.isEmpty() || list.size() > 4) throw new JsonParseException("ingredients needs 1 to 4 entries, got " + list.size());
        return new EnderFurnaceRecipe(id, List.copyOf(list), RecipeJson.stack(json.get("result")));
    }, (id, buf) -> {
        List<Ingredient> list = buf.readList(Ingredient::fromNetwork);
        return new EnderFurnaceRecipe(id, List.copyOf(list), buf.readItem());
    }, (buf, r) -> {
        buf.writeCollection(r.ingredients(), (b, i) -> i.toNetwork(b));
        buf.writeItem(r.result());
    });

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
    public ItemStack assemble(Input input, RegistryAccess registries) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registries) {
        return result.copy();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        list.addAll(ingredients);
        return list;
    }

    @Override
    public ResourceLocation getId() {
        return id;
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
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public RecipeType<?> getType() {
        return GanysWorks.ENDER_FURNACE_RECIPE.get();
    }
}
