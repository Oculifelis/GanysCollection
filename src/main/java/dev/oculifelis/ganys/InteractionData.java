package dev.oculifelis.ganys;

import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

public final class InteractionData {
    public static final DataMapType<Block, Item> CROP_SEEDS = DataMapType.builder(
            GanysCollection.id("crop_seeds"), Registries.BLOCK, BuiltInRegistries.ITEM.byNameCodec())
            .synced(BuiltInRegistries.ITEM.byNameCodec(), true).build();
    public static final DataMapType<Fluid, Block> FREEZING = DataMapType.builder(
            GanysCollection.id("icy_pickaxe_results"), Registries.FLUID, BuiltInRegistries.BLOCK.byNameCodec()).build();
    public static final DataMapType<Item, HolderSet<Fluid>> DETECTOR_FLUIDS = DataMapType.builder(
            GanysCollection.id("detector_fluids"), Registries.ITEM, RegistryCodecs.holderSet(Registries.FLUID)).build();

    private InteractionData() {}
}
