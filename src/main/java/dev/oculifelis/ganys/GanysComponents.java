package dev.oculifelis.ganys;

import com.mojang.serialization.Codec;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class GanysComponents {
    public static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, GanysCollection.MOD_ID);

    /** The inventory an endium tool sends its drops to (and an endium bow takes arrows from). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GlobalPos>> TAGGED_INVENTORY = COMPONENTS.registerComponentType(
            "tagged_inventory", b -> b.persistent(GlobalPos.CODEC).networkSynchronized(GlobalPos.STREAM_CODEC));
    /** Head drops an ender scythe has left, charged by lightning. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> SCYTHE_CHARGES = COMPONENTS.registerComponentType(
            "scythe_charges", b -> b.persistent(Codec.intRange(0, Integer.MAX_VALUE)).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** The item a storage case holds; the case stands for eight of it. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<net.minecraft.world.item.component.ItemContainerContents>> STORED_ITEM =
            COMPONENTS.registerComponentType("stored_item", b -> b.persistent(net.minecraft.world.item.component.ItemContainerContents.CODEC)
                    .networkSynchronized(net.minecraft.world.item.component.ItemContainerContents.STREAM_CODEC));

    /** The mob an extended spawner item places, kept when a silky spawner is broken. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<net.minecraft.resources.ResourceLocation>> SPAWNER_MOB =
            COMPONENTS.registerComponentType("spawner_mob", b -> b.persistent(net.minecraft.resources.ResourceLocation.CODEC)
                    .networkSynchronized(net.minecraft.resources.ResourceLocation.STREAM_CODEC));

    private GanysComponents() {
    }
}
