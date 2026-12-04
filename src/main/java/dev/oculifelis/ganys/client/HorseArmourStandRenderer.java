package dev.oculifelis.ganys.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.MapCodec;
import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.block.HorseArmourStandBlock;
import dev.oculifelis.ganys.block.HorseArmourStandBlockEntity;
import java.util.function.Consumer;
import net.minecraft.client.model.animal.equine.AbstractEquineModel;
import net.minecraft.client.model.animal.equine.HorseModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.state.EquineRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/** Draws the wooden horse and its plinth over the stand's four spaces, wearing the stored horse armour. */
public class HorseArmourStandRenderer implements BlockEntityRenderer<HorseArmourStandBlockEntity, HorseArmourStandRenderer.State> {
    public static final Identifier TEXTURE = GanysCollection.id("textures/entity/horse_armour_stand.png");
    private static final EquineRenderState POSE = new EquineRenderState();
    private final HorseModel wood = woodModel();
    private final HorseModel armour;

    public HorseArmourStandRenderer(BlockEntityRendererProvider.Context context) {
        armour = new HorseModel(context.bakeLayer(ModelLayers.HORSE_ARMOR));
    }

    /** The vanilla horse body on a 128x128 sheet, with a 16x2x32 stone plinth under its hooves. */
    static HorseModel woodModel() {
        MeshDefinition mesh = AbstractEquineModel.createBodyMesh(CubeDeformation.NONE);
        mesh.getRoot().addOrReplaceChild("plinth", CubeListBuilder.create().texOffs(0, 64).addBox(-8.0F, 24.0F, -16.0F, 16.0F, 2.0F, 32.0F),
                PartPose.ZERO);
        return new HorseModel(LayerDefinition.create(mesh, 128, 128).bakeRoot());
    }

    /** From the footprint centre on the ground to model space (y down, 1/16 units, plinth bottom on the ground). */
    static void toModel(PoseStack pose) {
        pose.translate(0.0F, 0.125F, 0.0F);
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.translate(0.0F, -1.501F, 0.0F);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(HorseArmourStandBlockEntity stand, State state, float partialTicks, Vec3 camera,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(stand, state, partialTicks, camera, crumbling);
        state.facing = stand.getBlockState().getValue(HorseArmourStandBlock.FACING);
        ItemStack stack = stand.getArmour();
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        state.armourTexture = equippable == null ? null : equippable.assetId()
                .map(id -> id.identifier().withPath(p -> "textures/entity/equipment/horse_body/" + p + ".png")).orElse(null);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0.5F, 0.0F, 0.5F);
        pose.rotate(Axis.YP.rotationDegrees(180.0F - state.facing.toYRot()));
        pose.translate(0.0F, 0.0F, 0.5F);
        toModel(pose);
        collector.submitModel(wood, POSE, pose, RenderTypes.entityCutout(TEXTURE), state.lightCoords, OverlayTexture.NO_OVERLAY, 0,
                null, 0);
        if (state.breakProgress != null) {
            collector.submitCrumblingOverlay(wood, POSE, pose, RenderTypes.entityCutout(TEXTURE), state.lightCoords,
                    OverlayTexture.NO_OVERLAY, 0, state.breakProgress);
        }
        if (state.armourTexture != null)
            collector.order(1).submitModel(armour, POSE, pose, RenderTypes.armorCutoutNoCull(state.armourTexture), state.lightCoords,
                    OverlayTexture.NO_OVERLAY, -1, null, 0);
        pose.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(HorseArmourStandBlockEntity stand) {
        return new AABB(stand.getBlockPos()).inflate(1.5);
    }

    public static class State extends BlockEntityRenderState {
        Direction facing = Direction.NORTH;
        @Nullable Identifier armourTexture;
    }

    /** The item: the same horse and plinth, shrunk to fit one block. */
    public static class Item implements NoDataSpecialModelRenderer {
        private final HorseModel wood = woodModel();

        private static void place(PoseStack pose) {
            pose.translate(0.5F, 0.0F, 0.5F);
            pose.scale(0.5F, 0.5F, 0.5F);
            toModel(pose);
        }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, int overlay, boolean foil, int outline) {
            pose.pushPose();
            place(pose);
            collector.submitModel(wood, POSE, pose, RenderTypes.entityCutout(TEXTURE), light, overlay, -1, null, outline);
            pose.popPose();
        }

        @Override
        public void getExtents(Consumer<Vector3fc> output) {
            PoseStack pose = new PoseStack();
            place(pose);
            wood.root().getExtentsForGui(pose, output);
        }

        public record Unbaked() implements NoDataSpecialModelRenderer.Unbaked {
            public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

            @Override
            public MapCodec<Unbaked> type() {
                return MAP_CODEC;
            }

            @Override
            public Item bake(SpecialModelRenderer.BakingContext context) {
                return new Item();
            }
        }
    }
}
