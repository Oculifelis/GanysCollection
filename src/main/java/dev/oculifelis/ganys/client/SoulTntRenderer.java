package dev.oculifelis.ganys.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.oculifelis.ganys.entity.SoulPrimedTnt;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.TntMinecartRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;

/** Vanilla's primed TNT look, drawing the soul TNT block the entity carries. */
public class SoulTntRenderer extends EntityRenderer<SoulPrimedTnt> {
    private final BlockRenderDispatcher blockRenderer;

    public SoulTntRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        shadowRadius = 0.5F;
        blockRenderer = ctx.getBlockRenderDispatcher();
    }

    @Override
    public void render(SoulPrimedTnt tnt, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffer, int light) {
        pose.pushPose();
        pose.translate(0.0F, 0.5F, 0.0F);
        int fuse = tnt.getFuse();
        if (fuse - partialTicks + 1.0F < 10.0F) {
            float f = Mth.clamp(1.0F - (fuse - partialTicks + 1.0F) / 10.0F, 0.0F, 1.0F);
            f *= f;
            f *= f;
            float s = 1.0F + f * 0.3F;
            pose.scale(s, s, s);
        }
        pose.mulPose(Axis.YP.rotationDegrees(-90.0F));
        pose.translate(-0.5F, -0.5F, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(90.0F));
        TntMinecartRenderer.renderWhiteSolidBlock(blockRenderer, tnt.getBlockState(), pose, buffer, light, fuse / 5 % 2 == 0);
        pose.popPose();
        super.render(tnt, yaw, partialTicks, pose, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(SoulPrimedTnt tnt) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
