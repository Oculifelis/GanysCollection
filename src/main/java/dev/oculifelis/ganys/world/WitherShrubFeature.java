package dev.oculifelis.ganys.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.oculifelis.ganys.GanysBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * Gany's Nether wither shrub patches: a shrub on tilled netherrack beside lava, under a glowstone block.
 * The original scanned each chunk column by column with these odds; every number is in the configured feature.
 */
public class WitherShrubFeature extends Feature<WitherShrubFeature.Config> {
    public record Config(int siteRate, int kinds, int rate, int minY, int maxY) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.intRange(1, 100000).fieldOf("site_rate").forGetter(Config::siteRate),
                Codec.intRange(1, 1000).fieldOf("kinds").forGetter(Config::kinds),
                Codec.intRange(1, 100000).fieldOf("rate").forGetter(Config::rate),
                Codec.INT.fieldOf("min_y").forGetter(Config::minY),
                Codec.INT.fieldOf("max_y").forGetter(Config::maxY)
        ).apply(i, Config::new));
    }

    public WitherShrubFeature(Codec<Config> codec) {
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
                    if (!fits(level, ground)) continue;
                    if (random.nextInt(c.kinds()) != 3 || random.nextInt(c.rate()) != 0) continue;
                    grow(level, ground, random);
                    return true;
                }
            }
        }
        return false;
    }

    public static void grow(WorldGenLevel level, BlockPos ground, RandomSource random) {
        level.setBlock(ground, GanysBlocks.TILLED_NETHERRACK.get().defaultBlockState(), 2);
        level.setBlock(ground.above(), GanysBlocks.WITHER_SHRUB.get().getStateForAge(random.nextInt(6)), 2);
        level.setBlock(ground.above(2), Blocks.GLOWSTONE.defaultBlockState(), 2);
    }

    /** Ground that is not air or lava, three air blocks above it, and lava right beside it. */
    public static boolean fits(WorldGenLevel level, BlockPos ground) {
        BlockState below = level.getBlockState(ground);
        if (below.isAir() || below.is(Blocks.LAVA)) return false;
        for (int i = 1; i <= 3; i++) if (!level.getBlockState(ground.above(i)).isAir()) return false;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (level.getBlockState(ground.relative(d)).is(Blocks.LAVA)) return true;
        }
        return false;
    }
}
