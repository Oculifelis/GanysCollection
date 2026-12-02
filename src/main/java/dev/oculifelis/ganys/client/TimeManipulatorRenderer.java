package dev.oculifelis.ganys.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.block.TimeManipulatorBlock;
import dev.oculifelis.ganys.block.TimeManipulatorBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.event.ModelEvent;

/**
 * Draws the clock hands on a 24-hour dial: midnight (the moon) at the top, noon (the sun) at the bottom. The hands are plain
 * block models, so resource packs can change them.
 */
public class TimeManipulatorRenderer implements BlockEntityRenderer<TimeManipulatorBlockEntity> {
    public static final ModelResourceLocation HOUR_HAND = ModelResourceLocation.standalone(GanysCollection.id("block/time_clock_hand_hour"));
    public static final ModelResourceLocation MINUTE_HAND = ModelResourceLocation.standalone(GanysCollection.id("block/time_clock_hand_minute"));
    /** Dial centre in pixels of the upper half, on the north face. */
    private static final float PIVOT_X = 8.0F / 16.0F, PIVOT_Y = 9.5F / 16.0F, PIVOT_Z = 3.5F / 16.0F;

    public TimeManipulatorRenderer(BlockEntityRendererProvider.Context context) {
    }

    public static void registerModels(ModelEvent.RegisterAdditional event) {
        event.register(HOUR_HAND);
        event.register(MINUTE_HAND);
    }

    @Override
    public void render(TimeManipulatorBlockEntity be, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Level level = be.getLevel();
        long time = level == null ? 0L : level.getDayTime();
        Direction facing = be.getBlockState().hasProperty(TimeManipulatorBlock.FACING) ? be.getBlockState().getValue(TimeManipulatorBlock.FACING) : Direction.NORTH;
        int upperLight = level == null ? light : LevelRenderer.getLightColor(level, be.getBlockPos().above());
        var models = Minecraft.getInstance().getModelManager();
        pose.pushPose();
        // the block model faces north at y 0; the blockstate turns it like this for the other facings
        pose.translate(0.5F, 0.0F, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(-facing.toYRot() + 180.0F));
        pose.translate(-0.5F, 1.0F, -0.5F);
        hand(pose, buffers, models.getModel(HOUR_HAND), TimeManipulatorBlockEntity.hourAngle(time), upperLight);
        hand(pose, buffers, models.getModel(MINUTE_HAND), TimeManipulatorBlockEntity.minuteAngle(time), upperLight);
        pose.popPose();
    }

    /** The hand models point up at rest; a positive turn about +z is clockwise seen from the north face. */
    private static void hand(PoseStack pose, MultiBufferSource buffers, BakedModel model, float angle, int light) {
        if (model == null || model == Minecraft.getInstance().getModelManager().getMissingModel()) return;
        pose.pushPose();
        pose.translate(PIVOT_X, PIVOT_Y, PIVOT_Z);
        pose.mulPose(Axis.ZP.rotationDegrees(angle));
        pose.translate(-PIVOT_X, -PIVOT_Y, -PIVOT_Z);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(pose.last(), buffers.getBuffer(Sheets.cutoutBlockSheet()),
                null, model, 1.0F, 1.0F, 1.0F, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
