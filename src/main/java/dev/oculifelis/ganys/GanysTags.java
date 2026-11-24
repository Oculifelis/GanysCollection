package dev.oculifelis.ganys;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class GanysTags {
    public static final TagKey<Block> TILLABLE_NETHERRACK = block("tillable_netherrack");
    public static final TagKey<Block> NETHER_CROP_SOIL = block("nether_crop_soil");
    public static final TagKey<Block> WITHER_SHRUB_HARVEST = block("wither_shrub_harvest");
    public static final TagKey<Item> FIREPROOF_CHEST_ARMOR = TagKey.create(Registries.ITEM, GanysCollection.id("fireproof_chest_armor"));
    public static final TagKey<Block> NETHER_CROPS = block("nether_crops");
    public static final TagKey<Block> GLOWING_REED_SOIL = block("glowing_reed_soil");
    public static final TagKey<Block> ENDER_FLOWER_SOIL = block("ender_flower_soil");
    /** Endium tools and bows that can be tagged to an inventory. */
    public static final TagKey<Item> INVENTORY_TAGGERS = TagKey.create(Registries.ITEM, GanysCollection.id("inventory_taggers"));

    private static TagKey<Block> block(String name) {
        return TagKey.create(Registries.BLOCK, GanysCollection.id(name));
    }

    private GanysTags() {
    }
}
