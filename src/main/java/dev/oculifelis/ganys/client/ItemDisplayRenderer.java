package dev.oculifelis.ganys.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.oculifelis.ganys.block.ItemDisplayBlockEntity;
import dev.oculifelis.ganys.item.StorageCaseItem;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Spins the shown item slowly in the middle of the case. */
public class ItemDisplayRenderer implements BlockEntityRenderer<ItemDisplayBlockEntity, ItemDisplayRenderer.State> {
    private final ItemModelResolver itemModelResolver;

    public ItemDisplayRenderer(BlockEntityRendererProvider.Context context) {
        itemModelResolver = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ItemDisplayBlockEntity display, State state, float partialTicks, Vec3 camera,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(display, state, partialTicks, camera, crumbling);
        ItemStack stack = display.getItem();
        itemModelResolver.updateForTopItem(state.item, stack, ItemDisplayContext.FIXED, display.getLevel(), null,
                (int) display.getBlockPos().asLong());
        state.scale = stack.getItem() instanceof BlockItem || stack.getItem() instanceof StorageCaseItem ? 1.25F : 1.5F;
        long time = display.getLevel() == null ? 0 : display.getLevel().getGameTime();
        state.angle = ((time % 3600L) + partialTicks) * 2.2F;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.item.isEmpty()) return;
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(state.angle));
        pose.scale(state.scale * 0.5F, state.scale * 0.5F, state.scale * 0.5F);
        state.item.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }

    public static class State extends BlockEntityRenderState {
        final ItemStackRenderState item = new ItemStackRenderState();
        float scale = 1.0F;
        float angle;
    }
}
