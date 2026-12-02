package dev.oculifelis.ganys.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.block.TimeManipulatorBlock;
import dev.oculifelis.ganys.block.TimeManipulatorBlockEntity;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import org.jspecify.annotations.Nullable;

/**
 * Draws the clock hands on a 24-hour dial: midnight (the moon) at the top, noon (the sun) at the bottom. The hands are plain
 * block models, so resource packs can change them.
 */
public class TimeManipulatorRenderer implements BlockEntityRenderer<TimeManipulatorBlockEntity, TimeManipulatorRenderer.State> {
    private static final RenderType HAND_TYPE = RenderTypes.entityCutoutCull(TextureAtlas.LOCATION_BLOCKS);
    public static final StandaloneModelKey<BlockStateModelPart> HOUR_HAND = new StandaloneModelKey<>(() -> "ganyscollection:time_clock_hand_hour");
    public static final StandaloneModelKey<BlockStateModelPart> MINUTE_HAND = new StandaloneModelKey<>(() -> "ganyscollection:time_clock_hand_minute");
    private static final int[] NO_TINT = new int[0];
    /** Dial centre in pixels of the upper half, on the north face. */
    private static final float PIVOT_X = 8.0F / 16.0F, PIVOT_Y = 9.5F / 16.0F, PIVOT_Z = 3.5F / 16.0F;

    public TimeManipulatorRenderer(BlockEntityRendererProvider.Context context) {
    }

    public static void registerModels(ModelEvent.RegisterStandalone event) {
        event.register(HOUR_HAND, SimpleUnbakedStandaloneModel.simpleModelWrapper(GanysCollection.id("block/time_clock_hand_hour")));
        event.register(MINUTE_HAND, SimpleUnbakedStandaloneModel.simpleModelWrapper(GanysCollection.id("block/time_clock_hand_minute")));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(TimeManipulatorBlockEntity be, State state, float partialTicks, Vec3 camera,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, camera, crumbling);
        Level level = be.getLevel();
        long time = level == null ? 0L : level.getOverworldClockTime();
        state.hour = TimeManipulatorBlockEntity.hourAngle(time);
        state.minute = TimeManipulatorBlockEntity.minuteAngle(time);
        state.facing = be.getBlockState().hasProperty(TimeManipulatorBlock.FACING) ? be.getBlockState().getValue(TimeManipulatorBlock.FACING) : Direction.NORTH;
        state.upperLight = level == null ? state.lightCoords : net.minecraft.util.LightCoordsUtil.getLightCoords(level, be.getBlockPos().above());
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        var models = Minecraft.getInstance().getModelManager();
        BlockStateModelPart hour = models.getStandaloneModel(HOUR_HAND);
        BlockStateModelPart minute = models.getStandaloneModel(MINUTE_HAND);
        pose.pushPose();
        // the block model faces north at y 0; the blockstate turns it like this for the other facings
        pose.translate(0.5F, 0.0F, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(-state.facing.toYRot() + 180.0F));
        pose.translate(-0.5F, 1.0F, -0.5F);
        hand(pose, collector, hour, state.hour, state.upperLight);
        hand(pose, collector, minute, state.minute, state.upperLight);
        pose.popPose();
    }

    /** The hand models point up at rest; a positive turn about +z is clockwise seen from the north face. */
    private static void hand(PoseStack pose, SubmitNodeCollector collector, @Nullable BlockStateModelPart part, float angle, int light) {
        if (part == null) return;
        pose.pushPose();
        pose.translate(PIVOT_X, PIVOT_Y, PIVOT_Z);
        pose.mulPose(Axis.ZP.rotationDegrees(angle));
        pose.translate(-PIVOT_X, -PIVOT_Y, -PIVOT_Z);
        collector.submitBlockModel(pose, HAND_TYPE, List.of(part), NO_TINT, light, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }

    public static class State extends BlockEntityRenderState {
        float hour;
        float minute;
        Direction facing = Direction.NORTH;
        int upperLight;
    }
}
