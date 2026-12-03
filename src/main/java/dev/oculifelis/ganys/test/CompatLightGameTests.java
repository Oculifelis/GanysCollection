package dev.oculifelis.ganys.test;

import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.GanysWorks;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Slowlight and Colorfly data: each optional recipe and rule loads exactly when its host mod is there, so the jar runs
 * the same with either, both or neither.
 */
public final class CompatLightGameTests {
    private static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS =
            DeferredRegister.create(Registries.TEST_FUNCTION, GanysCollection.MOD_ID);
    private static final Map<String, Consumer<GameTestHelper>> TESTS = Map.of(
            "slowlight_recipes_follow_host", CompatLightGameTests::slowlightRecipes,
            "colorfly_data_follows_host", CompatLightGameTests::colorflyData);

    private static final List<String> SLOWLIGHT_RECIPES = List.of(
            "infused_gem_night_from_clock", "infused_gem_day_from_night_gem", "infused_gem_night_from_day_gem",
            "quartz_from_quartz_berry", "fertiliser_from_rot", "manky_cup_of_tea", "soul_mosaic_glass_from_soul_glass",
            "dimensional_bread", "blue_glow_box_from_slowlight_shard");
    private static final List<String> COLORFLY_RECIPES = List.of(
            "lime_glow_box_from_greenfly_bottle", "light_blue_glow_box_from_bluefly_bottle");

    private CompatLightGameTests() {
    }

    public static void register(IEventBus bus) {
        TESTS.forEach((name, body) -> FUNCTIONS.register(name, () -> body));
        FUNCTIONS.register(bus);
        bus.addListener(CompatLightGameTests::onRegisterTests);
    }

    private static void onRegisterTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(GanysCollection.id("compat_light"),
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

    private static void expect(GameTestHelper helper, String path, boolean loaded) {
        helper.assertTrue(hasRecipe(helper, path) == loaded,
                "recipe " + path + (loaded ? " missing although its mod is loaded" : " loaded without its mod"));
    }

    /** Kiln, waystone and glow box recipes exist with Slowlight and are gone without it. */
    static void slowlightRecipes(GameTestHelper helper) {
        boolean slowlight = ModList.get().isLoaded("slowlight");
        for (String name : SLOWLIGHT_RECIPES)
            expect(helper, "compat/slowlight/" + name, slowlight);
        helper.succeed();
    }

    /** Glow box recipes and the glowing reed brew exist with Colorfly; fertilised soil is a place fireflies may spawn on. */
    static void colorflyData(GameTestHelper helper) {
        boolean colorfly = ModList.get().isLoaded("color");
        for (String name : COLORFLY_RECIPES)
            expect(helper, "compat/colorfly/" + name, colorfly);
        ResourceKey<Registry<Object>> brewing = ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath("color", "brewing"));
        boolean brew = helper.getLevel().registryAccess().lookup(brewing)
                .map(r -> r.containsKey(GanysCollection.id("glowing_reed"))).orElse(false);
        helper.assertTrue(brew == colorfly, "glowing reed brew " + (colorfly ? "missing" : "loaded without Colorfly"));
        TagKey<Block> spawnable = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("color", "colorfly_spawnable_on"));
        helper.assertTrue(GanysWorks.FERTILISED_SOIL.get().defaultBlockState().is(spawnable),
                "fertilised soil is not in #color:colorfly_spawnable_on");
        helper.succeed();
    }
}
