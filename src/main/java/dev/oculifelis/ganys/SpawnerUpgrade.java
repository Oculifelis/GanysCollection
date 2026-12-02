package dev.oculifelis.ganys;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import org.jetbrains.annotations.Nullable;

/** What an item does to an extended spawner, item data map {@code ganyscollection:spawner_upgrade}. */
public record SpawnerUpgrade(Kind upgrade) {
    public static final Codec<SpawnerUpgrade> CODEC = RecordCodecBuilder.create(i -> i.group(
            Kind.CODEC.fieldOf("upgrade").forGetter(SpawnerUpgrade::upgrade)).apply(i, SpawnerUpgrade::new));
    public static final DataMapType<Item, SpawnerUpgrade> DATA_MAP = DataMapType.builder(
            GanysCollection.id("spawner_upgrade"), Registries.ITEM, CODEC).synced(CODEC, true).build();

    public static @Nullable Kind of(ItemStack stack) {
        if (stack.isEmpty()) return null;
        SpawnerUpgrade u = stack.getItemHolder().getData(DATA_MAP);
        return u == null ? null : u.upgrade;
    }

    public enum Kind implements StringRepresentable {
        TIER_0("coal", 0), TIER_1("iron", 1), TIER_2("lapis", 2), TIER_3("gold", 3), TIER_4("diamond", 4),
        TIER_5("emerald", 5), TIER_6("nether_star", 6), TIER_7("dragon_egg", 7),
        REDSTONE("redstone", -1), NO_PLAYER("no_player", -1), IGNORE_CONDITIONS("ignore_conditions", -1),
        SILKY("silky", -1), QUANTITY("quantity", -1), RANGE("range", -1);

        public static final Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);
        private final String name;
        public final int tier;

        Kind(String name, int tier) {
            this.name = name;
            this.tier = tier;
        }

        public boolean isTier() {
            return tier >= 0;
        }

        /** Quantity and range can be applied more than once; every other option only once. */
        public boolean stacks() {
            return this == QUANTITY || this == RANGE;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
