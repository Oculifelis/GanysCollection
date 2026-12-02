package dev.oculifelis.ganys;

import dev.oculifelis.ganys.block.CubicDislocatorBlock;
import dev.oculifelis.ganys.block.DislocatorBlock;
import dev.oculifelis.ganys.block.DislocatorBlockEntity;
import dev.oculifelis.ganys.block.ExtendedSpawnerBlock;
import dev.oculifelis.ganys.block.ExtendedSpawnerBlockEntity;
import dev.oculifelis.ganys.block.OrganicMatterCompressorBlock;
import dev.oculifelis.ganys.block.MagmaticCentrifugeBlock;
import dev.oculifelis.ganys.block.MagmaticCentrifugeBlockEntity;
import dev.oculifelis.ganys.block.NetherMachineBlock;
import dev.oculifelis.ganys.block.OrganicMatterCompressorBlockEntity;
import dev.oculifelis.ganys.block.ThermalSmelterBlock;
import dev.oculifelis.ganys.block.ThermalSmelterBlockEntity;
import dev.oculifelis.ganys.block.VolcanicFurnaceBlock;
import dev.oculifelis.ganys.block.VolcanicFurnaceBlockEntity;
import dev.oculifelis.ganys.menu.MagmaticCentrifugeMenu;
import dev.oculifelis.ganys.menu.ThermalSmelterMenu;
import dev.oculifelis.ganys.menu.VolcanicFurnaceMenu;
import dev.oculifelis.ganys.item.GearalyserItem;
import dev.oculifelis.ganys.item.HorsalyserItem;
import dev.oculifelis.ganys.item.SkeletonSpawnerItem;
import dev.oculifelis.ganys.item.SpawnerUpgradeItem;
import dev.oculifelis.ganys.menu.GearalyserMenu;
import dev.oculifelis.ganys.menu.OrganicMatterCompressorMenu;
import dev.oculifelis.ganys.world.NetherCropFeature;
import dev.oculifelis.ganys.world.WitherShrubFeature;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Spawners and their upgrades, the Nether machines, dislocators, the organic matter compressor, the analysers and wither shrub generation. */
public final class GanysMachines {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(GanysCollection.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(GanysCollection.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, GanysCollection.MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, GanysCollection.MOD_ID);
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, GanysCollection.MOD_ID);

