package dev.oculifelis.ganys;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class GanysTags {
    public static final TagKey<Block> TILLABLE_NETHERRACK = block("tillable_netherrack");
    public static final TagKey<Block> NETHER_CROP_SOIL = block("nether_crop_soil");
    public static final TagKey<Block> WITHER_SHRUB_HARVEST = block("wither_shrub_harvest");
    public static final TagKey<Block> NETHER_CROPS = block("nether_crops");
    public static final TagKey<Block> GLOWING_REED_SOIL = block("glowing_reed_soil");
    public static final TagKey<Block> ENDER_FLOWER_SOIL = block("ender_flower_soil");
    public static final TagKey<Block> BLAZING_CACTOID_SOIL = block("blazing_cactoid_soil");
    public static final TagKey<Block> WEEPING_POD_SUPPORTS = block("weeping_pod_supports");
    public static final TagKey<Block> SHIFTER_BLACKLIST = block("shifter_blacklist");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> SHIFTER_ENTITY_BLACKLIST = TagKey.create(Registries.ENTITY_TYPE, GanysCollection.id("shifter_entity_blacklist"));
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> NETHER_ONLY_SPAWNER_MOBS = TagKey.create(Registries.ENTITY_TYPE, GanysCollection.id("nether_only_spawner_mobs"));
    public static final TagKey<Item> FIREPROOF_CHEST_ARMOR = TagKey.create(Registries.ITEM, GanysCollection.id("fireproof_chest_armor"));
    public static final TagKey<Item> POD_FERTILIZERS = TagKey.create(Registries.ITEM, GanysCollection.id("pod_fertilizers"));
    /** Heads that wake a blaze golem when set on two blaze blocks. */
    public static final TagKey<Block> BLAZE_GOLEM_HEADS = block("blaze_golem_heads");
    /** Items that plant a weeping pod on the side of a supporting block. */
    public static final TagKey<Item> PLANTS_WEEPING_POD = TagKey.create(Registries.ITEM, GanysCollection.id("plants_weeping_pod"));
    /** Endium tools and bows that can be tagged to an inventory. */
    public static final TagKey<Item> INVENTORY_TAGGERS = TagKey.create(Registries.ITEM, GanysCollection.id("inventory_taggers"));

    /** Mobs the sceptre of concealment cannot turn into spawn eggs. */
    public static final TagKey<EntityType<?>> CANNOT_BE_CONCEALED = TagKey.create(Registries.ENTITY_TYPE, GanysCollection.id("cannot_be_concealed"));

    private static TagKey<Block> block(String name) {
        return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(GanysCollection.MOD_ID, name));
    }

    private GanysTags() {
    }
}
