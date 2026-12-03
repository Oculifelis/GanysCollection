package dev.oculifelis.ganys.test;

import com.mojang.authlib.GameProfile;
import dev.oculifelis.ganys.GanysBlocks;
import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.GanysFluids;
import dev.oculifelis.ganys.OrganicMatter;
import dev.oculifelis.ganys.VolcanicMelting;
import dev.oculifelis.ganys.compat.GolemShrubHarvest;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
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
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Molten endium and blaze, the smeltery and tool-material data, Mariculture catches in Gany's machines, the Slowlight
 * night lights and the harvest golem hook. Optional data loads exactly when its host mod is there.
 */
public final class CompatMetalGameTests {
    private static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS =
            DeferredRegister.create(Registries.TEST_FUNCTION, GanysCollection.MOD_ID);
    private static final Map<String, Consumer<GameTestHelper>> TESTS = Map.of(
            "molten_fluids_register", CompatMetalGameTests::moltenFluids,
            "hephaestus_data_follows_host", CompatMetalGameTests::hephaestusData,
            "mariculture_catches_feed_machines", CompatMetalGameTests::maricultureCatches,
            "slowlight_dark_glow_boxes", CompatMetalGameTests::darkGlowBoxes,
            "golem_picks_wither_shrub", CompatMetalGameTests::golemPicksShrub);

    private CompatMetalGameTests() {
    }

    public static void register(IEventBus bus) {
        TESTS.forEach((name, body) -> FUNCTIONS.register(name, () -> body));
        FUNCTIONS.register(bus);
        bus.addListener(CompatMetalGameTests::onRegisterTests);
    }

