package dev.oculifelis.ganys.test;

import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.GanysWorks;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.ModList;

/**
 * Slowlight and Colorfly data: each optional recipe and rule loads exactly when its host mod is there, so the jar runs
 * the same with either, both or neither.
 */
@GameTestHolder(GanysCollection.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CompatLightGameTests {

    private static final List<String> SLOWLIGHT_RECIPES = List.of(
            "infused_gem_night_from_clock", "infused_gem_day_from_night_gem", "infused_gem_night_from_day_gem",
            "quartz_from_quartz_berry", "fertiliser_from_rot", "manky_cup_of_tea", "soul_mosaic_glass_from_soul_glass",
            "dimensional_bread", "blue_glow_box_from_slowlight_shard");
    private static final List<String> COLORFLY_RECIPES = List.of(
            "lime_glow_box_from_greenfly_bottle", "light_blue_glow_box_from_bluefly_bottle");

    private CompatLightGameTests() {
    }

    private static boolean hasRecipe(GameTestHelper helper, String path) {
        return helper.getLevel().getServer().getRecipeManager()
                .byKey(GanysCollection.id(path)).isPresent();
    }

    private static void expect(GameTestHelper helper, String path, boolean loaded) {
        helper.assertTrue(hasRecipe(helper, path) == loaded,
                "recipe " + path + (loaded ? " missing although its mod is loaded" : " loaded without its mod"));
    }

    /** Kiln, waystone and glow box recipes exist with Slowlight and are gone without it. */
    @GameTest(template = "empty")
    public static void slowlightRecipes(GameTestHelper helper) {
        boolean slowlight = ModList.get().isLoaded("slowlight");
        for (String name : SLOWLIGHT_RECIPES)
            expect(helper, "compat/slowlight/" + name, slowlight);
        helper.succeed();
    }

    /** Glow box recipes and the glowing reed brew exist with Colorfly; fertilised soil is a place fireflies may spawn on. */
    @GameTest(template = "empty")
    public static void colorflyData(GameTestHelper helper) {
        boolean colorfly = ModList.get().isLoaded("color");
        for (String name : COLORFLY_RECIPES)
            expect(helper, "compat/colorfly/" + name, colorfly);
        ResourceKey<Registry<Object>> brewing = ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath("color", "brewing"));
        boolean brew = helper.getLevel().registryAccess().registry(brewing)
                .map(r -> r.containsKey(GanysCollection.id("glowing_reed"))).orElse(false);
        helper.assertTrue(brew == colorfly, "glowing reed brew " + (colorfly ? "missing" : "loaded without Colorfly"));
        TagKey<Block> spawnable = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("color", "colorfly_spawnable_on"));
        helper.assertTrue(GanysWorks.FERTILISED_SOIL.get().defaultBlockState().is(spawnable),
                "fertilised soil is not in #color:colorfly_spawnable_on");
        helper.succeed();
    }
}
