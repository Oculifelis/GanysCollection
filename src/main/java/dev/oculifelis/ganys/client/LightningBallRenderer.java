package dev.oculifelis.ganys.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.entity.LightningBall;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

/** Draws the lightning ball as a bright camera-facing sprite. */
public class LightningBallRenderer extends EntityRenderer<LightningBall, EntityRenderState> {
    private static final Identifier TEXTURE = GanysCollection.id("textures/entity/lightning_ball.png");
    private static final RenderType RENDER_TYPE = RenderTypes.entityCutout(TEXTURE);

    public LightningBallRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected int getBlockLightLevel(LightningBall entity, BlockPos pos) {
        return 15;
    }

    @Override
    public void submit(EntityRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.scale(0.75F, 0.75F, 0.75F);
        pose.mulPose(camera.orientation);
        collector.submitCustomGeometry(pose, RENDER_TYPE, (p, buffer) -> {
            vertex(buffer, p, state.lightCoords, 0.0F, 0, 0, 1);
            vertex(buffer, p, state.lightCoords, 1.0F, 0, 1, 1);
            vertex(buffer, p, state.lightCoords, 1.0F, 1, 1, 0);
            vertex(buffer, p, state.lightCoords, 0.0F, 1, 0, 0);
        });
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, int light, float x, int y, int u, int v) {
        buffer.addVertex(pose, x - 0.5F, y - 0.25F, 0.0F).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }
}
