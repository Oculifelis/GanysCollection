package dev.oculifelis.ganys;

import dev.oculifelis.ganys.block.CubicDislocatorBlock;
import dev.oculifelis.ganys.block.DislocatorBlock;
import dev.oculifelis.ganys.block.DislocatorBlockEntity;
import dev.oculifelis.ganys.block.ExtendedSpawnerBlock;
import dev.oculifelis.ganys.block.ExtendedSpawnerBlockEntity;
import dev.oculifelis.ganys.block.OrganicMatterCompressorBlock;
import dev.oculifelis.ganys.block.OrganicMatterCompressorBlockEntity;
import dev.oculifelis.ganys.item.GearalyserItem;
import dev.oculifelis.ganys.item.HorsalyserItem;
import dev.oculifelis.ganys.item.SkeletonSpawnerItem;
import dev.oculifelis.ganys.item.SpawnerUpgradeItem;
import dev.oculifelis.ganys.menu.GearalyserMenu;
import dev.oculifelis.ganys.menu.OrganicMatterCompressorMenu;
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

/** Spawners and their upgrades, dislocators, the organic matter compressor, the analysers and wither shrub generation. */
public final class GanysMachines {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(GanysCollection.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(GanysCollection.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, GanysCollection.MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, GanysCollection.MOD_ID);
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, GanysCollection.MOD_ID);

    // Gany's Nether extended spawner and upgrades
    public static final DeferredBlock<ExtendedSpawnerBlock> EXTENDED_SPAWNER = BLOCKS.registerBlock("extended_spawner", ExtendedSpawnerBlock::new,
            () -> Properties.of().mapColor(MapColor.STONE).strength(5.0F).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> EXTENDED_SPAWNER_ITEM = ITEMS.registerSimpleBlockItem(EXTENDED_SPAWNER,
            p -> p.rarity(Rarity.UNCOMMON));
    public static final Supplier<BlockEntityType<ExtendedSpawnerBlockEntity>> EXTENDED_SPAWNER_ENTITY = BLOCK_ENTITIES.register("extended_spawner",
            () -> new BlockEntityType<>(ExtendedSpawnerBlockEntity::new, EXTENDED_SPAWNER.get()));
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

    // Gany's Surface dislocators
    public static final DeferredItem<Item> OBSIDIAN_HEAD = ITEMS.registerSimpleItem("obsidian_head", p -> p.stacksTo(16));
    public static final DeferredBlock<DislocatorBlock> DISLOCATOR = BLOCKS.registerBlock("dislocator", p -> new DislocatorBlock(p, false),
            () -> Properties.of().mapColor(MapColor.WOOL).strength(0.2F).sound(SoundType.WOOL).ignitedByLava());
    public static final DeferredItem<BlockItem> DISLOCATOR_ITEM = ITEMS.registerSimpleBlockItem(DISLOCATOR);
    public static final DeferredBlock<DislocatorBlock> SENSORING_DISLOCATOR = BLOCKS.registerBlock("sensoring_dislocator", p -> new DislocatorBlock(p, true),
            () -> Properties.of().mapColor(MapColor.WOOL).strength(0.2F).sound(SoundType.WOOL).ignitedByLava());
    public static final DeferredItem<BlockItem> SENSORING_DISLOCATOR_ITEM = ITEMS.registerSimpleBlockItem(SENSORING_DISLOCATOR);
    public static final DeferredBlock<CubicDislocatorBlock> CUBIC_SENSORING_DISLOCATOR = BLOCKS.registerBlock("cubic_sensoring_dislocator",
            CubicDislocatorBlock::new,
            () -> Properties.of().mapColor(MapColor.WOOL).strength(0.2F).sound(SoundType.WOOL).ignitedByLava());
    public static final DeferredItem<BlockItem> CUBIC_SENSORING_DISLOCATOR_ITEM = ITEMS.registerSimpleBlockItem(CUBIC_SENSORING_DISLOCATOR);
    public static final Supplier<BlockEntityType<DislocatorBlockEntity>> DISLOCATOR_ENTITY = BLOCK_ENTITIES.register("dislocator",
            () -> new BlockEntityType<>(DislocatorBlockEntity::new, DISLOCATOR.get(), SENSORING_DISLOCATOR.get(), CUBIC_SENSORING_DISLOCATOR.get()));

    // Gany's Surface organic matter compressor
    public static final DeferredBlock<OrganicMatterCompressorBlock> ORGANIC_MATTER_COMPRESSOR = BLOCKS.registerBlock("organic_matter_compressor",
            OrganicMatterCompressorBlock::new,
            () -> Properties.of().mapColor(MapColor.STONE).strength(3.5F).requiresCorrectToolForDrops().sound(SoundType.STONE));
    public static final DeferredItem<BlockItem> ORGANIC_MATTER_COMPRESSOR_ITEM = ITEMS.registerSimpleBlockItem(ORGANIC_MATTER_COMPRESSOR);
    public static final Supplier<BlockEntityType<OrganicMatterCompressorBlockEntity>> ORGANIC_MATTER_COMPRESSOR_ENTITY = BLOCK_ENTITIES.register(
            "organic_matter_compressor", () -> new BlockEntityType<>(OrganicMatterCompressorBlockEntity::new, ORGANIC_MATTER_COMPRESSOR.get()));
    public static final Supplier<MenuType<OrganicMatterCompressorMenu>> ORGANIC_MATTER_COMPRESSOR_MENU = MENUS.register("organic_matter_compressor",
            () -> new MenuType<>(OrganicMatterCompressorMenu::new, FeatureFlags.VANILLA_SET));

    // Gany's Surface horsalyser and gearalyser
    public static final DeferredItem<HorsalyserItem> HORSALYSER = ITEMS.registerItem("horsalyser", HorsalyserItem::new, p -> p.durability(64));
    public static final DeferredItem<GearalyserItem> GEARALYSER = ITEMS.registerItem("gearalyser", GearalyserItem::new, p -> p.stacksTo(1));
    public static final Supplier<MenuType<GearalyserMenu>> GEARALYSER_MENU = MENUS.register("gearalyser",
            () -> new MenuType<>(GearalyserMenu::new, FeatureFlags.VANILLA_SET));

    // Gany's Nether wither shrub world generation
    public static final Supplier<WitherShrubFeature> WITHER_SHRUB_FEATURE = FEATURES.register("wither_shrub",
            () -> new WitherShrubFeature(WitherShrubFeature.Config.CODEC));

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
