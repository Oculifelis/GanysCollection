package dev.oculifelis.ganys.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * Gany's Nether wild crops: one crop on its soil beside nether lava. Like the original, each chunk is scanned
 * column by column, a site is tried at 1 in site_rate, and the first fitting site rolls 1 in kinds for this crop.
 * Every number is in the configured feature.
 */
public class NetherCropFeature extends Feature<NetherCropFeature.Config> {
    public record Config(Block crop, Block soil, int siteRate, int kinds, int ageBound, int stackChance, int minY, int maxY)
            implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> i.group(
                BuiltInRegistries.BLOCK.byNameCodec().fieldOf("crop").forGetter(Config::crop),
                BuiltInRegistries.BLOCK.byNameCodec().fieldOf("soil").forGetter(Config::soil),
                Codec.intRange(1, 100000).fieldOf("site_rate").forGetter(Config::siteRate),
                Codec.intRange(1, 1000).fieldOf("kinds").forGetter(Config::kinds),
                Codec.intRange(0, 64).optionalFieldOf("age_bound", 0).forGetter(Config::ageBound),
                Codec.intRange(0, 100000).optionalFieldOf("stack_chance", 0).forGetter(Config::stackChance),
                Codec.INT.fieldOf("min_y").forGetter(Config::minY),
                Codec.INT.fieldOf("max_y").forGetter(Config::maxY)
        ).apply(i, Config::new));
    }

    public NetherCropFeature(Codec<Config> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        Config c = context.config();
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        int cx = origin.getX() & ~15;
        int cz = origin.getZ() & ~15;
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = c.minY(); y < c.maxY(); y++) {
                    if (random.nextInt(c.siteRate()) != 0) continue;
                    BlockPos ground = new BlockPos(cx + x, y, cz + z);
                    if (!WitherShrubFeature.fits(level, ground)) continue;
                    if (random.nextInt(c.kinds()) != 0) return false;
                    grow(level, ground, c, random);
                    return true;
                }
            }
        }
        return false;
    }

    /** Sets the soil, then the crop at a random age, with a second block on top at 1 in stack_chance. */
    public static void grow(WorldGenLevel level, BlockPos ground, Config c, RandomSource random) {
        level.setBlock(ground, c.soil().defaultBlockState(), 2);
        BlockState crop = c.crop().defaultBlockState();
        if (c.ageBound() > 0 && c.crop() instanceof CropBlock cropBlock) {
            crop = cropBlock.getStateForAge(Math.min(random.nextInt(c.ageBound()), cropBlock.getMaxAge()));
        }
        level.setBlock(ground.above(), crop, 2);
        if (c.stackChance() > 0 && random.nextInt(c.stackChance()) == 0) level.setBlock(ground.above(2), crop, 2);
    }
}
