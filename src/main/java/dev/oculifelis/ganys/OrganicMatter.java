package dev.oculifelis.ganys;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import dev.oculifelis.ganys.data.DataMapType;

/**
 * How much organic matter an item gives the organic matter compressor, item data map {@code ganyscollection:organic_matter}.
 * Food with no entry gives ten times its saturation modifier, as in the original.
 */
public record OrganicMatter(int yield) {
    public static final Codec<OrganicMatter> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.intRange(0, Integer.MAX_VALUE).fieldOf("yield").forGetter(OrganicMatter::yield)).apply(i, OrganicMatter::new));
    public static final DataMapType<Item, OrganicMatter> DATA_MAP = DataMapType.builder(
            GanysCollection.id("organic_matter"), Registries.ITEM, CODEC).synced(CODEC, true).build();

    public static int yield(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        OrganicMatter m = DATA_MAP.get(stack.getItem());
        if (m != null) return m.yield;
        FoodProperties food = stack.getFoodProperties(null);
        if (food == null || food.getNutrition() <= 0) return 0;
        float modifier = food.getSaturationModifier();
        return (int) (10.0F * modifier);
    }
}
