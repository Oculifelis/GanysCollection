package dev.oculifelis.ganys.client;

import dev.oculifelis.ganys.GanysEnd;
import dev.oculifelis.ganys.block.EmulatorBlock;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.ChunkRenderTypeSet;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.model.IDynamicBakedModel;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;
import javax.annotation.Nullable;

/**
 * Draws the emulator as the full block it faces. The baked emulator models are wrapped after baking; tints are passed on to
 * the block colours of the copied block, so emulated grass and leaves take the biome colour.
 */
public final class EmulatorModel {
    private static final ModelProperty<Copy> COPY = new ModelProperty<>();

    private EmulatorModel() {
    }

    public static void wrap(ModelEvent.ModifyBakingResult event) {
        Map<net.minecraft.resources.ResourceLocation, BakedModel> models = event.getModels();
        for (BlockState state : GanysEnd.EMULATOR.get().getStateDefinition().getPossibleStates()) {
            ModelResourceLocation key = BlockModelShaper.stateToModelLocation(state);
            BakedModel own = models.get(key);
            if (own != null) models.put(key, new Wrapped(own));
        }
    }

    public static void tints(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tintIndex) -> {
            if (level == null || pos == null) return -1;
            BlockState copied = EmulatorBlock.copied(level, pos, state);
            if (copied == null) return -1;
            return Minecraft.getInstance().getBlockColors().getColor(copied, level, pos.relative(state.getValue(EmulatorBlock.FACING)), tintIndex);
        }, GanysEnd.EMULATOR.get());
    }

    private static ModelData modelDataAt(BlockAndTintGetter level, BlockPos pos) {
        var manager = level.getModelDataManager();
        ModelData data = manager == null ? null : manager.getAt(pos);
        return data == null ? ModelData.EMPTY : data;
    }

    private static BakedModel modelOf(BlockState state) {
        return Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
    }

    record Copy(BlockState state, ModelData data) {
    }

    record Wrapped(BakedModel own) implements IDynamicBakedModel {
        @Override
        public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
            BlockState copied = EmulatorBlock.copied(level, pos, state);
            if (copied == null) return own.getModelData(level, pos, state, data);
            BlockPos at = pos.relative(state.getValue(EmulatorBlock.FACING));
            ModelData copiedData = modelOf(copied).getModelData(level, at, copied, modelDataAt(level, at));
            return ModelData.builder().with(COPY, new Copy(copied, copiedData)).build();
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random, ModelData data,
                                        @Nullable RenderType renderType) {
            Copy copy = data.get(COPY);
            if (copy == null) return own.getQuads(state, side, random, data, renderType);
            return modelOf(copy.state()).getQuads(copy.state(), side, random, copy.data(), renderType);
        }

        @Override
        public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource random, ModelData data) {
            Copy copy = data.get(COPY);
            if (copy == null) return own.getRenderTypes(state, random, data);
            return modelOf(copy.state()).getRenderTypes(copy.state(), random, copy.data());
        }

        @Override
        public TextureAtlasSprite getParticleIcon(ModelData data) {
            Copy copy = data.get(COPY);
            return copy == null ? own.getParticleIcon(data) : modelOf(copy.state()).getParticleIcon(copy.data());
        }

        @Override
        public boolean useAmbientOcclusion() {
            return own.useAmbientOcclusion();
        }

        @Override
        public boolean isGui3d() {
            return own.isGui3d();
        }

        @Override
        public boolean usesBlockLight() {
            return own.usesBlockLight();
        }

        @Override
        public boolean isCustomRenderer() {
            return false;
        }

        @Override
        public TextureAtlasSprite getParticleIcon() {
            return own.getParticleIcon();
        }

        @Override
        public ItemOverrides getOverrides() {
            return own.getOverrides();
        }

        @Override
        public ItemTransforms getTransforms() {
            return own.getTransforms();
        }
    }
}
