package dev.oculifelis.ganys.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.block.HorseArmourStandBlock;
import dev.oculifelis.ganys.block.HorseArmourStandBlockEntity;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.AnimalArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

/** Draws the wooden horse and its plinth over the stand's four spaces, wearing the stored horse armour. */
public class HorseArmourStandRenderer implements BlockEntityRenderer<HorseArmourStandBlockEntity> {
    public static final ResourceLocation TEXTURE = GanysCollection.id("textures/entity/horse_armour_stand.png");
    private static final String[] HIDDEN = {"right_hind_baby_leg", "left_hind_baby_leg", "right_front_baby_leg", "left_front_baby_leg"};
    private static final String[] HEAD_HIDDEN = {"left_saddle_mouth", "right_saddle_mouth", "left_saddle_line", "right_saddle_line",
            "head_saddle", "mouth_saddle_wrap"};
    private final ModelPart wood = woodModel();
    private final ModelPart armour;

    public HorseArmourStandRenderer(BlockEntityRendererProvider.Context context) {
        armour = context.bakeLayer(ModelLayers.HORSE_ARMOR);
        standPose(armour);
    }

    /** The vanilla horse body on a 128x128 sheet, with a 16x2x32 stone plinth under its hooves. */
    static ModelPart woodModel() {
        MeshDefinition mesh = HorseModel.createBodyMesh(CubeDeformation.NONE);
        mesh.getRoot().addOrReplaceChild("plinth", CubeListBuilder.create().texOffs(0, 64).addBox(-8.0F, 24.0F, -16.0F, 16.0F, 2.0F, 32.0F),
                PartPose.ZERO);
        ModelPart root = LayerDefinition.create(mesh, 128, 128).bakeRoot();
        standPose(root);
        return root;
    }

    /** The standing, unsaddled adult horse pose (what the vanilla model shows for a still horse). */
    static void standPose(ModelPart root) {
        for (String name : HIDDEN) root.getChild(name).visible = false;
        ModelPart head = root.getChild("head_parts");
        for (String name : HEAD_HIDDEN) head.getChild(name).visible = false;
        head.y = 4.0F;
        head.z = -12.0F;
        head.xRot = (float) (Math.PI / 6);
        head.yRot = 0.0F;
        ModelPart body = root.getChild("body");
        body.xRot = 0.0F;
        body.y = 11.0F;
        body.getChild("saddle").visible = false;
        ModelPart tail = body.getChild("tail");
        tail.xRot = (float) (Math.PI / 6);
        tail.y = -5.0F;
        tail.z = 2.0F;
        tail.yRot = 0.0F;
        for (String side : new String[]{"left_front_leg", "right_front_leg"}) {
            ModelPart leg = root.getChild(side);
            leg.y = 14.0F;
            leg.z = -10.0F;
            leg.xRot = 0.0F;
        }
        root.getChild("left_hind_leg").xRot = 0.0F;
        root.getChild("right_hind_leg").xRot = 0.0F;
    }

    /** From the footprint centre on the ground to model space (y down, 1/16 units, plinth bottom on the ground). */
    static void toModel(PoseStack pose) {
        pose.translate(0.0F, 0.125F, 0.0F);
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.translate(0.0F, -1.501F, 0.0F);
    }

    @Override
    public void render(HorseArmourStandBlockEntity stand, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Direction facing = stand.getBlockState().getValue(HorseArmourStandBlock.FACING);
        pose.pushPose();
        pose.translate(0.5F, 0.0F, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - facing.toYRot()));
        pose.translate(0.0F, 0.0F, 0.5F);
        toModel(pose);
        wood.render(pose, buffers.getBuffer(RenderType.entityCutout(TEXTURE)), light, OverlayTexture.NO_OVERLAY);
        ItemStack stack = stand.getArmour();
        if (stack.getItem() instanceof AnimalArmorItem item && item.getBodyType() == AnimalArmorItem.BodyType.EQUESTRIAN)
            armour.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(item.getTexture())), light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(HorseArmourStandBlockEntity stand) {
        return new AABB(stand.getBlockPos()).inflate(1.5);
    }

    /** The item: the same horse and plinth, shrunk to fit one block. */
    static void renderItem(ModelPart wood, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5F, 0.0F, 0.5F);
        pose.scale(0.5F, 0.5F, 0.5F);
        toModel(pose);
        wood.render(pose, buffers.getBuffer(RenderType.entityCutout(TEXTURE)), light, overlay);
        pose.popPose();
    }
}
