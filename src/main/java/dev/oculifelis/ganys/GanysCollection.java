package dev.oculifelis.ganys;

import dev.oculifelis.ganys.client.GanysClient;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.DispenserBlock;
import dev.oculifelis.ganys.item.BottomlessBucketItem;
import dev.oculifelis.ganys.item.InfiniteBucketItem;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(GanysCollection.MOD_ID)
public class GanysCollection {
    public static final String MOD_ID = "ganyscollection";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public GanysCollection(IEventBus modBus, net.neoforged.fml.ModContainer modContainer) {
        modContainer.registerConfig(net.neoforged.fml.config.ModConfig.Type.LOCAL, dev.oculifelis.ganys.config.GanysConfig.SPEC, "ganyscollection-common.toml");
        dev.oculifelis.ganys.config.FeatureCondition.CONDITIONS.register(modBus);
        dev.oculifelis.ganys.recipe.StorageCaseRecipe.SERIALIZERS.register(modBus);
        GanysBlocks.BLOCKS.register(modBus);
        GanysItems.ITEMS.register(modBus);
        GanysSurface.BLOCKS.register(modBus);
        GanysSurface.ITEMS.register(modBus);
        GanysSurface.BLOCK_ENTITIES.register(modBus);
        GanysSurface.ENTITIES.register(modBus);
        GanysWorks.BLOCKS.register(modBus);
        GanysWorks.ITEMS.register(modBus);
        GanysWorks.BLOCK_ENTITIES.register(modBus);
        GanysWorks.MENUS.register(modBus);
        GanysWorks.RECIPE_TYPES.register(modBus);
        GanysWorks.RECIPE_SERIALIZERS.register(modBus);
        GanysMachines.register(modBus);
        GanysEnd.register(modBus);
        GanysFluids.register(modBus);
        GanysItems.TABS.register(modBus);
        GanysComponents.COMPONENTS.register(modBus);
        GanysEvents.register(modBus);
        modBus.addListener(GanysCollection::setup);
        dev.oculifelis.ganys.test.GanysGameTests.register(modBus);
        dev.oculifelis.ganys.test.CompatLightGameTests.register(modBus);
        dev.oculifelis.ganys.test.CompatMetalGameTests.register(modBus);
        modBus.addListener(dev.oculifelis.ganys.compat.CompatPacks::add);
        if (net.neoforged.fml.ModList.get().isLoaded("thaumaturge"))
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(dev.oculifelis.ganys.compat.GolemShrubHarvest::onBreak);
        if (FMLEnvironment.getDist() == Dist.CLIENT) GanysClient.init(modBus);
    }

    private static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            DispenserBlock.registerBehavior(GanysItems.BOTTOMLESS_BUCKET.get(), BottomlessBucketItem.DISPENSE);
            DispenserBlock.registerBehavior(GanysItems.INFINITE_BUCKET.get(), InfiniteBucketItem.DISPENSE);
            DispenserBlock.registerBehavior(net.minecraft.world.item.Items.GHAST_TEAR, dev.oculifelis.ganys.block.WeepingPodBlock.DISPENSE);
            DispenserBlock.registerProjectileBehavior(GanysSurface.POOP.get());
            DispenserBlock.registerProjectileBehavior(GanysSurface.BAT_POOP.get());
            DispenserBlock.registerBehavior(GanysSurface.SCEPTRE_OF_FIRE_CHARGING.get(), dev.oculifelis.ganys.item.SceptreItem.DISPENSE);
            DispenserBlock.registerBehavior(GanysSurface.SCEPTRE_OF_LIGHTNING.get(), dev.oculifelis.ganys.item.SceptreItem.DISPENSE);
            DispenserBlock.registerBehavior(GanysSurface.SCEPTRE_OF_WITHERING.get(), dev.oculifelis.ganys.item.SceptreItem.DISPENSE);
            DispenserBlock.registerBehavior(GanysMachines.SKELETON_SPAWNER.get(), dev.oculifelis.ganys.item.SkeletonSpawnerItem.DISPENSE);
            DispenserBlock.registerBehavior(GanysMachines.WITHER_SKELETON_SPAWNER.get(), dev.oculifelis.ganys.item.SkeletonSpawnerItem.DISPENSE);
            DispenserBlock.registerBehavior(GanysMachines.INFUSED_GEM_NIGHT.get(), dev.oculifelis.ganys.block.TimeManipulatorBlock.DISPENSE);
            DispenserBlock.registerBehavior(GanysMachines.INFUSED_GEM_DAY.get(), dev.oculifelis.ganys.block.TimeManipulatorBlock.DISPENSE);
        });
    }
}
