package dev.oculifelis.ganys.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.oculifelis.ganys.GanysSurface;
import dev.oculifelis.ganys.block.AnchoredEnderChestBlockEntity;
import dev.oculifelis.ganys.block.SoulChestBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/** Draws the soul chest, anchored ender chest and horse armour stand items with their block entity models. */
public class GanysItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static GanysItemRenderer instance;
    private final SoulChestBlockEntity soulChest = new SoulChestBlockEntity(BlockPos.ZERO, GanysSurface.SOUL_CHEST.get().defaultBlockState());
    private final AnchoredEnderChestBlockEntity enderChest =
            new AnchoredEnderChestBlockEntity(BlockPos.ZERO, GanysSurface.ANCHORED_ENDER_CHEST.get().defaultBlockState());
    private final ModelPart stand = HorseArmourStandRenderer.woodModel();

    private GanysItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    static GanysItemRenderer get() {
        if (instance == null) instance = new GanysItemRenderer();
        return instance;
    }

    public static final IClientItemExtensions EXTENSIONS = new IClientItemExtensions() {
        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            return get();
        }
    };

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        var dispatcher = Minecraft.getInstance().getBlockEntityRenderDispatcher();
        if (stack.is(GanysSurface.SOUL_CHEST_ITEM.get())) dispatcher.renderItem(soulChest, pose, buffers, light, overlay);
        else if (stack.is(GanysSurface.ANCHORED_ENDER_CHEST_ITEM.get())) dispatcher.renderItem(enderChest, pose, buffers, light, overlay);
        else if (stack.is(GanysSurface.HORSE_ARMOUR_STAND_ITEM.get())) HorseArmourStandRenderer.renderItem(stand, pose, buffers, light, overlay);
    }
}
