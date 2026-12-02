package dev.oculifelis.ganys.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.oculifelis.ganys.block.ChestPropellantBlock;
import dev.oculifelis.ganys.block.ChestPropellantBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** The top propellant of a pillar shows the block it reaches on its four sides. */
public class ChestPropellantRenderer implements BlockEntityRenderer<ChestPropellantBlockEntity> {
    private final ItemRenderer itemRenderer;

    public ChestPropellantRenderer(BlockEntityRendererProvider.Context context) {
        itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(ChestPropellantBlockEntity be, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Level level = be.getLevel();
        if (level == null || level.getBlockState(be.getBlockPos().above()).getBlock() instanceof ChestPropellantBlock) return;
        BlockPos target = ChestPropellantBlock.target(level, be.getBlockPos());
        if (target == null) return;
        ItemStack shown = new ItemStack(level.getBlockState(target).getBlock());
        if (shown.isEmpty()) return;
        for (int side = 0; side < 4; side++) {
            pose.pushPose();
            pose.translate(0.5F, 0.5F, 0.5F);
            pose.mulPose(Axis.YP.rotationDegrees(90.0F * side));
            pose.translate(0.0F, 0.0F, 0.445F);
            pose.scale(0.5F, 0.5F, 0.02F);
            itemRenderer.renderStatic(shown, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, pose, buffers, level,
                    (int) be.getBlockPos().asLong());
            pose.popPose();
        }
    }
}
