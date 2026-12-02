package dev.oculifelis.ganys.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.oculifelis.ganys.GanysCollection;
import java.util.function.Supplier;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Load condition {@code {"type": "ganyscollection:feature", "feature": "<name>"}}: passes while that config switch is on. */
public record FeatureCondition(String feature) implements ICondition {
    public static final MapCodec<FeatureCondition> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.STRING.validate(f -> GanysConfig.known(f) ? DataResult.success(f) : DataResult.error(() -> "Unknown Gany's feature " + f))
                    .fieldOf("feature").forGetter(FeatureCondition::feature)).apply(i, FeatureCondition::new));
    public static final DeferredRegister<MapCodec<? extends ICondition>> CONDITIONS =
            DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, GanysCollection.MOD_ID);
    public static final Supplier<MapCodec<FeatureCondition>> TYPE = CONDITIONS.register("feature", () -> CODEC);

    @Override
    public boolean test(IContext context) {
        return GanysConfig.enabled(feature);
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }

    @Override
    public String toString() {
        return "ganyscollection:feature(\"" + feature + "\")";
    }
}
