package dev.oculifelis.ganys.client;

import dev.oculifelis.ganys.GanysItems;
import dev.oculifelis.ganys.GanysSurface;
import dev.oculifelis.ganys.item.EndiumBowItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.client.event.ComputeFovModifierEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraft.client.renderer.entity.MinecartRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraftforge.common.MinecraftForge;

public final class GanysClient {
    public static void init(IEventBus modBus) {
        modBus.addListener(ConnectedGlassModel::register);
        modBus.addListener(GanysClient::blockTints);
        modBus.addListener(GanysClient::itemTints);
        modBus.addListener(GanysClient::renderers);
        MinecraftForge.EVENT_BUS.addListener(GanysClient::fov);
    }

    private static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(GanysSurface.SOUL_CHEST_ENTITY.get(), SoulChestRenderer::new);
        event.registerBlockEntityRenderer(GanysSurface.ANCHORED_ENDER_CHEST_ENTITY.get(), AnchoredEnderChestRenderer::new);
        event.registerBlockEntityRenderer(GanysSurface.HORSE_ARMOUR_STAND_ENTITY.get(), HorseArmourStandRenderer::new);
        event.registerEntityRenderer(GanysSurface.ANCHORED_ENDER_CHEST_MINECART.get(),
                context -> new MinecartRenderer(context, ModelLayers.CHEST_MINECART));
        event.registerEntityRenderer(GanysSurface.SOUL_TNT_ENTITY.get(), SoulTntRenderer::new);
        event.registerEntityRenderer(GanysSurface.BLAZE_GOLEM.get(), BlazeGolemRenderer::new);
        event.registerEntityRenderer(GanysSurface.LIGHTNING_BALL.get(), LightningBallRenderer::new);
        event.registerEntityRenderer(GanysSurface.THROWN_POOP.get(), ThrownItemRenderer::new);
    }

    /** Leaf walls take the tint of the leaf they are made from. */
    private static void blockTints(RegisterColorHandlersEvent.Block event) {
        GanysSurface.LEAF_WALLS.forEach((leaf, wall) -> event.register(
                (state, level, pos, index) -> event.getBlockColors().getColor(leaf.defaultBlockState(), level, pos, index), wall.get()));
    }

    private static void itemTints(RegisterColorHandlersEvent.Item event) {
        GanysSurface.LEAF_WALLS.forEach((leaf, wall) -> event.register(
                (stack, index) -> event.getItemColors().getColor(new ItemStack(leaf), index), wall.get()));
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
