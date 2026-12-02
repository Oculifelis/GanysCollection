package dev.oculifelis.ganys;

import net.minecraft.world.item.Item;
import dev.oculifelis.ganys.block.DenseLavaCellBlock;
import dev.oculifelis.ganys.block.EnderFurnaceBlock;
import dev.oculifelis.ganys.block.EnderFurnaceBlockEntity;
import dev.oculifelis.ganys.block.FertilisedSoilBlock;
import dev.oculifelis.ganys.block.FocusedLavaCellBlock;
import dev.oculifelis.ganys.block.RainDetectorBlock;
import dev.oculifelis.ganys.block.WorkTableBlock;
import dev.oculifelis.ganys.block.WorkTableBlockEntity;
import dev.oculifelis.ganys.item.PortableDualWorkTableItem;
import dev.oculifelis.ganys.item.VillageFinderItem;
import dev.oculifelis.ganys.menu.EnderFurnaceMenu;
import dev.oculifelis.ganys.menu.WorkTableMenu;
import dev.oculifelis.ganys.recipe.EnderFurnaceRecipe;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Ender furnace, village finder, work tables, rain detector, fertilised soil and lava cells. */
public final class GanysWorks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(GanysCollection.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(GanysCollection.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, GanysCollection.MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, GanysCollection.MOD_ID);
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, GanysCollection.MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, GanysCollection.MOD_ID);

    // Gany's End ender furnace
    public static final DeferredBlock<EnderFurnaceBlock> ENDER_FURNACE = BLOCKS.registerBlock("ender_furnace", EnderFurnaceBlock::new,
            Properties.of().mapColor(MapColor.SAND).strength(5.0F).requiresCorrectToolForDrops()
                    .lightLevel(s -> s.getValue(EnderFurnaceBlock.LIT) ? 15 : 0));
    public static final DeferredItem<BlockItem> ENDER_FURNACE_ITEM = ITEMS.registerSimpleBlockItem(ENDER_FURNACE);
    public static final Supplier<BlockEntityType<EnderFurnaceBlockEntity>> ENDER_FURNACE_ENTITY = BLOCK_ENTITIES.register("ender_furnace",
            () -> BlockEntityType.Builder.of(EnderFurnaceBlockEntity::new, ENDER_FURNACE.get()).build(null));
    public static final Supplier<MenuType<EnderFurnaceMenu>> ENDER_FURNACE_MENU = MENUS.register("ender_furnace",
            () -> new MenuType<>(EnderFurnaceMenu::new, FeatureFlags.VANILLA_SET));
    public static final Supplier<RecipeType<EnderFurnaceRecipe>> ENDER_FURNACE_RECIPE = RECIPE_TYPES.register("ender_furnace",
            () -> RecipeType.simple(GanysCollection.id("ender_furnace")));
    public static final Supplier<RecipeSerializer<EnderFurnaceRecipe>> ENDER_FURNACE_SERIALIZER = RECIPE_SERIALIZERS.register("ender_furnace",
            () -> EnderFurnaceRecipe.SERIALIZER);
    // Gany's Nether magmatic centrifuge recipes
    public static final Supplier<RecipeType<dev.oculifelis.ganys.recipe.MagmaticCentrifugeRecipe>> MAGMATIC_CENTRIFUGE_RECIPE = RECIPE_TYPES.register(
            "magmatic_centrifuge", () -> RecipeType.simple(GanysCollection.id("magmatic_centrifuge")));
    public static final Supplier<RecipeSerializer<dev.oculifelis.ganys.recipe.MagmaticCentrifugeRecipe>> MAGMATIC_CENTRIFUGE_SERIALIZER = RECIPE_SERIALIZERS.register(
            "magmatic_centrifuge", () -> dev.oculifelis.ganys.recipe.MagmaticCentrifugeRecipe.SERIALIZER);

    // Gany's Surface village finder
    public static final DeferredItem<VillageFinderItem> VILLAGE_FINDER = ITEMS.registerItem("village_finder", VillageFinderItem::new);

    // Gany's Surface work tables
    public static final DeferredBlock<WorkTableBlock> WORK_TABLE = BLOCKS.registerBlock("work_table", p -> new WorkTableBlock(p, false),
            Properties.of().mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD).ignitedByLava());
    public static final DeferredItem<BlockItem> WORK_TABLE_ITEM = ITEMS.registerSimpleBlockItem(WORK_TABLE);
    public static final DeferredBlock<WorkTableBlock> DUAL_WORK_TABLE = BLOCKS.registerBlock("dual_work_table", p -> new WorkTableBlock(p, true),
            Properties.of().mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD).ignitedByLava());
    public static final DeferredItem<BlockItem> DUAL_WORK_TABLE_ITEM = ITEMS.registerSimpleBlockItem(DUAL_WORK_TABLE);
    public static final Supplier<BlockEntityType<WorkTableBlockEntity>> WORK_TABLE_ENTITY = BLOCK_ENTITIES.register("work_table",
            () -> BlockEntityType.Builder.of(WorkTableBlockEntity::new, WORK_TABLE.get(), DUAL_WORK_TABLE.get()).build(null));
    public static final DeferredItem<PortableDualWorkTableItem> PORTABLE_DUAL_WORK_TABLE = ITEMS.registerItem("portable_dual_work_table",
            PortableDualWorkTableItem::new, new Item.Properties().stacksTo(1));
    public static final Supplier<MenuType<WorkTableMenu>> WORK_TABLE_MENU = MENUS.register("work_table",
            () -> new MenuType<>((id, inv) -> new WorkTableMenu(id, inv, 1), FeatureFlags.VANILLA_SET));
    public static final Supplier<MenuType<WorkTableMenu>> DUAL_WORK_TABLE_MENU = MENUS.register("dual_work_table",
            () -> new MenuType<>((id, inv) -> new WorkTableMenu(id, inv, 2), FeatureFlags.VANILLA_SET));
    public static final Supplier<MenuType<WorkTableMenu>> PORTABLE_DUAL_WORK_TABLE_MENU = MENUS.register("portable_dual_work_table",
            () -> IMenuTypeExtension.create((id, inv, buf) -> WorkTableMenu.portable(id, inv, buf.readVarInt())));

    // Gany's Surface rain detector and fertilised soil
    public static final DeferredBlock<RainDetectorBlock> RAIN_DETECTOR = BLOCKS.registerBlock("rain_detector", RainDetectorBlock::new,
            Properties.of().mapColor(MapColor.WOOD).strength(0.2F).sound(SoundType.WOOD).ignitedByLava());
    public static final DeferredItem<BlockItem> RAIN_DETECTOR_ITEM = ITEMS.registerSimpleBlockItem(RAIN_DETECTOR);
    public static final DeferredBlock<FertilisedSoilBlock> FERTILISED_SOIL = BLOCKS.registerBlock("fertilised_soil", FertilisedSoilBlock::new,
            Properties.of().mapColor(MapColor.DIRT).strength(0.6F).sound(SoundType.GRAVEL).randomTicks());
    public static final DeferredItem<BlockItem> FERTILISED_SOIL_ITEM = ITEMS.registerSimpleBlockItem(FERTILISED_SOIL);

    // Gany's Nether lava cells
    public static final DeferredBlock<DenseLavaCellBlock> DENSE_LAVA_CELL = BLOCKS.registerBlock("dense_lava_cell", DenseLavaCellBlock::new,
            Properties.of().mapColor(MapColor.METAL).strength(5.0F).requiresCorrectToolForDrops().lightLevel(s -> 15)
                    .randomTicks().sound(SoundType.METAL).pushReaction(PushReaction.NORMAL));
    public static final DeferredItem<BlockItem> DENSE_LAVA_CELL_ITEM = ITEMS.registerSimpleBlockItem(DENSE_LAVA_CELL);
    public static final DeferredBlock<FocusedLavaCellBlock> FOCUSED_LAVA_CELL = BLOCKS.registerBlock("focused_lava_cell", FocusedLavaCellBlock::new,
            Properties.of().mapColor(MapColor.METAL).strength(2.0F).requiresCorrectToolForDrops().lightLevel(s -> 15)
                    .sound(SoundType.METAL));
    public static final DeferredItem<BlockItem> FOCUSED_LAVA_CELL_ITEM = ITEMS.registerSimpleBlockItem(FOCUSED_LAVA_CELL);

    private GanysWorks() {
    }
}
