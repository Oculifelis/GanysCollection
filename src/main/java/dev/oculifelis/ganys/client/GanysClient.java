package dev.oculifelis.ganys.client;

import dev.oculifelis.ganys.GanysItems;
import dev.oculifelis.ganys.GanysSurface;
import dev.oculifelis.ganys.item.EndiumBowItem;
import net.minecraft.client.renderer.entity.TntRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;
import net.neoforged.neoforge.client.event.RegisterBlockModelsEvent;
import net.minecraft.client.renderer.block.BuiltInBlockModels;
import net.minecraft.client.renderer.special.ChestSpecialRenderer;
import net.minecraft.client.renderer.entity.MinecartRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.model.geom.ModelLayers;
import dev.oculifelis.ganys.GanysCollection;
import net.neoforged.neoforge.common.NeoForge;

public final class GanysClient {
    public static void init(IEventBus modBus) {
        modBus.addListener(ConnectedGlassModel::register);
        MoltenFluidsClient.init(modBus);
        modBus.addListener(GanysClient::tints);
        modBus.addListener(GanysClient::renderers);
        modBus.addListener(GanysClient::specials);
        modBus.addListener(GanysClient::blockModels);
        modBus.addListener(GanysClient::screens);
        modBus.addListener(TimeManipulatorRenderer::registerModels);
        modBus.addListener(EmulatorModel::wrap);
        modBus.addListener(EmulatorModel::tints);
        NeoForge.EVENT_BUS.addListener(GanysClient::fov);
    }

    private static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(GanysSurface.SOUL_CHEST_ENTITY.get(), SoulChestRenderer::new);
        event.registerBlockEntityRenderer(GanysSurface.ANCHORED_ENDER_CHEST_ENTITY.get(), AnchoredEnderChestRenderer::new);
        event.registerBlockEntityRenderer(GanysSurface.HORSE_ARMOUR_STAND_ENTITY.get(), HorseArmourStandRenderer::new);
        event.registerBlockEntityRenderer(GanysSurface.ITEM_DISPLAY_ENTITY.get(), ItemDisplayRenderer::new);
        event.registerBlockEntityRenderer(GanysSurface.CHEST_PROPELLANT_ENTITY.get(), ChestPropellantRenderer::new);
        event.registerBlockEntityRenderer(dev.oculifelis.ganys.GanysMachines.TIME_MANIPULATOR_ENTITY.get(), TimeManipulatorRenderer::new);
        event.registerEntityRenderer(GanysSurface.ANCHORED_ENDER_CHEST_MINECART.get(),
                context -> new MinecartRenderer(context, ModelLayers.CHEST_MINECART));
        event.registerEntityRenderer(GanysSurface.SOUL_TNT_ENTITY.get(), TntRenderer::new);
        event.registerEntityRenderer(GanysSurface.BLAZE_GOLEM.get(), BlazeGolemRenderer::new);
        event.registerEntityRenderer(GanysSurface.LIGHTNING_BALL.get(), LightningBallRenderer::new);
        event.registerEntityRenderer(GanysSurface.THROWN_POOP.get(), ThrownItemRenderer::new);
    }

    /** The anchored ender chest gets the vanilla ender chest's built-in model, so it also shows when carried by a minecart. */
    private static void blockModels(RegisterBlockModelsEvent event) {
        event.register(BuiltInBlockModels.createSingletonChest(ChestSpecialRenderer.ENDER_CHEST), GanysSurface.ANCHORED_ENDER_CHEST.get());
    }

    private static void specials(RegisterSpecialModelRendererEvent event) {
        event.register(GanysCollection.id("horse_armour_stand"), HorseArmourStandRenderer.Item.Unbaked.MAP_CODEC);
    }

    /** Leaf walls take the tint of the leaf they are made from. */
    private static void tints(RegisterColorHandlersEvent.BlockTintSources event) {
        GanysSurface.LEAF_WALLS.forEach((leaf, wall) ->
                event.register(event.getBlockColors().getTintSources(leaf.defaultBlockState()), wall.get()));
        event.register(event.getBlockColors().getTintSources(net.minecraft.world.level.block.Blocks.WATER.defaultBlockState()),
                dev.oculifelis.ganys.GanysEnd.INFINITE_WATER_SOURCE.get());
    }

    /** Endium leggings keep sprinting from widening the view; drawing an endium bow zooms in. */
    private static void fov(ComputeFovModifierEvent event) {
        Player player = event.getPlayer();
        float fov = event.getNewFovModifier();
        if (player.getItemBySlot(EquipmentSlot.LEGS).is(GanysItems.ENDIUM_LEGGINGS.get())) fov = Math.min(fov, 1.0F);
        ItemStack using = player.getUseItem();
        if (player.isUsingItem() && using.getItem() instanceof EndiumBowItem) {
            float f = Math.min(player.getTicksUsingItem() / 20.0F, 1.0F);
            fov *= 1.0F - f * f * 0.15F;
        }
        event.setNewFovModifier(fov);
    }

    private static void screens(net.neoforged.neoforge.client.event.RegisterMenuScreensEvent event) {
        event.register(dev.oculifelis.ganys.GanysWorks.ENDER_FURNACE_MENU.get(), EnderFurnaceScreen::new);
        event.register(dev.oculifelis.ganys.GanysMachines.ORGANIC_MATTER_COMPRESSOR_MENU.get(), OrganicMatterCompressorScreen::new);
        event.register(dev.oculifelis.ganys.GanysMachines.GEARALYSER_MENU.get(), GearalyserScreen::new);
        event.register(dev.oculifelis.ganys.GanysMachines.VOLCANIC_FURNACE_MENU.get(), VolcanicFurnaceScreen::new);
        event.register(dev.oculifelis.ganys.GanysMachines.THERMAL_SMELTER_MENU.get(), ThermalSmelterScreen::new);
        event.register(dev.oculifelis.ganys.GanysMachines.MAGMATIC_CENTRIFUGE_MENU.get(), MagmaticCentrifugeScreen::new);
        event.register(dev.oculifelis.ganys.GanysMachines.MARKET_MENU.get(), MarketScreen::new);
        event.register(dev.oculifelis.ganys.GanysEnd.FILTERING_HOPPER_MENU.get(), FilteringHopperScreen::new);
        event.register(dev.oculifelis.ganys.GanysEnd.ADVANCED_FILTERING_HOPPER_MENU.get(), FilteringHopperScreen::new);
        event.register(dev.oculifelis.ganys.GanysWorks.WORK_TABLE_MENU.get(), WorkTableScreen::new);
        event.register(dev.oculifelis.ganys.GanysWorks.DUAL_WORK_TABLE_MENU.get(), WorkTableScreen::new);
        event.register(dev.oculifelis.ganys.GanysWorks.PORTABLE_DUAL_WORK_TABLE_MENU.get(), WorkTableScreen::new);
    }

    private GanysClient() {
    }
}
