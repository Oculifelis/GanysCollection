# Gany's Collection pack settings

NeoForge 1.21.1 ships the Phase 1 and Phase 2 content. These paths start at `data/ganyscollection/` unless another namespace is shown.

| Path | Shipped behavior |
| --- | --- |
| `data_maps/block/crop_seeds.json` | Maps planted crops to the item returned by pick block. The four shipped crops give their original seed. Unlisted nether crops return ghost seeds. |
| `data_maps/entity_type/mob_heads.json` | Maps an entity type to its head item. A charged scythe takes that head. The optional `random` flag allows rare drops. Their chance is one in `base_roll` (200) minus `looting_reduction` (50) per Looting level, with a denominator of at least `minimum_roll` (50). |
| `tags/block/tillable_netherrack.json` | A hoe tills netherrack when there is air above it. |
| `tags/block/nether_crop_soil.json` | Nether crops grow on tilled netherrack. The wither shrub also checks this soil on its growth tick. |
| `tags/block/wither_shrub_harvest.json` | Using a shrub harvests adjacent wither skeleton skulls, both standing and wall-mounted. |
| `tags/block/ender_flower_soil.json` | Ender flowers grow on end stone. Bone meal works on the same soil in the End. |
| `tags/item/fireproof_chest_armor.json` | An equipped endium chestplate protects the wearer from fire damage. |

For example, `{"values":{"ganyscollection:hell_bush":"minecraft:pumpkin_seeds"}}` in the crop seeds map changes the hell bush pick result. Set `"replace":true` on a tag to replace all of its members.

## Other pack paths

- `tags/block/` also lists nether crops and glowing reed soil. `tags/item/` defines quartz dyeing groups, repair materials, gear supporting Imperviousness and items that store an inventory link.
- `recipe/`, `loot_table/` and `enchantment/` define crafting, drops and Imperviousness. Shared ingredients and vanilla tags are under `data/c/tags/` and `data/minecraft/tags/`.
- `worldgen/configured_feature/`, `worldgen/placed_feature/` and `neoforge/biome_modifier/` control world generation. `structure/` contains the test arena.

Run `runRuleDefaults runRuleOverride -PinteractionTests` through jobrunner at the next release. The two dedicated-server worlds exercise planting, harvesting, tilling, equipment and drops with the bundled defaults and the override pack under `src/packTest/override/`.
