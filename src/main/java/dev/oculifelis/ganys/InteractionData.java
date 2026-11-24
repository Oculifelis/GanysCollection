package dev.oculifelis.ganys;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

public final class InteractionData {
    public static final DataMapType<Block, Item> CROP_SEEDS = DataMapType.builder(
            GanysCollection.id("crop_seeds"), Registries.BLOCK, BuiltInRegistries.ITEM.byNameCodec())
            .synced(BuiltInRegistries.ITEM.byNameCodec(), true).build();

    private InteractionData() {}
}
