package dev.oculifelis.ganys.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.entity.LightningBall;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

/** Draws the lightning ball as a bright camera-facing sprite. */
public class LightningBallRenderer extends EntityRenderer<LightningBall> {
    private static final ResourceLocation TEXTURE = GanysCollection.id("textures/entity/lightning_ball.png");
    private static final RenderType RENDER_TYPE = RenderType.entityCutout(TEXTURE);

    public LightningBallRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected int getBlockLightLevel(LightningBall entity, BlockPos pos) {
        return 15;
    }

    @Override
    public void render(LightningBall ball, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.scale(0.75F, 0.75F, 0.75F);
        pose.mulPose(entityRenderDispatcher.cameraOrientation());
        PoseStack.Pose p = pose.last();
        VertexConsumer buffer = buffers.getBuffer(RENDER_TYPE);
        vertex(buffer, p, light, 0.0F, 0, 0, 1);
        vertex(buffer, p, light, 1.0F, 0, 1, 1);
        vertex(buffer, p, light, 1.0F, 1, 1, 0);
        vertex(buffer, p, light, 0.0F, 1, 0, 0);
        pose.popPose();
        super.render(ball, yaw, partialTick, pose, buffers, light);
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, int light, float x, int y, int u, int v) {
        buffer.vertex(pose.pose(), x - 0.5F, y - 0.25F, 0.0F).color(255, 255, 255, 255).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(light).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(LightningBall ball) {
        return TEXTURE;
    }
}
