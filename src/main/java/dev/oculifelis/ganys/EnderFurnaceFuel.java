package dev.oculifelis.ganys;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

/** What the ender furnace burns, item data map {@code ganyscollection:ender_furnace_fuel}: burn time in ticks. */
public record EnderFurnaceFuel(int burnTime) {
    public static final Codec<EnderFurnaceFuel> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.intRange(1, Integer.MAX_VALUE).fieldOf("burn_time").forGetter(EnderFurnaceFuel::burnTime))
            .apply(i, EnderFurnaceFuel::new));
    public static final DataMapType<Item, EnderFurnaceFuel> DATA_MAP = DataMapType.builder(
            GanysCollection.id("ender_furnace_fuel"), Registries.ITEM, CODEC).synced(CODEC, true).build();

    public static int burnTime(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        EnderFurnaceFuel f = stack.getItemHolder().getData(DATA_MAP);
        return f == null ? 0 : f.burnTime;
    }
}
