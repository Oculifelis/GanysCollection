package dev.oculifelis.ganys.client;

import dev.oculifelis.ganys.GanysItems;
import dev.oculifelis.ganys.GanysSurface;
import dev.oculifelis.ganys.item.EndiumBowItem;
import dev.oculifelis.ganys.block.ColouredRedstoneWireBlock;
import java.util.List;
import net.minecraft.client.renderer.entity.TntRenderer;
import java.util.Set;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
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
        modBus.addListener(GanysClient::tints);
        modBus.addListener(GanysClient::renderers);
        modBus.addListener(GanysClient::specials);
        modBus.addListener(GanysClient::blockModels);
        NeoForge.EVENT_BUS.addListener(GanysClient::fov);
    }

    private static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(GanysSurface.SOUL_CHEST_ENTITY.get(), SoulChestRenderer::new);
        event.registerBlockEntityRenderer(GanysSurface.ANCHORED_ENDER_CHEST_ENTITY.get(), AnchoredEnderChestRenderer::new);
        event.registerBlockEntityRenderer(GanysSurface.HORSE_ARMOUR_STAND_ENTITY.get(), HorseArmourStandRenderer::new);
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

    /** Leaf walls take the tint of the leaf they are made from; coloured dust takes its dye colour, dimmed by power. */
    private static void tints(RegisterColorHandlersEvent.BlockTintSources event) {
        GanysSurface.LEAF_WALLS.forEach((leaf, wall) ->
                event.register(event.getBlockColors().getTintSources(leaf.defaultBlockState()), wall.get()));
        GanysSurface.COLOURED_WIRES.values().forEach(wire -> event.register(List.of(new BlockTintSource() {
            @Override
            public int color(BlockState state) {
                return ((ColouredRedstoneWireBlock) state.getBlock()).colourForPower(state.getValue(RedStoneWireBlock.POWER));
            }

            @Override
            public Set<Property<?>> relevantProperties() {
                return Set.of(RedStoneWireBlock.POWER);
            }
        }), wire.get()));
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

    private GanysClient() {
    }
}
