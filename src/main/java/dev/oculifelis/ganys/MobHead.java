package dev.oculifelis.ganys;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import org.jetbrains.annotations.Nullable;

/**
 * The head an entity type drops, entity type data map {@code ganyscollection:mob_heads}. {@code random} false keeps a
 * head out of the rare random drop (the wither skeleton skull in the original); a charged ender scythe still takes it.
 */
public record MobHead(Item item, boolean random, int baseRoll, int lootingReduction, int minimumRoll) {
    public MobHead(Item item, boolean random) {
        this(item, random, 200, 50, 50);
    }

    public int rollBound(int looting) {
        return (int) Math.max(minimumRoll, (long) baseRoll - (long) lootingReduction * Math.max(0, looting));
    }

    public static final Codec<MobHead> CODEC = RecordCodecBuilder.create(i -> i.group(
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(MobHead::item),
            Codec.BOOL.optionalFieldOf("random", true).forGetter(MobHead::random),
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("base_roll", 200).forGetter(MobHead::baseRoll),
            Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("looting_reduction", 50).forGetter(MobHead::lootingReduction),
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("minimum_roll", 50).forGetter(MobHead::minimumRoll))
            .apply(i, MobHead::new));
    public static final DataMapType<EntityType<?>, MobHead> DATA_MAP = DataMapType.builder(
            GanysCollection.id("mob_heads"), Registries.ENTITY_TYPE, CODEC).synced(CODEC, true).build();

    public static @Nullable MobHead of(EntityType<?> type) {
        return type.builtInRegistryHolder().getData(DATA_MAP);
    }
}
