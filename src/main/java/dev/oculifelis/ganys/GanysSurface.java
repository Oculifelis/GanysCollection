package dev.oculifelis.ganys;

import dev.oculifelis.ganys.block.BlazingCactoidBlock;
import dev.oculifelis.ganys.block.BlockDetectorBlock;
import dev.oculifelis.ganys.block.AnchoredEnderChestBlock;
import dev.oculifelis.ganys.block.AnchoredEnderChestBlockEntity;
import dev.oculifelis.ganys.block.VoidCrateBlock;
import dev.oculifelis.ganys.block.VoidCrateBlockEntity;
import dev.oculifelis.ganys.item.EnderBagItem;
import dev.oculifelis.ganys.item.NetherClubItem;
import dev.oculifelis.ganys.item.SceptreItem;
import dev.oculifelis.ganys.block.GlowBoxBlock;
import dev.oculifelis.ganys.block.WeepingPodBlock;
import dev.oculifelis.ganys.block.SoulTntBlock;
import dev.oculifelis.ganys.entity.SoulPrimedTnt;
import dev.oculifelis.ganys.entity.BlazeGolem;
import dev.oculifelis.ganys.entity.LightningBall;
import dev.oculifelis.ganys.entity.ThrownPoop;
import dev.oculifelis.ganys.item.PoopItem;
import dev.oculifelis.ganys.entity.AnchoredEnderChestMinecart;
import dev.oculifelis.ganys.item.AnchoredEnderChestMinecartItem;
import dev.oculifelis.ganys.block.HorseArmourStandBlock;
import dev.oculifelis.ganys.block.HorseArmourStandBlockEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import dev.oculifelis.ganys.block.SoulChestBlock;
import dev.oculifelis.ganys.block.SoulChestBlockEntity;
import dev.oculifelis.ganys.block.ChocolateCakeBlock;
import dev.oculifelis.ganys.block.BlockDetectorBlockEntity;
import dev.oculifelis.ganys.block.CamelliaCropBlock;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import java.util.LinkedHashMap;
import java.util.function.Supplier;
import dev.oculifelis.ganys.block.CushionBlock;
import dev.oculifelis.ganys.block.InvertedLampBlock;
import dev.oculifelis.ganys.block.SlowRailBlock;
import dev.oculifelis.ganys.item.IcyPickaxeItem;
import dev.oculifelis.ganys.item.WoodenWrenchItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ToolMaterial;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.core.HolderSet;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.RemoveStatusEffectsConsumeEffect;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Phase 3: Gany's Surface food, the tea line, fertiliser and simple storage blocks, plus Gany's Nether mob drops. */
public final class GanysSurface {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(GanysCollection.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(GanysCollection.MOD_ID);

    // blocks
    public static final DeferredBlock<CamelliaCropBlock> CAMELLIA = BLOCKS.registerBlock("camellia",
            CamelliaCropBlock::new, () -> Properties.ofFullCopy(Blocks.WHEAT).mapColor(MapColor.PLANT));
    public static final DeferredBlock<Block> CHARCOAL_BLOCK = BLOCKS.registerBlock("charcoal_block", Block::new,
            () -> Properties.ofFullCopy(Blocks.COAL_BLOCK).mapColor(MapColor.COLOR_GRAY));
    public static final DeferredBlock<Block> BLOCK_OF_POOP = BLOCKS.registerBlock("block_of_poop", Block::new,
            () -> Properties.of().mapColor(MapColor.DIRT).strength(0.5F).sound(SoundType.MUD));

    // tea line
    public static final DeferredItem<BlockItem> CAMELLIA_SEEDS = ITEMS.registerItem("camellia_seeds",
            p -> new BlockItem(CAMELLIA.get(), p), p -> p.useItemDescriptionPrefix().compostable(GanysItems.itemValue("compostable/camellia_seeds")));
    public static final DeferredItem<Item> TEA_LEAVES = ITEMS.registerSimpleItem("tea_leaves", p -> p.compostable(GanysItems.itemValue("compostable/tea_leaves")));
    public static final DeferredItem<Item> TEA_BAG = ITEMS.registerSimpleItem("tea_bag");
    public static final DeferredItem<Item> CLAY_MUG = ITEMS.registerSimpleItem("clay_mug");
    public static final DeferredItem<Item> MUG = ITEMS.registerSimpleItem("mug");
    /** Clears slowness, mining fatigue and weakness, then gives Speed IV for a minute. */
    public static final DeferredItem<Item> CUP_OF_TEA = ITEMS.registerSimpleItem("cup_of_tea", p -> p.stacksTo(1)
            .usingConvertsTo(MUG.get())
            .food(new FoodProperties.Builder().nutrition(0).saturationModifier(0).alwaysEdible().build(), tea()
                    .onConsume(new RemoveStatusEffectsConsumeEffect(HolderSet.direct(MobEffects.SLOWNESS, MobEffects.MINING_FATIGUE, MobEffects.WEAKNESS)))
                    .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.SPEED, 1200, 3))).build()));
    /** Tea made the wrong way round: clears speed, haste and jump boost and hands out the bad ones. */
    public static final DeferredItem<Item> MANKY_CUP_OF_TEA = ITEMS.registerSimpleItem("manky_cup_of_tea", p -> p.stacksTo(1)
            .usingConvertsTo(MUG.get())
            .food(new FoodProperties.Builder().nutrition(0).saturationModifier(0).alwaysEdible().build(), tea()
                    .onConsume(new RemoveStatusEffectsConsumeEffect(HolderSet.direct(MobEffects.SPEED, MobEffects.HASTE, MobEffects.JUMP_BOOST)))
                    .onConsume(new ApplyStatusEffectsConsumeEffect(java.util.List.of(
                            new MobEffectInstance(MobEffects.SLOWNESS, 1200, 3), new MobEffectInstance(MobEffects.MINING_FATIGUE, 1200),
                            new MobEffectInstance(MobEffects.WEAKNESS, 1200, 3), new MobEffectInstance(MobEffects.HUNGER, 900)))).build()));

    // food (nutrition and saturation from the original)
    public static final DeferredItem<Item> PINE_CONE = ITEMS.registerSimpleItem("pine_cone", p -> p.compostable(GanysItems.itemValue("compostable/pine_cone")));
    public static final DeferredItem<Item> PINE_NUTS = food("pine_nuts", 4, 0.3F);
    public static final DeferredItem<Item> CHOCOLATE_BAR = food("chocolate_bar", 3, 1.2F);
    public static final DeferredItem<Item> COOKED_EGG = ITEMS.registerSimpleItem("cooked_egg", p -> p.stacksTo(16)
            .food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.6F).build()));
    public static final DeferredItem<Item> ROASTED_SQUID = food("roasted_squid", 6, 0.5F);
    public static final DeferredItem<Item> BAT_STEW = ITEMS.registerSimpleItem("bat_stew", p -> p.stacksTo(1)
            .usingConvertsTo(Items.BOWL).food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.6F).build()));

    // fertiliser line: rot and fertiliser work as bone meal, as in the original
    public static final DeferredItem<BoneMealItem> ROT = ITEMS.registerItem("rot", BoneMealItem::new, p -> p.compostable(GanysItems.itemValue("compostable/rot")));
    public static final DeferredItem<BoneMealItem> FERTILISER = ITEMS.registerItem("fertiliser", BoneMealItem::new);
    public static final DeferredItem<PoopItem> POOP = ITEMS.registerItem("poop", PoopItem::new, p -> p.compostable(GanysItems.itemValue("compostable/poop")));
    public static final DeferredItem<PoopItem> BAT_POOP = ITEMS.registerItem("bat_poop", PoopItem::new, p -> p.compostable(GanysItems.itemValue("compostable/bat_poop")));
    public static final DeferredItem<BlockItem> BLOCK_OF_POOP_ITEM = ITEMS.registerSimpleBlockItem(BLOCK_OF_POOP, p -> p.compostable(GanysItems.itemValue("compostable/block_of_poop")));
    public static final DeferredItem<BlockItem> CHARCOAL_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(CHARCOAL_BLOCK, p -> p.cookingFuel(GanysItems.itemValue("cooking/charcoal_block")));

    // Gany's Nether mob drops and materials
    public static final DeferredItem<Item> BAT_WING = ITEMS.registerSimpleItem("bat_wing");
    public static final DeferredItem<Item> COOKED_BAT_WING = food("cooked_bat_wing", 1, 0.6F);
    public static final DeferredItem<Item> WOLF_TEETH = ITEMS.registerSimpleItem("wolf_teeth");
    public static final DeferredItem<Item> SILVERFISH_SCALE = ITEMS.registerSimpleItem("silverfish_scale");
    public static final DeferredItem<Item> LIVING_SOUL = ITEMS.registerSimpleItem("living_soul");
    public static final DeferredItem<Item> NETHER_CORE = ITEMS.registerSimpleItem("nether_core");

    // redstone, rails and tools
    public static final DeferredBlock<InvertedLampBlock> INVERTED_REDSTONE_LAMP = BLOCKS.registerBlock("inverted_redstone_lamp",
            InvertedLampBlock::new, () -> Properties.ofFullCopy(Blocks.REDSTONE_LAMP)
                    .lightLevel(s -> s.getValue(InvertedLampBlock.LIT) ? 15 : 0));
    public static final DeferredBlock<CushionBlock> CUSHION = BLOCKS.registerBlock("cushion", CushionBlock::new,
            () -> Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(0.2F).sound(SoundType.WOOL));
    public static final DeferredBlock<SlowRailBlock> SLOW_RAIL = BLOCKS.registerBlock("slow_rail", SlowRailBlock::new,
            () -> Properties.ofFullCopy(Blocks.POWERED_RAIL));
    public static final DeferredItem<BlockItem> INVERTED_REDSTONE_LAMP_ITEM = ITEMS.registerSimpleBlockItem(INVERTED_REDSTONE_LAMP);
    public static final DeferredItem<BlockItem> CUSHION_ITEM = ITEMS.registerSimpleBlockItem(CUSHION);
    public static final DeferredItem<BlockItem> SLOW_RAIL_ITEM = ITEMS.registerSimpleBlockItem(SLOW_RAIL);

    /** Iron-tier ice: 512 uses, speed 6, enchantability 14, mended with ice (values from the original). */
    public static final TagKey<Item> ICE_TOOL_MATERIALS = TagKey.create(Registries.ITEM, GanysCollection.id("ice_tool_materials"));
    public static final ToolMaterial ICE = new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 512, 6.0F, 2.0F, 14, ICE_TOOL_MATERIALS);
    public static final DeferredItem<IcyPickaxeItem> ICY_PICKAXE = ITEMS.registerItem("icy_pickaxe", IcyPickaxeItem::new,
            p -> p.pickaxe(ICE, 1.0F, -2.8F));
    public static final DeferredItem<WoodenWrenchItem> WOODEN_WRENCH = ITEMS.registerItem("wooden_wrench", WoodenWrenchItem::new,
            p -> p.stacksTo(1));

    // dye blocks: one solid block per dye colour, nine dyes each
    public static final Map<DyeColor, DeferredBlock<Block>> DYE_BLOCKS = new EnumMap<>(DyeColor.class);
    public static final Map<DyeColor, DeferredItem<BlockItem>> DYE_BLOCK_ITEMS = new EnumMap<>(DyeColor.class);

    static {
        for (DyeColor c : DyeColor.values()) {
            DeferredBlock<Block> b = BLOCKS.registerBlock(c.getName() + "_dye_block", Block::new,
                    () -> Properties.of().mapColor(c.getMapColor()).strength(0.8F).sound(SoundType.SAND));
            DYE_BLOCKS.put(c, b);
            DYE_BLOCK_ITEMS.put(c, ITEMS.registerSimpleBlockItem(b));
        }
    }

    // block detector: signals while a neighbour matches its filter item
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, GanysCollection.MOD_ID);
    public static final DeferredBlock<BlockDetectorBlock> BLOCK_DETECTOR = BLOCKS.registerBlock("block_detector", BlockDetectorBlock::new,
            () -> Properties.of().mapColor(MapColor.STONE).strength(2.0F).requiresCorrectToolForDrops());
    public static final DeferredItem<BlockItem> BLOCK_DETECTOR_ITEM = ITEMS.registerSimpleBlockItem(BLOCK_DETECTOR);
    public static final Supplier<BlockEntityType<BlockDetectorBlockEntity>> BLOCK_DETECTOR_ENTITY = BLOCK_ENTITIES.register("block_detector",
            () -> new BlockEntityType<>(BlockDetectorBlockEntity::new, BLOCK_DETECTOR.get()));

    // disguised trapdoors: a wooden trapdoor that looks like the planks around it
    public static final Map<String, DeferredBlock<TrapDoorBlock>> DISGUISED_TRAPDOORS = new LinkedHashMap<>();

    static {
        Object[][] woods = {{"oak", BlockSetType.OAK, Blocks.OAK_TRAPDOOR}, {"spruce", BlockSetType.SPRUCE, Blocks.SPRUCE_TRAPDOOR},
                {"birch", BlockSetType.BIRCH, Blocks.BIRCH_TRAPDOOR}, {"jungle", BlockSetType.JUNGLE, Blocks.JUNGLE_TRAPDOOR},
                {"acacia", BlockSetType.ACACIA, Blocks.ACACIA_TRAPDOOR}, {"dark_oak", BlockSetType.DARK_OAK, Blocks.DARK_OAK_TRAPDOOR},
                {"mangrove", BlockSetType.MANGROVE, Blocks.MANGROVE_TRAPDOOR}, {"cherry", BlockSetType.CHERRY, Blocks.CHERRY_TRAPDOOR},
                {"pale_oak", BlockSetType.PALE_OAK, Blocks.PALE_OAK_TRAPDOOR}, {"bamboo", BlockSetType.BAMBOO, Blocks.BAMBOO_TRAPDOOR},
                {"crimson", BlockSetType.CRIMSON, Blocks.CRIMSON_TRAPDOOR}, {"warped", BlockSetType.WARPED, Blocks.WARPED_TRAPDOOR}};
        for (Object[] w : woods) {
            BlockSetType type = (BlockSetType) w[1];
            Block kin = (Block) w[2];
            DeferredBlock<TrapDoorBlock> b = BLOCKS.registerBlock(w[0] + "_disguised_trapdoor", p -> new TrapDoorBlock(type, p),
                    () -> Properties.ofFullCopy(kin));
            DISGUISED_TRAPDOORS.put((String) w[0], b);
            ITEMS.registerSimpleBlockItem(b);
        }
    }

    /** Gany's Surface leaf walls: one wall per vanilla leaf, keyed by that leaf (its tint is borrowed on the client). */
    public static final Map<Block, DeferredBlock<WallBlock>> LEAF_WALLS = new LinkedHashMap<>();

    static {
        Object[][] leaves = {{"oak", Blocks.OAK_LEAVES}, {"spruce", Blocks.SPRUCE_LEAVES}, {"birch", Blocks.BIRCH_LEAVES},
                {"jungle", Blocks.JUNGLE_LEAVES}, {"acacia", Blocks.ACACIA_LEAVES}, {"dark_oak", Blocks.DARK_OAK_LEAVES},
                {"mangrove", Blocks.MANGROVE_LEAVES}, {"cherry", Blocks.CHERRY_LEAVES}, {"pale_oak", Blocks.PALE_OAK_LEAVES},
                {"azalea", Blocks.AZALEA_LEAVES}, {"flowering_azalea", Blocks.FLOWERING_AZALEA_LEAVES}};
        for (Object[] l : leaves) {
            Block kin = (Block) l[1];
            DeferredBlock<WallBlock> b = BLOCKS.registerBlock(l[0] + "_leaf_wall", WallBlock::new,
                    p -> p.mapColor(kin.defaultMapColor()).strength(1.0F).sound(kin.defaultBlockState().getSoundType())
                            .noOcclusion().isSuffocating((st, lv, ps) -> false).isViewBlocking((st, lv, ps, box) -> false)
                            .ignitedByLava());
            LEAF_WALLS.put(kin, b);
            ITEMS.registerSimpleBlockItem(b);
        }
    }

    // tranche C
    /** Nether cactus that grows on netherrack and sets what touches it alight. */
    public static final DeferredBlock<BlazingCactoidBlock> BLAZING_CACTOID = BLOCKS.registerBlock("blazing_cactoid", BlazingCactoidBlock::new,
            () -> Properties.of().mapColor(MapColor.NETHER).strength(0.4F).lightLevel(s -> 12).sound(SoundType.WOOL)
                    .randomTicks().noOcclusion().pushReaction(PushReaction.POPPED));
    public static final DeferredItem<BlockItem> BLAZING_CACTOID_ITEM = ITEMS.registerSimpleBlockItem(BLAZING_CACTOID);

    /** Six slices, eaten with either mouse button; what a slice feeds is the block data map ganyscollection:cake_food. */
    public static final DeferredBlock<ChocolateCakeBlock> CHOCOLATE_CAKE = BLOCKS.registerBlock("chocolate_cake", ChocolateCakeBlock::new,
            () -> Properties.ofFullCopy(Blocks.CAKE).mapColor(MapColor.COLOR_BROWN));
    public static final DeferredItem<BlockItem> CHOCOLATE_CAKE_ITEM = ITEMS.registerItem("chocolate_cake",
            p -> new BlockItem(CHOCOLATE_CAKE.get(), p), p -> p.stacksTo(1).useBlockDescriptionPrefix());

    /** Soul sand chest: pulls in items that touch it and slows anything else on it. */
    public static final DeferredBlock<SoulChestBlock> SOUL_CHEST = BLOCKS.registerBlock("soul_chest", SoulChestBlock::new,
            () -> Properties.of().mapColor(MapColor.COLOR_BROWN).strength(2.5F).sound(SoundType.SOUL_SAND));
    public static final DeferredItem<BlockItem> SOUL_CHEST_ITEM = ITEMS.registerSimpleBlockItem(SOUL_CHEST);
    public static final Supplier<BlockEntityType<SoulChestBlockEntity>> SOUL_CHEST_ENTITY = BLOCK_ENTITIES.register("soul_chest",
            () -> new BlockEntityType<>(SoulChestBlockEntity::new, SOUL_CHEST.get()));

    public static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities(GanysCollection.MOD_ID);

    /** Soul TNT: a fiery blast that leaves everything nearby slowed for minutes; numbers in the soul_tnt data map. */
    public static final DeferredBlock<SoulTntBlock> SOUL_TNT = BLOCKS.registerBlock("soul_tnt", SoulTntBlock::new,
            () -> Properties.of().mapColor(MapColor.COLOR_BROWN).instabreak().sound(SoundType.GRASS).ignitedByLava());
    public static final DeferredItem<BlockItem> SOUL_TNT_ITEM = ITEMS.registerSimpleBlockItem(SOUL_TNT);
    public static final Supplier<EntityType<SoulPrimedTnt>> SOUL_TNT_ENTITY = ENTITIES.registerEntityType("soul_tnt",
            SoulPrimedTnt::new, MobCategory.MISC, b -> b.sized(0.98F, 0.98F).fireImmune().clientTrackingRange(10).updateInterval(10));

    /** Weeping pod: grows on obsidian from a ghast tear and drops ghast tears; no item of its own. */
    public static final DeferredBlock<WeepingPodBlock> WEEPING_POD = BLOCKS.registerBlock("weeping_pod", WeepingPodBlock::new,
            () -> Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(0.2F, 5.0F).sound(SoundType.WOOD).randomTicks()
                    .noOcclusion().pushReaction(PushReaction.POPPED));

    /** Glow boxes: a light-15 glass post in each dye colour. */
    public static final Map<DyeColor, DeferredBlock<GlowBoxBlock>> GLOW_BOXES = new EnumMap<>(DyeColor.class);
    public static final Map<DyeColor, DeferredItem<BlockItem>> GLOW_BOX_ITEMS = new EnumMap<>(DyeColor.class);

    static {
        for (DyeColor c : DyeColor.values()) {
            DeferredBlock<GlowBoxBlock> b = BLOCKS.registerBlock(c.getName() + "_glow_box", GlowBoxBlock::new,
                    () -> Properties.of().mapColor(c.getMapColor()).strength(0.2F).sound(SoundType.GLASS).lightLevel(s -> 15).noOcclusion());
            GLOW_BOXES.put(c, b);
            GLOW_BOX_ITEMS.put(c, ITEMS.registerSimpleBlockItem(b));
        }
    }

    /** Ender bag: opens the holder's ender chest anywhere. */
    public static final DeferredItem<EnderBagItem> ENDER_BAG = ITEMS.registerItem("ender_bag", EnderBagItem::new, p -> p.stacksTo(1));

    /** Anchored ender chest: its placer's ender inventory, for anyone, while that player is online. */
    public static final DeferredBlock<AnchoredEnderChestBlock> ANCHORED_ENDER_CHEST = BLOCKS.registerBlock("anchored_ender_chest",
            AnchoredEnderChestBlock::new, () -> Properties.ofFullCopy(Blocks.ENDER_CHEST));
    public static final DeferredItem<BlockItem> ANCHORED_ENDER_CHEST_ITEM = ITEMS.registerSimpleBlockItem(ANCHORED_ENDER_CHEST);
    public static final Supplier<BlockEntityType<AnchoredEnderChestBlockEntity>> ANCHORED_ENDER_CHEST_ENTITY = BLOCK_ENTITIES.register(
            "anchored_ender_chest", () -> new BlockEntityType<>(AnchoredEnderChestBlockEntity::new, ANCHORED_ENDER_CHEST.get()));

    /** Void crate: storage that destroys overflow from hoppers and pipes. */
    public static final DeferredBlock<VoidCrateBlock> VOID_CRATE = BLOCKS.registerBlock("void_crate", VoidCrateBlock::new,
            () -> Properties.of().mapColor(MapColor.METAL).strength(2.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    public static final DeferredItem<BlockItem> VOID_CRATE_ITEM = ITEMS.registerSimpleBlockItem(VOID_CRATE);
    public static final Supplier<BlockEntityType<VoidCrateBlockEntity>> VOID_CRATE_ENTITY = BLOCK_ENTITIES.register("void_crate",
            () -> new BlockEntityType<>(VoidCrateBlockEntity::new, VOID_CRATE.get()));

    /** Nether club: heavy knockback that weakens as it wears. */
    public static final DeferredItem<NetherClubItem> NETHER_CLUB = ITEMS.registerItem("nether_club", NetherClubItem::new,
            p -> p.durability(256).component(net.minecraft.core.component.DataComponents.WEAPON, new net.minecraft.world.item.component.Weapon(1)));

    /** Sceptre caps: the top of each sceptre and what repairs it. */
    public static final DeferredItem<Item> FIRE_CHARGING_CAP = cap("fire_charging_cap");
    public static final DeferredItem<Item> LIGHTNING_CAP = cap("lightning_cap");
    public static final DeferredItem<Item> CONCEALMENT_CAP = cap("concealment_cap");
    public static final DeferredItem<Item> WITHERING_CAP = cap("withering_cap");
    /** Sceptres; numbers and ammo in the sceptre item data map, repair items in the repairs_sceptre_of_* tags. */
    public static final DeferredItem<SceptreItem> SCEPTRE_OF_FIRE_CHARGING = sceptre("sceptre_of_fire_charging", SceptreItem.Kind.FIRE_CHARGING, 32);
    public static final DeferredItem<SceptreItem> SCEPTRE_OF_LIGHTNING = sceptre("sceptre_of_lightning", SceptreItem.Kind.LIGHTNING, 128);
    public static final DeferredItem<SceptreItem> SCEPTRE_OF_CONCEALMENT = sceptre("sceptre_of_concealment", SceptreItem.Kind.CONCEALMENT, 128);
    public static final DeferredItem<SceptreItem> SCEPTRE_OF_WITHERING = sceptre("sceptre_of_withering", SceptreItem.Kind.WITHERING, 128);

    private static DeferredItem<Item> cap(String name) {
        return ITEMS.registerSimpleItem(name, p -> p.rarity(net.minecraft.world.item.Rarity.RARE)
                .component(net.minecraft.core.component.DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
    }

    private static DeferredItem<SceptreItem> sceptre(String name, SceptreItem.Kind kind, int durability) {
        return ITEMS.registerItem(name, p -> new SceptreItem(kind, p), p -> p.durability(durability)
                .rarity(net.minecraft.world.item.Rarity.EPIC).enchantable(22)
                .component(net.minecraft.core.component.DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
                .repairable(TagKey.create(Registries.ITEM, GanysCollection.id("repairs_" + name))));
    }

    /** Blaze golem: two blaze blocks and a pumpkin; it guards against monsters with small fireballs. Stats in the blaze_golem data map. */
    public static final Supplier<EntityType<BlazeGolem>> BLAZE_GOLEM = ENTITIES.registerEntityType("blaze_golem", BlazeGolem::new,
            MobCategory.MISC, b -> b.sized(1.4F, 3.9F).eyeHeight(3.1F).fireImmune().clientTrackingRange(10));

    /** Lightning ball: flies straight with no drop and calls a lightning bolt down where it hits. */
    public static final Supplier<EntityType<LightningBall>> LIGHTNING_BALL = ENTITIES.registerEntityType("lightning_ball",
            LightningBall::new, MobCategory.MISC, b -> b.sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10));

    /** Horse armour stand: a wooden horse that shows one horse armour from the horse_armour_stand_armour item tag. */
    public static final DeferredBlock<HorseArmourStandBlock> HORSE_ARMOUR_STAND = BLOCKS.registerBlock("horse_armour_stand",
            HorseArmourStandBlock::new, () -> Properties.of().mapColor(MapColor.WOOD).strength(1.0F).sound(SoundType.WOOD).noOcclusion()
                    .pushReaction(PushReaction.IMMOVEABLE));
    public static final DeferredItem<BlockItem> HORSE_ARMOUR_STAND_ITEM = ITEMS.registerSimpleBlockItem(HORSE_ARMOUR_STAND);
    public static final Supplier<BlockEntityType<HorseArmourStandBlockEntity>> HORSE_ARMOUR_STAND_ENTITY = BLOCK_ENTITIES.register(
            "horse_armour_stand", () -> new BlockEntityType<>(HorseArmourStandBlockEntity::new, HORSE_ARMOUR_STAND.get()));
    public static final TagKey<Item> HORSE_ARMOUR_STAND_ARMOUR = TagKey.create(Registries.ITEM, GanysCollection.id("horse_armour_stand_armour"));

    /** Anchored ender chest minecart: the owner's ender inventory on rails. */
    public static final Supplier<EntityType<AnchoredEnderChestMinecart>> ANCHORED_ENDER_CHEST_MINECART = ENTITIES.registerEntityType(
            "anchored_ender_chest_minecart", AnchoredEnderChestMinecart::new, MobCategory.MISC,
            b -> b.noLootTable().sized(0.98F, 0.7F).passengerAttachments(0.1875F).clientTrackingRange(8));
    public static final DeferredItem<AnchoredEnderChestMinecartItem> ANCHORED_ENDER_CHEST_MINECART_ITEM = ITEMS.registerItem(
            "anchored_ender_chest_minecart", AnchoredEnderChestMinecartItem::new, p -> p.stacksTo(1));

    /** Thrown poop and bat poop share one entity; it carries the thrown stack and draws it. */
    public static final Supplier<EntityType<ThrownPoop>> THROWN_POOP = ENTITIES.registerEntityType("poop", ThrownPoop::new,
            MobCategory.MISC, b -> b.noLootTable().sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10));

    // tranche E
    /** Item displays: a glass case in each dye colour that shows one item. */
    public static final Map<DyeColor, DeferredBlock<dev.oculifelis.ganys.block.ItemDisplayBlock>> ITEM_DISPLAYS = new EnumMap<>(DyeColor.class);

    static {
        for (DyeColor c : DyeColor.values()) {
            DeferredBlock<dev.oculifelis.ganys.block.ItemDisplayBlock> b = BLOCKS.registerBlock(c.getName() + "_item_display",
                    dev.oculifelis.ganys.block.ItemDisplayBlock::new,
                    () -> Properties.of().mapColor(c.getMapColor()).strength(1.0F).sound(SoundType.GLASS).noOcclusion());
            ITEM_DISPLAYS.put(c, b);
            ITEMS.registerSimpleBlockItem(b);
        }
    }

    public static final Supplier<BlockEntityType<dev.oculifelis.ganys.block.ItemDisplayBlockEntity>> ITEM_DISPLAY_ENTITY = BLOCK_ENTITIES.register(
            "item_display", () -> new BlockEntityType<>(dev.oculifelis.ganys.block.ItemDisplayBlockEntity::new,
                    ITEM_DISPLAYS.values().stream().map(DeferredBlock::get).toArray(Block[]::new)));

    /** Chest propellant: stacks on a chest and opens it from above. */
    public static final DeferredBlock<dev.oculifelis.ganys.block.ChestPropellantBlock> CHEST_PROPELLANT = BLOCKS.registerBlock("chest_propellant",
            dev.oculifelis.ganys.block.ChestPropellantBlock::new,
            () -> Properties.of().mapColor(MapColor.SAND).strength(1.0F).requiresCorrectToolForDrops().noOcclusion());
    public static final DeferredItem<BlockItem> CHEST_PROPELLANT_ITEM = ITEMS.registerSimpleBlockItem(CHEST_PROPELLANT);
    public static final Supplier<BlockEntityType<dev.oculifelis.ganys.block.ChestPropellantBlockEntity>> CHEST_PROPELLANT_ENTITY = BLOCK_ENTITIES.register(
            "chest_propellant", () -> new BlockEntityType<>(dev.oculifelis.ganys.block.ChestPropellantBlockEntity::new, CHEST_PROPELLANT.get()));

    /** Storage case: eight of one item packed into one. */
    public static final DeferredItem<dev.oculifelis.ganys.item.StorageCaseItem> STORAGE_CASE = ITEMS.registerItem("storage_case",
            dev.oculifelis.ganys.item.StorageCaseItem::new);

    private static Consumable.Builder tea() {
        return Consumables.defaultDrink().consumeSeconds(1.75F);
    }

    private static DeferredItem<Item> food(String name, int nutrition, float saturation) {
        return ITEMS.registerSimpleItem(name, p -> p.food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build()));
    }

    private GanysSurface() {
    }
}
