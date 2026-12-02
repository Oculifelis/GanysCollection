package dev.oculifelis.ganys.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.oculifelis.ganys.GanysWorks;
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
 * A magmatic centrifuge recipe: two materials, matched in either order with their counts, spun with some lava into one to
 * four results.
 */
public record MagmaticCentrifugeRecipe(Ingredient first, int firstCount, Ingredient second, int secondCount,
        List<ItemStackTemplate> results, int lava) implements Recipe<MagmaticCentrifugeRecipe.Input> {
    public static final int DEFAULT_LAVA = 100;
    public static final MapCodec<MagmaticCentrifugeRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Ingredient.CODEC.fieldOf("first").forGetter(MagmaticCentrifugeRecipe::first),
            Codec.intRange(1, 64).optionalFieldOf("first_count", 1).forGetter(MagmaticCentrifugeRecipe::firstCount),
            Ingredient.CODEC.fieldOf("second").forGetter(MagmaticCentrifugeRecipe::second),
            Codec.intRange(1, 64).optionalFieldOf("second_count", 1).forGetter(MagmaticCentrifugeRecipe::secondCount),
            Codec.lazyInitialized(() -> ItemStackTemplate.CODEC.listOf(1, 4)).fieldOf("results").forGetter(MagmaticCentrifugeRecipe::results),
            Codec.intRange(0, 16000).optionalFieldOf("lava", DEFAULT_LAVA).forGetter(MagmaticCentrifugeRecipe::lava))
            .apply(i, MagmaticCentrifugeRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, MagmaticCentrifugeRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, MagmaticCentrifugeRecipe::first,
            ByteBufCodecs.VAR_INT, MagmaticCentrifugeRecipe::firstCount,
            Ingredient.CONTENTS_STREAM_CODEC, MagmaticCentrifugeRecipe::second,
            ByteBufCodecs.VAR_INT, MagmaticCentrifugeRecipe::secondCount,
            ItemStackTemplate.STREAM_CODEC.apply(ByteBufCodecs.list()), MagmaticCentrifugeRecipe::results,
            ByteBufCodecs.VAR_INT, MagmaticCentrifugeRecipe::lava,
            MagmaticCentrifugeRecipe::new);
    public static final RecipeSerializer<MagmaticCentrifugeRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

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
    public ItemStack assemble(Input input) {
        return results.getFirst().create();
    }

    public List<ItemStack> createResults() {
        return results.stream().map(ItemStackTemplate::create).toList();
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
        return GanysWorks.MAGMATIC_CENTRIFUGE_RECIPE.get();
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