    // Gany's Nether extended spawner and upgrades
    public static final DeferredBlock<ExtendedSpawnerBlock> EXTENDED_SPAWNER = BLOCKS.registerBlock("extended_spawner", ExtendedSpawnerBlock::new,
            Properties.of().mapColor(MapColor.STONE).strength(5.0F).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> EXTENDED_SPAWNER_ITEM = ITEMS.registerSimpleBlockItem(EXTENDED_SPAWNER,
            new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final Supplier<BlockEntityType<ExtendedSpawnerBlockEntity>> EXTENDED_SPAWNER_ENTITY = BLOCK_ENTITIES.register("extended_spawner",
            () -> BlockEntityType.Builder.of(ExtendedSpawnerBlockEntity::new, EXTENDED_SPAWNER.get()).build(null));
    public static final Map<SpawnerUpgrade.Kind, DeferredItem<SpawnerUpgradeItem>> SPAWNER_UPGRADES = new LinkedHashMap<>();

    static {
        for (SpawnerUpgrade.Kind kind : SpawnerUpgrade.Kind.values()) {
            SPAWNER_UPGRADES.put(kind, ITEMS.registerItem("spawner_upgrade_" + kind.getSerializedName(), SpawnerUpgradeItem::new));
        }
    }

    // Gany's Nether skeleton spawners
    public static final DeferredItem<SkeletonSpawnerItem> SKELETON_SPAWNER = ITEMS.registerItem("skeleton_spawner",
            p -> new SkeletonSpawnerItem(p, () -> EntityType.SKELETON));
    public static final DeferredItem<SkeletonSpawnerItem> WITHER_SKELETON_SPAWNER = ITEMS.registerItem("wither_skeleton_spawner",
            p -> new SkeletonSpawnerItem(p, () -> EntityType.WITHER_SKELETON));

    // Gany's Nether volcanic furnace, thermal smelter and magmatic centrifuge
    public static final DeferredBlock<VolcanicFurnaceBlock> VOLCANIC_FURNACE = BLOCKS.registerBlock("volcanic_furnace", VolcanicFurnaceBlock::new,
            Properties.of().mapColor(MapColor.NETHER).strength(3.5F).requiresCorrectToolForDrops().sound(SoundType.STONE)
                    .lightLevel(s -> s.getValue(NetherMachineBlock.LIT) ? 13 : 0));
    public static final DeferredItem<BlockItem> VOLCANIC_FURNACE_ITEM = ITEMS.registerSimpleBlockItem(VOLCANIC_FURNACE);
    public static final Supplier<BlockEntityType<VolcanicFurnaceBlockEntity>> VOLCANIC_FURNACE_ENTITY = BLOCK_ENTITIES.register("volcanic_furnace",
            () -> BlockEntityType.Builder.of(VolcanicFurnaceBlockEntity::new, VOLCANIC_FURNACE.get()).build(null));
    public static final Supplier<MenuType<VolcanicFurnaceMenu>> VOLCANIC_FURNACE_MENU = MENUS.register("volcanic_furnace",
            () -> new MenuType<>(VolcanicFurnaceMenu::new, FeatureFlags.VANILLA_SET));
    public static final DeferredBlock<ThermalSmelterBlock> THERMAL_SMELTER = BLOCKS.registerBlock("thermal_smelter", ThermalSmelterBlock::new,
            Properties.of().mapColor(MapColor.STONE).strength(2.5F).requiresCorrectToolForDrops().sound(SoundType.STONE)
                    .lightLevel(s -> s.getValue(NetherMachineBlock.LIT) ? 13 : 0));
    public static final DeferredItem<BlockItem> THERMAL_SMELTER_ITEM = ITEMS.registerSimpleBlockItem(THERMAL_SMELTER);
    public static final Supplier<BlockEntityType<ThermalSmelterBlockEntity>> THERMAL_SMELTER_ENTITY = BLOCK_ENTITIES.register("thermal_smelter",
            () -> BlockEntityType.Builder.of(ThermalSmelterBlockEntity::new, THERMAL_SMELTER.get()).build(null));
    public static final Supplier<MenuType<ThermalSmelterMenu>> THERMAL_SMELTER_MENU = MENUS.register("thermal_smelter",
            () -> new MenuType<>(ThermalSmelterMenu::new, FeatureFlags.VANILLA_SET));
    public static final DeferredBlock<MagmaticCentrifugeBlock> MAGMATIC_CENTRIFUGE = BLOCKS.registerBlock("magmatic_centrifuge", MagmaticCentrifugeBlock::new,
            Properties.of().mapColor(MapColor.GOLD).strength(3.5F).requiresCorrectToolForDrops().sound(SoundType.METAL));
    public static final DeferredItem<BlockItem> MAGMATIC_CENTRIFUGE_ITEM = ITEMS.registerSimpleBlockItem(MAGMATIC_CENTRIFUGE);
    public static final Supplier<BlockEntityType<MagmaticCentrifugeBlockEntity>> MAGMATIC_CENTRIFUGE_ENTITY = BLOCK_ENTITIES.register("magmatic_centrifuge",
            () -> BlockEntityType.Builder.of(MagmaticCentrifugeBlockEntity::new, MAGMATIC_CENTRIFUGE.get()).build(null));
    public static final Supplier<MenuType<MagmaticCentrifugeMenu>> MAGMATIC_CENTRIFUGE_MENU = MENUS.register("magmatic_centrifuge",
            () -> new MenuType<>(MagmaticCentrifugeMenu::new, FeatureFlags.VANILLA_SET));

    // Gany's Surface market
    public static final DeferredBlock<dev.oculifelis.ganys.block.MarketBlock> MARKET = BLOCKS.registerBlock("market", dev.oculifelis.ganys.block.MarketBlock::new,
            Properties.of().mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD).noOcclusion().ignitedByLava());
    public static final DeferredItem<BlockItem> MARKET_ITEM = ITEMS.registerSimpleBlockItem(MARKET);
    public static final Supplier<BlockEntityType<dev.oculifelis.ganys.block.MarketBlockEntity>> MARKET_ENTITY = BLOCK_ENTITIES.register("market",
            () -> BlockEntityType.Builder.of(dev.oculifelis.ganys.block.MarketBlockEntity::new, MARKET.get()).build(null));
    public static final Supplier<MenuType<dev.oculifelis.ganys.menu.MarketMenu>> MARKET_MENU = MENUS.register("market",
            () -> new MenuType<>(dev.oculifelis.ganys.menu.MarketMenu::new, FeatureFlags.VANILLA_SET));

    // Gany's End time manipulator and its infused gems
    public static final DeferredBlock<dev.oculifelis.ganys.block.TimeManipulatorBlock> TIME_MANIPULATOR = BLOCKS.registerBlock("time_manipulator",
            dev.oculifelis.ganys.block.TimeManipulatorBlock::new,
            Properties.of().mapColor(MapColor.WOOD).strength(10.0F, 25.0F).sound(SoundType.WOOD).noOcclusion());
    public static final DeferredItem<BlockItem> TIME_MANIPULATOR_ITEM = ITEMS.registerSimpleBlockItem(TIME_MANIPULATOR);
    public static final Supplier<BlockEntityType<dev.oculifelis.ganys.block.TimeManipulatorBlockEntity>> TIME_MANIPULATOR_ENTITY = BLOCK_ENTITIES.register("time_manipulator",
            () -> BlockEntityType.Builder.of(dev.oculifelis.ganys.block.TimeManipulatorBlockEntity::new, TIME_MANIPULATOR.get()).build(null));
    public static final DeferredItem<Item> INFUSED_GEM_NIGHT = ITEMS.registerSimpleItem("infused_gem_night", new Item.Properties().stacksTo(16));
    public static final DeferredItem<Item> INFUSED_GEM_DAY = ITEMS.registerSimpleItem("infused_gem_day", new Item.Properties().stacksTo(16));

    // Gany's Surface dislocators
    public static final DeferredItem<Item> OBSIDIAN_HEAD = ITEMS.registerSimpleItem("obsidian_head", new Item.Properties().stacksTo(16));
    public static final DeferredBlock<DislocatorBlock> DISLOCATOR = BLOCKS.registerBlock("dislocator", p -> new DislocatorBlock(p, false),
            Properties.of().mapColor(MapColor.WOOL).strength(0.2F).sound(SoundType.WOOL).ignitedByLava());
    public static final DeferredItem<BlockItem> DISLOCATOR_ITEM = ITEMS.registerSimpleBlockItem(DISLOCATOR);
    public static final DeferredBlock<DislocatorBlock> SENSORING_DISLOCATOR = BLOCKS.registerBlock("sensoring_dislocator", p -> new DislocatorBlock(p, true),
            Properties.of().mapColor(MapColor.WOOL).strength(0.2F).sound(SoundType.WOOL).ignitedByLava());
    public static final DeferredItem<BlockItem> SENSORING_DISLOCATOR_ITEM = ITEMS.registerSimpleBlockItem(SENSORING_DISLOCATOR);
    public static final DeferredBlock<CubicDislocatorBlock> CUBIC_SENSORING_DISLOCATOR = BLOCKS.registerBlock("cubic_sensoring_dislocator",
            CubicDislocatorBlock::new,
            Properties.of().mapColor(MapColor.WOOL).strength(0.2F).sound(SoundType.WOOL).ignitedByLava());
    public static final DeferredItem<BlockItem> CUBIC_SENSORING_DISLOCATOR_ITEM = ITEMS.registerSimpleBlockItem(CUBIC_SENSORING_DISLOCATOR);
    public static final Supplier<BlockEntityType<DislocatorBlockEntity>> DISLOCATOR_ENTITY = BLOCK_ENTITIES.register("dislocator",
            () -> BlockEntityType.Builder.of(DislocatorBlockEntity::new, DISLOCATOR.get(), SENSORING_DISLOCATOR.get(), CUBIC_SENSORING_DISLOCATOR.get()).build(null));

    // Gany's Surface organic matter compressor
    public static final DeferredBlock<OrganicMatterCompressorBlock> ORGANIC_MATTER_COMPRESSOR = BLOCKS.registerBlock("organic_matter_compressor",
            OrganicMatterCompressorBlock::new,
            Properties.of().mapColor(MapColor.STONE).strength(3.5F).requiresCorrectToolForDrops().sound(SoundType.STONE));
    public static final DeferredItem<BlockItem> ORGANIC_MATTER_COMPRESSOR_ITEM = ITEMS.registerSimpleBlockItem(ORGANIC_MATTER_COMPRESSOR);
    public static final Supplier<BlockEntityType<OrganicMatterCompressorBlockEntity>> ORGANIC_MATTER_COMPRESSOR_ENTITY = BLOCK_ENTITIES.register(
            "organic_matter_compressor", () -> BlockEntityType.Builder.of(OrganicMatterCompressorBlockEntity::new, ORGANIC_MATTER_COMPRESSOR.get()).build(null));
    public static final Supplier<MenuType<OrganicMatterCompressorMenu>> ORGANIC_MATTER_COMPRESSOR_MENU = MENUS.register("organic_matter_compressor",
            () -> new MenuType<>(OrganicMatterCompressorMenu::new, FeatureFlags.VANILLA_SET));

    // Gany's Surface horsalyser and gearalyser
    public static final DeferredItem<HorsalyserItem> HORSALYSER = ITEMS.registerItem("horsalyser", HorsalyserItem::new, new Item.Properties().durability(64));
    public static final DeferredItem<GearalyserItem> GEARALYSER = ITEMS.registerItem("gearalyser", GearalyserItem::new, new Item.Properties().stacksTo(1));
    public static final Supplier<MenuType<GearalyserMenu>> GEARALYSER_MENU = MENUS.register("gearalyser",
            () -> new MenuType<>(GearalyserMenu::new, FeatureFlags.VANILLA_SET));

    // Gany's Nether wither shrub world generation
    public static final Supplier<WitherShrubFeature> WITHER_SHRUB_FEATURE = FEATURES.register("wither_shrub",
            () -> new WitherShrubFeature(WitherShrubFeature.Config.CODEC));
    public static final Supplier<NetherCropFeature> NETHER_CROP_FEATURE = FEATURES.register("nether_crop",
            () -> new NetherCropFeature(NetherCropFeature.Config.CODEC));

    public static void register(net.neoforged.bus.api.IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        MENUS.register(modBus);
        FEATURES.register(modBus);
    }

    private GanysMachines() {
    }
}
