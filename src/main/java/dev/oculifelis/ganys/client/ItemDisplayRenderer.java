package dev.oculifelis.ganys.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.oculifelis.ganys.block.ItemDisplayBlockEntity;
import dev.oculifelis.ganys.item.StorageCaseItem;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Spins the shown item slowly in the middle of the case. */
public class ItemDisplayRenderer implements BlockEntityRenderer<ItemDisplayBlockEntity> {
    private final ItemRenderer itemRenderer;

    public ItemDisplayRenderer(BlockEntityRendererProvider.Context context) {
        itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(ItemDisplayBlockEntity display, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        ItemStack stack = display.getItem();
        if (stack.isEmpty()) return;
        float scale = stack.getItem() instanceof BlockItem || stack.getItem() instanceof StorageCaseItem ? 1.25F : 1.5F;
        long time = display.getLevel() == null ? 0 : display.getLevel().getGameTime();
        float angle = ((time % 3600L) + partialTicks) * 2.2F;
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(angle));
        pose.scale(scale * 0.5F, scale * 0.5F, scale * 0.5F);
        itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, pose, buffers, display.getLevel(),
                (int) display.getBlockPos().asLong());
        pose.popPose();
    }
}
