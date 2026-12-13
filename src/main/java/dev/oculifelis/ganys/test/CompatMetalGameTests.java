package dev.oculifelis.ganys.test;

import com.mojang.authlib.GameProfile;
import dev.oculifelis.ganys.GanysBlocks;
import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.GanysFluids;
import dev.oculifelis.ganys.OrganicMatter;
import dev.oculifelis.ganys.VolcanicMelting;
import dev.oculifelis.ganys.compat.GolemShrubHarvest;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WallSkullBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * Molten endium and blaze, the smeltery and tool-material data, Mariculture catches in Gany's machines, the Slowlight
 * night lights and the harvest golem hook. Optional data loads exactly when its host mod is there.
 */
@GameTestHolder(GanysCollection.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CompatMetalGameTests {

    private CompatMetalGameTests() {
    }

    private static boolean hasRecipe(GameTestHelper helper, String path) {
        return helper.getLevel().getServer().getRecipeManager()
                .byKey(GanysCollection.id(path)).isPresent();
    }

    /** Each molten metal has a source, a flowing form, a liquid block, a bucket and its c: fluid tag. */
    @GameTest(template = "empty")
    public static void moltenFluids(GameTestHelper helper) {
        for (GanysFluids.Molten molten : GanysFluids.ALL) {
            Fluid source = molten.source.get();
            helper.assertTrue(molten.flowing.get().getSource() == source, molten.name + " flowing form has the wrong source");
            helper.assertTrue(source.getBucket() == molten.bucket.get(), molten.name + " has the wrong bucket");
            helper.assertTrue(source.defaultFluidState().createLegacyBlock().is(molten.block.get()), molten.name + " has the wrong block");
            helper.assertTrue(source.getFluidType() == molten.type.get(), molten.name + " has the wrong fluid type");
            TagKey<Fluid> tag = TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath("c", molten.name));
            helper.assertTrue(source.defaultFluidState().is(tag), molten.name + " is not in #c:" + molten.name);
        }
        helper.succeed();
    }

    /** Smeltery, casting and tool material recipes exist exactly when Tinkers' Construct is loaded. */
    @GameTest(template = "empty")
    public static void tinkersData(GameTestHelper helper) {
        boolean loaded = ModList.get().isLoaded("tconstruct");
        for (String metal : List.of("endium", "blaze")) {
            for (String name : List.of("melting_ingot", "melting_nugget", "melting_block", "melting_raw",
                    "casting_ingot_gold_cast", "casting_ingot_sand_cast", "casting_nugget_gold_cast", "casting_block",
                    "material_ingot", "material_casting", "material_melting"))
                expect(helper, "compat/tconstruct/" + metal + "/" + name, loaded);
        }
        helper.succeed();
    }

    private static void expect(GameTestHelper helper, String path, boolean loaded) {
        helper.assertTrue(hasRecipe(helper, path) == loaded,
                "recipe " + path + (loaded ? " missing although its mod is loaded" : " loaded without its mod"));
    }

    /** With Mariculture, its fish feed the organic matter compressor and the blazefish melts well in the volcanic furnace. */
    @GameTest(template = "empty")
    public static void maricultureCatches(GameTestHelper helper) {
        if (!ModList.get().isLoaded("mariculture")) {
            helper.succeed();
            return;
        }
        Item fish = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("mariculture", "raw_blazefish"));
        helper.assertTrue(fish != Items.AIR, "mariculture:raw_blazefish is missing");
        Holder<Item> blazefish = fish.builtInRegistryHolder();
        OrganicMatter organic = blazefish.getData(OrganicMatter.DATA_MAP);
        helper.assertTrue(organic != null && organic.yield() > 0, "raw blazefish gives no organic matter");
        VolcanicMelting melting = blazefish.getData(VolcanicMelting.DATA_MAP);
        helper.assertTrue(melting != null && melting.amount() > 0, "raw blazefish does not melt in the volcanic furnace");
        helper.succeed();
    }

    /** The five dark glow boxes count as night lights for Slowlight's kiln. */
    @GameTest(template = "empty")
    public static void darkGlowBoxes(GameTestHelper helper) {
        TagKey<Block> nightLights = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("slowlight", "night_lights"));
        for (String colour : List.of("black", "gray", "brown", "blue", "purple")) {
            Block box = BuiltInRegistries.BLOCK.get(GanysCollection.id(colour + "_glow_box"));
            helper.assertTrue(box != Blocks.AIR && box.defaultBlockState().is(nightLights),
                    colour + " glow box is not in #slowlight:night_lights");
        }
        helper.succeed();
    }

    /** A golem's break on a wither shrub picks its skull and keeps the shrub; any other fake player breaks it as usual. */
    @GameTest(template = "empty")
    public static void golemPicksShrub(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos shrub = helper.absolutePos(new BlockPos(2, 2, 2));
        level.setBlock(shrub.below(), GanysBlocks.TILLED_NETHERRACK.get().defaultBlockState(), 3);
        BlockState ripe = GanysBlocks.WITHER_SHRUB.get().getStateForAge(GanysBlocks.WITHER_SHRUB.get().getMaxAge());
        level.setBlock(shrub, ripe, 3);
        BlockPos skull = shrub.relative(Direction.EAST);
        level.setBlock(skull, Blocks.WITHER_SKELETON_WALL_SKULL.defaultBlockState().setValue(WallSkullBlock.FACING, Direction.EAST), 3);

        ServerPlayer other = FakePlayerFactory.getMinecraft(level);
        BlockEvent.BreakEvent plain = new BlockEvent.BreakEvent(level, shrub, ripe, other);
        GolemShrubHarvest.onBreak(plain);
        helper.assertFalse(plain.isCanceled(), "a non-golem fake player was stopped from breaking the shrub");

        ServerPlayer golem = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "[" + GolemShrubHarvest.GOLEM_PLAYER + "]"));
        BlockEvent.BreakEvent byGolem = new BlockEvent.BreakEvent(level, shrub, ripe, golem);
        GolemShrubHarvest.onBreak(byGolem);
        helper.assertTrue(byGolem.isCanceled(), "the golem was allowed to break the shrub");
        helper.assertTrue(level.getBlockState(shrub).is(GanysBlocks.WITHER_SHRUB.get()), "the shrub did not stay");
        helper.assertTrue(level.getBlockState(skull).isAir(), "the skull was not picked");
        helper.succeed();
    }
}
