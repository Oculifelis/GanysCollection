package dev.oculifelis.ganys;

import net.minecraft.world.item.Item;
import dev.oculifelis.ganys.block.EmulatorBlock;
import dev.oculifelis.ganys.block.EnderTogglerAirBlock;
import dev.oculifelis.ganys.block.EnderTogglerBlock;
import dev.oculifelis.ganys.block.FilteringHopperBlock;
import dev.oculifelis.ganys.block.FilteringHopperBlockEntity;
import dev.oculifelis.ganys.block.InfiniteWaterHandler;
import dev.oculifelis.ganys.block.InfiniteWaterSourceBlock;
import dev.oculifelis.ganys.block.InfiniteWaterSourceBlockEntity;
import dev.oculifelis.ganys.block.InventoryBinderBlock;
import dev.oculifelis.ganys.block.InventoryBinderBlockEntity;
import dev.oculifelis.ganys.block.ShifterBlock;
import dev.oculifelis.ganys.block.ShifterBlockEntity;
import dev.oculifelis.ganys.item.EnderTagItem;
import dev.oculifelis.ganys.menu.FilteringHopperMenu;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

/** Gany's End blocks: filtering and speedy hoppers, shifters and the ender tag, the ender toggler, the infinite water source, the emulator and the inventory binder. */
public final class GanysEnd {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(GanysCollection.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(GanysCollection.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, GanysCollection.MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, GanysCollection.MOD_ID);

    // Filtering and speedy hoppers
    public static final List<DeferredBlock<FilteringHopperBlock>> HOPPERS = new ArrayList<>();
    public static final DeferredBlock<FilteringHopperBlock> BASIC_FILTERING_HOPPER = hopper("basic_filtering_hopper", FilteringHopperBlock.Kind.BASIC);
    public static final DeferredBlock<FilteringHopperBlock> EXCLUSIVE_FILTERING_HOPPER = hopper("exclusive_filtering_hopper", FilteringHopperBlock.Kind.EXCLUSIVE);
    public static final DeferredBlock<FilteringHopperBlock> SPEEDY_HOPPER = hopper("speedy_hopper", FilteringHopperBlock.Kind.SPEEDY);
    public static final DeferredBlock<FilteringHopperBlock> SPEEDY_BASIC_FILTERING_HOPPER = hopper("speedy_basic_filtering_hopper", FilteringHopperBlock.Kind.SPEEDY_BASIC);
    public static final DeferredBlock<FilteringHopperBlock> SPEEDY_EXCLUSIVE_FILTERING_HOPPER = hopper("speedy_exclusive_filtering_hopper", FilteringHopperBlock.Kind.SPEEDY_EXCLUSIVE);
    public static final DeferredBlock<FilteringHopperBlock> ADVANCED_FILTERING_HOPPER = hopper("advanced_filtering_hopper", FilteringHopperBlock.Kind.ADVANCED);
    public static final DeferredBlock<FilteringHopperBlock> ADVANCED_EXCLUSIVE_FILTERING_HOPPER = hopper("advanced_exclusive_filtering_hopper", FilteringHopperBlock.Kind.ADVANCED_EXCLUSIVE);
    public static final DeferredBlock<FilteringHopperBlock> CREATIVE_SPEEDY_HOPPER = hopper("creative_speedy_hopper", FilteringHopperBlock.Kind.CREATIVE);
    public static final Supplier<BlockEntityType<FilteringHopperBlockEntity>> FILTERING_HOPPER_ENTITY = BLOCK_ENTITIES.register("filtering_hopper",
            () -> BlockEntityType.Builder.of(FilteringHopperBlockEntity::new, HOPPERS.stream().map(DeferredBlock::get).toArray(FilteringHopperBlock[]::new)).build(null));
    public static final Supplier<MenuType<FilteringHopperMenu>> FILTERING_HOPPER_MENU = MENUS.register("filtering_hopper",
            () -> new MenuType<>(FilteringHopperMenu::basic, FeatureFlags.VANILLA_SET));
    public static final Supplier<MenuType<FilteringHopperMenu>> ADVANCED_FILTERING_HOPPER_MENU = MENUS.register("advanced_filtering_hopper",
            () -> new MenuType<>(FilteringHopperMenu::advanced, FeatureFlags.VANILLA_SET));

    // Block and entity shifters with the ender tag that aims them
    public static final DeferredItem<EnderTagItem> ENDER_TAG = ITEMS.registerItem("ender_tag", EnderTagItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredBlock<ShifterBlock> BLOCK_SHIFTER = BLOCKS.registerBlock("block_shifter", p -> new ShifterBlock(false, p),
            Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(1.5F, 10.0F).requiresCorrectToolForDrops().sound(SoundType.METAL));
    public static final DeferredBlock<ShifterBlock> ENTITY_SHIFTER = BLOCKS.registerBlock("entity_shifter", p -> new ShifterBlock(true, p),
            Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(1.5F, 10.0F).requiresCorrectToolForDrops().sound(SoundType.METAL));
    public static final DeferredItem<BlockItem> BLOCK_SHIFTER_ITEM = ITEMS.registerSimpleBlockItem(BLOCK_SHIFTER);
    public static final DeferredItem<BlockItem> ENTITY_SHIFTER_ITEM = ITEMS.registerSimpleBlockItem(ENTITY_SHIFTER);
    public static final Supplier<BlockEntityType<ShifterBlockEntity>> SHIFTER_ENTITY = BLOCK_ENTITIES.register("shifter",
            () -> BlockEntityType.Builder.of(ShifterBlockEntity::new, BLOCK_SHIFTER.get(), ENTITY_SHIFTER.get()).build(null));

    // Ender toggler
    public static final DeferredBlock<EnderTogglerBlock> ENDER_TOGGLER = BLOCKS.registerBlock("ender_toggler", EnderTogglerBlock::new,
            Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(1.5F, 10.0F).requiresCorrectToolForDrops().sound(SoundType.METAL));
    public static final DeferredItem<BlockItem> ENDER_TOGGLER_ITEM = ITEMS.registerSimpleBlockItem(ENDER_TOGGLER);
    public static final DeferredBlock<EnderTogglerAirBlock> ENDER_TOGGLER_AIR = BLOCKS.registerBlock("ender_toggler_air", EnderTogglerAirBlock::new,
            Properties.of().mapColor(MapColor.NONE).strength(-1.0F, 3600000.0F).noLootTable().noOcclusion().noCollission()
                    .pushReaction(PushReaction.BLOCK).isValidSpawn((s, l, p, e) -> false));

    // Infinite water source
    public static final DeferredBlock<InfiniteWaterSourceBlock> INFINITE_WATER_SOURCE = BLOCKS.registerBlock("infinite_water_source", InfiniteWaterSourceBlock::new,
            Properties.of().mapColor(MapColor.WATER).strength(3.5F).requiresCorrectToolForDrops().sound(SoundType.STONE).noOcclusion());
    public static final DeferredItem<BlockItem> INFINITE_WATER_SOURCE_ITEM = ITEMS.registerSimpleBlockItem(INFINITE_WATER_SOURCE, new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final Supplier<BlockEntityType<InfiniteWaterSourceBlockEntity>> INFINITE_WATER_SOURCE_ENTITY = BLOCK_ENTITIES.register("infinite_water_source",
            () -> BlockEntityType.Builder.of(InfiniteWaterSourceBlockEntity::new, INFINITE_WATER_SOURCE.get()).build(null));

    // Emulator
    public static final DeferredBlock<EmulatorBlock> EMULATOR = BLOCKS.registerBlock("emulator", EmulatorBlock::new,
            Properties.of().mapColor(MapColor.NONE).strength(0.3F).sound(SoundType.GLASS).noOcclusion().noCollission()
                    .isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false).isValidSpawn((s, l, p, e) -> false));
    public static final DeferredItem<BlockItem> EMULATOR_ITEM = ITEMS.registerSimpleBlockItem(EMULATOR);

    // Inventory binder
    public static final DeferredBlock<InventoryBinderBlock> INVENTORY_BINDER = BLOCKS.registerBlock("inventory_binder", InventoryBinderBlock::new,
            Properties.of().mapColor(MapColor.SAND).strength(10.0F).requiresCorrectToolForDrops().sound(SoundType.STONE).noOcclusion());
    public static final DeferredItem<BlockItem> INVENTORY_BINDER_ITEM = ITEMS.registerSimpleBlockItem(INVENTORY_BINDER, new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final Supplier<BlockEntityType<InventoryBinderBlockEntity>> INVENTORY_BINDER_ENTITY = BLOCK_ENTITIES.register("inventory_binder",
            () -> BlockEntityType.Builder.of(InventoryBinderBlockEntity::new, INVENTORY_BINDER.get()).build(null));

    private static DeferredBlock<FilteringHopperBlock> hopper(String name, FilteringHopperBlock.Kind kind) {
        DeferredBlock<FilteringHopperBlock> block = BLOCKS.registerBlock(name, p -> new FilteringHopperBlock(kind, p),
                Properties.of().mapColor(MapColor.STONE).strength(3.0F, 8.0F).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion());
        ITEMS.registerSimpleBlockItem(block, kind == FilteringHopperBlock.Kind.CREATIVE ? new Item.Properties().rarity(Rarity.EPIC) : new Item.Properties());
        HOPPERS.add(block);
        return block;
    }

    private static void capabilities(RegisterCapabilitiesEvent e) {
        e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, FILTERING_HOPPER_ENTITY.get(), (be, side) -> new InvWrapper(be));
        e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, INVENTORY_BINDER_ENTITY.get(), (be, side) -> be.inventory());
        e.registerBlockEntity(Capabilities.FluidHandler.BLOCK, INFINITE_WATER_SOURCE_ENTITY.get(), (be, side) -> InfiniteWaterHandler.INSTANCE);
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        MENUS.register(modBus);
        modBus.addListener(GanysEnd::capabilities);
    }

    private GanysEnd() {
    }
}
