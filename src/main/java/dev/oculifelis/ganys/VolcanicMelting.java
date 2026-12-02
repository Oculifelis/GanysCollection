package dev.oculifelis.ganys;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

/**
 * How much lava (mB) the volcanic furnace melts an item into, item data map {@code ganyscollection:volcanic_melting}.
 * An entry of 0 means the item never melts. Items with no entry melt into 16 mB, the original's default.
 */
public record VolcanicMelting(int amount) {
    public static final int DEFAULT = 16;
    public static final Codec<VolcanicMelting> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.intRange(0, Integer.MAX_VALUE).fieldOf("amount").forGetter(VolcanicMelting::amount)).apply(i, VolcanicMelting::new));
    public static final DataMapType<Item, VolcanicMelting> DATA_MAP = DataMapType.builder(
            GanysCollection.id("volcanic_melting"), Registries.ITEM, CODEC).synced(CODEC, true).build();

    public static int amount(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        VolcanicMelting m = stack.getItemHolder().getData(DATA_MAP);
        return m != null ? m.amount : DEFAULT;
    }
}
