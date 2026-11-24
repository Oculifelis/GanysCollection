package dev.oculifelis.ganys;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

/**
 * Sceptre numbers, item data map {@code ganyscollection:sceptre}. {@code ammo} is an item tag a use takes one of: with
 * {@code ammo_saves_durability} the sceptre spends ammo instead of durability when it has some, without it the ammo is
 * needed on top of the durability. {@code speed} is the fireball or skull acceleration, or the lightning ball's launch speed.
 * {@code explosion_power} sizes the fireball. {@code cooldown} is in ticks after each use.
 */
public record SceptreStats(Optional<TagKey<Item>> ammo, boolean ammoSavesDurability, float speed, int explosionPower, int cooldown) {
    public static final SceptreStats DEFAULT = new SceptreStats(Optional.empty(), false, 0.1F, 1, 0);
    public static final Codec<SceptreStats> CODEC = RecordCodecBuilder.create(i -> i.group(
            TagKey.codec(Registries.ITEM).optionalFieldOf("ammo").forGetter(SceptreStats::ammo),
            Codec.BOOL.optionalFieldOf("ammo_saves_durability", false).forGetter(SceptreStats::ammoSavesDurability),
            Codec.FLOAT.optionalFieldOf("speed", 0.1F).forGetter(SceptreStats::speed),
            Codec.INT.optionalFieldOf("explosion_power", 1).forGetter(SceptreStats::explosionPower),
            Codec.INT.optionalFieldOf("cooldown", 0).forGetter(SceptreStats::cooldown))
            .apply(i, SceptreStats::new));
    public static final DataMapType<Item, SceptreStats> DATA_MAP = DataMapType.builder(
            GanysCollection.id("sceptre"), Registries.ITEM, CODEC).synced(CODEC, true).build();

    @SuppressWarnings("deprecation")
    public static SceptreStats of(Item item) {
        SceptreStats s = item.builtInRegistryHolder().getData(DATA_MAP);
        return s == null ? DEFAULT : s;
    }
}
