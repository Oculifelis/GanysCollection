# Gany's Collection pack settings

On NeoForge 26.3 the following paths are relative to `data/ganyscollection/`. A higher-priority pack can change individual entries in the `values` object of a data map.

| Data map | What it controls |
| --- | --- |
| `data_maps/block/crop_seeds.json` | Crop block IDs map to their pick-block seed item. Unlisted nether crops use ghost seeds. |
| `data_maps/fluid/icy_pickaxe_results.json` | Fluid IDs map to the blocks the icy pickaxe makes. Water gives ice, lava gives obsidian and flowing lava gives cobblestone. Flowing water has no entry. |
| `data_maps/item/detector_fluids.json` | Maps filter items to lists of fluid IDs or a fluid tag. Each vanilla bucket matches its source and flowing fluid. Filters without entries still match block items and ripe crops. |
| `data_maps/entity_type/mob_heads.json` | Sets the head drop and whether it can drop without a charged scythe. Random drops roll one in `base_roll` (200), reduced by `looting_reduction` (50) per Looting level, down to `minimum_roll` (50). |
| `data_maps/block/cake_food.json`, `data_maps/block/soul_tnt.json` | Food per slice and soul TNT settings. |
| `data_maps/entity_type/blaze_golem.json`, `data_maps/item/club_knockback.json` | Blaze golem stats and Nether Club knockback. |

For example, `{"values":{"minecraft:flowing_water":"minecraft:packed_ice"}}` in the icy pickaxe map lets it freeze flowing water.

## Tags

| Folder | Tag names and effects |
| --- | --- |
| `tags/block/` | `tillable_netherrack` controls what a hoe can turn into tilled netherrack. `nether_crop_soil` supports nether crops and wither shrub growth. `ender_flower_soil` controls both planting and bone meal in the End. `wither_shrub_harvest` selects the adjacent blocks a shrub can harvest. |
| `tags/item/` | Items in `pod_fertilizers` grow a weeping pod. Items in `fireproof_chest_armor` prevent fire damage when worn in the chest slot. |
| `tags/block/` and `tags/item/` | Other tags select reed and cactoid soil, crops, pod supports and planting items, golem heads, glow boxes, quartz dyeing groups, inventory taggers, repair materials and enchantable gear. |

## Other data

- `recipe/`, `loot_table/`, `loot_modifiers/` and `enchantment/` contain recipes, drops and Imperviousness.
- `worldgen/feature/`, `worldgen/placed_feature/` and `neoforge/biome_modifier/` control crop and ore generation.
- `context_int_provider/compostable/` sets the layers added by each compostable item, including the first layer. `context_int_provider/cooking/` sets burn time for the charcoal block and individual wooden armour pieces.
- `block_transformer/till_netherrack.json` defines the hoe transformation applied after the normal hoe rules. Shared ingredient and vanilla block and item tags live under `data/c/tags/` and `data/minecraft/tags/`.
