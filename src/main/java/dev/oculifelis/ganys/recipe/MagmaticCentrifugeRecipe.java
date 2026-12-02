package dev.oculifelis.ganys.recipe;

import com.google.gson.JsonParseException;
import dev.oculifelis.ganys.GanysWorks;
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
 * A magmatic centrifuge recipe: two materials, matched in either order with their counts, spun with some lava into one to
 * four results.
 */
public record MagmaticCentrifugeRecipe(ResourceLocation id, Ingredient first, int firstCount, Ingredient second, int secondCount,
        List<ItemStack> results, int lava) implements Recipe<MagmaticCentrifugeRecipe.Input> {
    public static final int DEFAULT_LAVA = 100;
    public static final RecipeSerializer<MagmaticCentrifugeRecipe> SERIALIZER = RecipeJson.serializer((id, json) -> {
        Ingredient first = Ingredient.fromJson(GsonHelper.getNonNull(json, "first"), false);
        Ingredient second = Ingredient.fromJson(GsonHelper.getNonNull(json, "second"), false);
        if (first.isEmpty() || second.isEmpty()) throw new JsonParseException("Empty ingredient");
        return new MagmaticCentrifugeRecipe(id, first, RecipeJson.intRange(json, "first_count", 1, 1, 64), second,
                RecipeJson.intRange(json, "second_count", 1, 1, 64), RecipeJson.stacks(json, "results", 1, 4),
                RecipeJson.intRange(json, "lava", DEFAULT_LAVA, 0, 16000));
    }, (id, buf) -> new MagmaticCentrifugeRecipe(id, Ingredient.fromNetwork(buf), buf.readVarInt(), Ingredient.fromNetwork(buf),
            buf.readVarInt(), List.copyOf(buf.readList(b -> b.readItem())), buf.readVarInt()), (buf, r) -> {
        r.first().toNetwork(buf);
        buf.writeVarInt(r.firstCount());
        r.second().toNetwork(buf);
        buf.writeVarInt(r.secondCount());
        buf.writeCollection(r.results(), (b, s) -> b.writeItem(s));
        buf.writeVarInt(r.lava());
    });

    /** The two material slots of the centrifuge. */
    public record Input(ItemStack a, ItemStack b) implements RecipeInput {
        @Override
        public ItemStack getItem(int index) {
            return index == 0 ? a : b;
        }

        @Override
        public int size() {
            return 2;
        }
    }

    private static boolean has(Ingredient ingredient, int count, ItemStack stack) {
        return !stack.isEmpty() && ingredient.test(stack) && stack.getCount() >= count;
    }

    /** True when the first material is in slot a and the second in slot b; false when they sit the other way round. */
    public boolean straight(Input input) {
        return has(first, firstCount, input.a()) && has(second, secondCount, input.b());
    }

    @Override
    public boolean matches(Input input, Level level) {
        return straight(input) || has(first, firstCount, input.b()) && has(second, secondCount, input.a());
    }

    @Override
    public ItemStack assemble(Input input, RegistryAccess registries) {
        return results.get(0).copy();
    }

    public List<ItemStack> createResults() {
        return results.stream().map(ItemStack::copy).toList();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registries) {
        return results.get(0).copy();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, first, second);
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
        return GanysWorks.MAGMATIC_CENTRIFUGE_RECIPE.get();
    }
}