    private static void onRegisterTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(GanysCollection.id("compat_metal"),
                new TestEnvironmentDefinition.AllOf(List.of()));
        for (String name : TESTS.keySet())
            event.registerTest(GanysCollection.id(name), new FunctionGameTestInstance(
                    ResourceKey.create(Registries.TEST_FUNCTION, GanysCollection.id(name)),
                    new TestData<>(env, GanysCollection.id("empty"), 40, 0, true)));
    }

    private static boolean hasRecipe(GameTestHelper helper, String path) {
        return helper.getLevel().getServer().getRecipeManager()
                .byKey(ResourceKey.create(Registries.RECIPE, GanysCollection.id(path))).isPresent();
    }

    /** Each molten metal has a source, a flowing form, a liquid block, a bucket and its c: fluid tag. */
    static void moltenFluids(GameTestHelper helper) {
        for (GanysFluids.Molten molten : GanysFluids.ALL) {
            Fluid source = molten.source.get();
            helper.assertTrue(molten.flowing.get().getSource() == source, molten.name + " flowing form has the wrong source");
            helper.assertTrue(source.getBucket() == molten.bucket.get(), molten.name + " has the wrong bucket");
            helper.assertTrue(source.defaultFluidState().createLegacyBlock().is(molten.block.get()), molten.name + " has the wrong block");
            helper.assertTrue(source.getFluidType() == molten.type.get(), molten.name + " has the wrong fluid type");
            TagKey<Fluid> tag = TagKey.create(Registries.FLUID, Identifier.fromNamespaceAndPath("c", molten.name));
            helper.assertTrue(source.defaultFluidState().is(tag), molten.name + " is not in #c:" + molten.name);
        }
        helper.succeed();
    }

    /** Smeltery recipes exist with Hephaestus; tool part recipes also need Hephaestus Tools. */
    static void hephaestusData(GameTestHelper helper) {
        boolean forge = ModList.get().isLoaded("hephaestus");
        boolean tools = forge && ModList.get().isLoaded("hephaestus_tools");
        for (String metal : List.of("endium", "blaze")) {
            for (String name : List.of("melting_ingot", "melting_nugget", "melting_block", "melting_raw",
                    "casting_ingot", "casting_nugget", "casting_block"))
                expect(helper, "compat/hephaestus/" + metal + "/" + name, forge);
            for (String name : List.of("part_casting_pick_head", "part_melting_pick_head", "part_casting_tool_handle"))
                expect(helper, "compat/hephaestus/" + metal + "/" + name, tools);
        }
        helper.succeed();
    }

    private static void expect(GameTestHelper helper, String path, boolean loaded) {
        helper.assertTrue(hasRecipe(helper, path) == loaded,
                "recipe " + path + (loaded ? " missing although its mod is loaded" : " loaded without its mod"));
    }

    /** With Mariculture, its fish feed the organic matter compressor and the blazefish melts well in the volcanic furnace. */
    static void maricultureCatches(GameTestHelper helper) {
        if (!ModList.get().isLoaded("mariculture")) {
            helper.succeed();
            return;
        }
        Item fish = BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("mariculture", "raw_blazefish"));
        helper.assertTrue(fish != Items.AIR, "mariculture:raw_blazefish is missing");
        Holder<Item> blazefish = fish.builtInRegistryHolder();
        OrganicMatter organic = blazefish.getData(OrganicMatter.DATA_MAP);
        helper.assertTrue(organic != null && organic.yield() > 0, "raw blazefish gives no organic matter");
        VolcanicMelting melting = blazefish.getData(VolcanicMelting.DATA_MAP);
        helper.assertTrue(melting != null && melting.amount() > 0, "raw blazefish does not melt in the volcanic furnace");
        helper.succeed();
    }

    /** The five dark glow boxes count as night lights for Slowlight's kiln. */
    static void darkGlowBoxes(GameTestHelper helper) {
        TagKey<Block> nightLights = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("slowlight", "night_lights"));
        for (String colour : List.of("black", "gray", "brown", "blue", "purple")) {
            Block box = BuiltInRegistries.BLOCK.getValue(GanysCollection.id(colour + "_glow_box"));
            helper.assertTrue(box != Blocks.AIR && box.defaultBlockState().is(nightLights),
                    colour + " glow box is not in #slowlight:night_lights");
        }
        helper.succeed();
    }

    /** A golem's break on a wither shrub picks its skull and keeps the shrub; any other fake player breaks it as usual. */
    static void golemPicksShrub(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos shrub = helper.absolutePos(new BlockPos(2, 2, 2));
        level.setBlock(shrub.below(), GanysBlocks.TILLED_NETHERRACK.get().defaultBlockState(), 3);
        BlockState ripe = GanysBlocks.WITHER_SHRUB.get().getStateForAge(GanysBlocks.WITHER_SHRUB.get().getMaxAge());
        level.setBlock(shrub, ripe, 3);
        BlockPos skull = shrub.relative(Direction.EAST);
        level.setBlock(skull, Blocks.WITHER_SKELETON_WALL_SKULL.defaultBlockState().setValue(WallSkullBlock.FACING, Direction.EAST), 3);

        ServerPlayer other = FakePlayerFactory.getMinecraft(level);
        BreakBlockEvent plain = new BreakBlockEvent(level, shrub, ripe, other);
        GolemShrubHarvest.onBreak(plain);
        helper.assertFalse(plain.isCanceled(), "a non-golem fake player was stopped from breaking the shrub");

        ServerPlayer golem = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "[" + GolemShrubHarvest.GOLEM_PLAYER + "]"));
        BreakBlockEvent byGolem = new BreakBlockEvent(level, shrub, ripe, golem);
        GolemShrubHarvest.onBreak(byGolem);
        helper.assertTrue(byGolem.isCanceled(), "the golem was allowed to break the shrub");
        helper.assertTrue(level.getBlockState(shrub).is(GanysBlocks.WITHER_SHRUB.get()), "the shrub did not stay");
        helper.assertTrue(level.getBlockState(skull).isAir(), "the skull was not picked");
        helper.succeed();
    }
}
