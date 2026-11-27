package dev.oculifelis.ganys.client;

import dev.oculifelis.ganys.GanysEnd;
import dev.oculifelis.ganys.block.EmulatorBlock;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.model.DynamicBlockStateModel;

/**
 * Draws the emulator as the full block it faces. The baked emulator models are wrapped after baking; tints are passed on to
 * the copied block's own tint sources, so emulated grass and leaves take the biome colour.
 */
public final class EmulatorModel {
    private static final int TINTS = 4;

    private EmulatorModel() {
    }

    public static void wrap(ModelEvent.ModifyBakingResult event) {
        Map<BlockState, BlockStateModel> models = event.getBakingResult().blockStateModels();
        for (BlockState state : GanysEnd.EMULATOR.get().getStateDefinition().getPossibleStates()) {
            BlockStateModel own = models.get(state);
            if (own != null) models.put(state, new Wrapped(own));
        }
    }

    public static void tints(RegisterColorHandlersEvent.BlockTintSources event) {
        List<BlockTintSource> list = new ArrayList<>(TINTS);
        for (int i = 0; i < TINTS; i++) list.add(new Tint(i));
        event.register(list, GanysEnd.EMULATOR.get());
    }

    record Wrapped(BlockStateModel own) implements DynamicBlockStateModel {
        @Override
        public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts) {
            BlockState copied = EmulatorBlock.copied(level, pos, state);
            if (copied == null) {
                own.collectParts(level, pos, state, random, parts);
                return;
            }
            BlockPos at = pos.relative(state.getValue(EmulatorBlock.FACING));
            Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(copied).collectParts(level, at, copied, random, parts);
        }

        @Override
        public void collectParts(RandomSource random, List<BlockStateModelPart> parts) {
            own.collectParts(random, parts);
        }

        @Override
        public Material.Baked particleMaterial() {
            return own.particleMaterial();
        }

        @Override
        public int materialFlags() {
            return own.materialFlags();
        }

        @Override
        public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
            BlockState copied = EmulatorBlock.copied(level, pos, state);
            if (copied == null) return own.materialFlags();
            BlockPos at = pos.relative(state.getValue(EmulatorBlock.FACING));
            return own.materialFlags() | Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(copied).materialFlags(level, at, copied);
        }
    }

    record Tint(int index) implements BlockTintSource {
        @Override
        public int color(BlockState state) {
            return -1;
        }

        @Override
        public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
            BlockState copied = EmulatorBlock.copied(level, pos, state);
            if (copied == null) return -1;
            BlockTintSource source = Minecraft.getInstance().getBlockColors().getTintSource(copied, index);
            return source == null ? -1 : source.colorInWorld(copied, level, pos.relative(state.getValue(EmulatorBlock.FACING)));
        }
    }
}
