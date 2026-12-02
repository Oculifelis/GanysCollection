package dev.oculifelis.ganys.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.oculifelis.ganys.block.ChestPropellantBlock;
import dev.oculifelis.ganys.block.ChestPropellantBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The top propellant of a pillar shows the block it reaches on its four sides. */
public class ChestPropellantRenderer implements BlockEntityRenderer<ChestPropellantBlockEntity, ChestPropellantRenderer.State> {
    private final ItemModelResolver itemModelResolver;

    public ChestPropellantRenderer(BlockEntityRendererProvider.Context context) {
        itemModelResolver = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ChestPropellantBlockEntity be, State state, float partialTicks, Vec3 camera,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, camera, crumbling);
        Level level = be.getLevel();
        ItemStack shown = ItemStack.EMPTY;
        if (level != null && !(level.getBlockState(be.getBlockPos().above()).getBlock() instanceof ChestPropellantBlock)) {
            BlockPos target = ChestPropellantBlock.target(level, be.getBlockPos());
            if (target != null) shown = new ItemStack(level.getBlockState(target).getBlock());
        }
        itemModelResolver.updateForTopItem(state.item, shown, ItemDisplayContext.FIXED, level, null, (int) be.getBlockPos().asLong());
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.item.isEmpty()) return;
        for (int side = 0; side < 4; side++) {
            pose.pushPose();
            pose.translate(0.5F, 0.5F, 0.5F);
            pose.mulPose(Axis.YP.rotationDegrees(90.0F * side));
            pose.translate(0.0F, 0.0F, 0.445F);
            pose.scale(0.5F, 0.5F, 0.02F);
            state.item.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
    }

    public static class State extends BlockEntityRenderState {
        final ItemStackRenderState item = new ItemStackRenderState();
    }
}
