package dev.oculifelis.ganys.config;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Common config: one switch per feature, all on by default. A feature that is off loses its recipes, loot modifiers and
 * world gen through the ganyscollection:feature load condition; its blocks and items stay registered. A compat group
 * that is off loses its recipes, materials and data for that mod, and its event hooks do nothing.
 */
public final class GanysConfig {
    public static final Map<String, List<String>> SECTIONS = new LinkedHashMap<>();

    static {
        SECTIONS.put("surface", List.of("tea", "flour", "pine_cone", "cooked_egg", "chocolate", "mob_drops", "poop", "mob_heads",
                "inverted_lamp", "cushion", "slow_rail", "icy_pickaxe", "wooden_wrench", "dye_blocks", "block_detector",
                "disguised_trapdoors", "leaf_walls", "wooden_armour", "buckets", "charcoal_block", "soul_chest", "soul_tnt",
                "weeping_pod", "glow_boxes", "ender_bag", "anchored_ender_chest", "anchored_ender_chest_minecart", "void_crate",
                "nether_club", "sceptres", "horse_armour_stand", "blaze_golem", "item_display", "chest_propellant", "storage_case",
                "village_finder", "work_tables", "rain_detector", "fertilised_soil", "dislocators", "organic_matter_compressor", "analysers", "market"));
        SECTIONS.put("nether", List.of("quartz_berries", "lava_berries", "glowing_reed", "spectre_wheat", "wither_shrub",
                "tilled_netherrack", "soul_glass", "coloured_quartz", "blaze_metal", "blazing_cactoid", "living_soul", "nether_core", "lava_cells",
                "extended_spawner", "skeleton_spawners",
                "volcanic_furnace", "thermal_smelter", "magmatic_centrifuge"));
        SECTIONS.put("end", List.of("endium", "ender_scythe", "ender_pearl_blocks", "ender_flower", "endstone_tiles", "ender_furnace", "time_manipulator",
                "filtering_hoppers", "speedy_hoppers", "shifters", "ender_toggler", "infinite_water_source", "emulator", "inventory_binder"));
        // other mods: each group only matters while that mod is installed
        SECTIONS.put("compat", List.of("tinkers_construct", "silent_gear", "mariculture", "complicated_bees", "thaumaturge", "slowlight", "colorfly"));
    }

    private static final Map<String, ModConfigSpec.BooleanValue> VALUES = new LinkedHashMap<>();
    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.IntValue COMPRESSOR_MAX_Y;
    private static final ModConfigSpec.BooleanValue ENDER_TOGGLER_SOUND;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.comment(" Turn a feature off to remove its recipes, mob drops and world generation. Needs a world reload.").push("features");
        SECTIONS.forEach((section, names) -> {
            b.push(section);
            for (String n : names) VALUES.put(n, b.define(n, true));
            b.pop();
        });
        b.pop();
        b.push("machines");
        COMPRESSOR_MAX_Y = b.comment(" The organic matter compressor only works at or below this height.")
                .defineInRange("organic_matter_compressor_max_y", 15, -2048, 2048);
        ENDER_TOGGLER_SOUND = b.comment(" Ender togglers make the teleport sound when they open and close.").define("ender_toggler_sound", true);
        b.pop();
        SPEC = b.build();
    }

    public static boolean known(String feature) {
        return VALUES.containsKey(feature);
    }

    /** True when the feature is on. Before the config file has loaded every feature counts as on. */
    public static boolean enabled(String feature) {
        ModConfigSpec.BooleanValue v = VALUES.get(feature);
        return v == null || !SPEC.isLoaded() || v.get();
    }

    public static ModConfigSpec.BooleanValue value(String feature) {
        return VALUES.get(feature);
    }

    public static int compressorMaxY() {
        return SPEC.isLoaded() ? COMPRESSOR_MAX_Y.get() : 15;
    }

    public static boolean enderTogglerSound() {
        return !SPEC.isLoaded() || ENDER_TOGGLER_SOUND.get();
    }

    private GanysConfig() {
    }
}
