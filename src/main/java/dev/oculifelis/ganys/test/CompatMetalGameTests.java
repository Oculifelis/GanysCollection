package dev.oculifelis.ganys.test;

import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.GanysFluids;
import dev.oculifelis.ganys.OrganicMatter;
import dev.oculifelis.ganys.VolcanicMelting;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * Molten endium and blaze, the smeltery data, Mariculture catches in Gany's machines and the Slowlight night lights.
 * Optional data loads exactly when its host mod is there.
 */
@GameTestHolder(GanysCollection.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CompatMetalGameTests {

    private CompatMetalGameTests() {
    }

    private static boolean hasRecipe(GameTestHelper helper, String path) {
        return helper.getLevel().getServer().getRecipeManager().byKey(GanysCollection.id(path)).isPresent();
    }

    private static void expect(GameTestHelper helper, String path, boolean loaded) {
        helper.assertTrue(hasRecipe(helper, path) == loaded,
                "recipe " + path + (loaded ? " missing although its mod is loaded" : " loaded without its mod"));
    }

    /** Each molten metal has a source, a flowing form, a liquid block, a bucket and its forge: fluid tag. */
    @GameTest(template = "empty")
    public static void moltenFluids(GameTestHelper helper) {
        for (GanysFluids.Molten molten : GanysFluids.ALL) {
            Fluid source = molten.source.get();
            helper.assertTrue(molten.flowing.get().getSource() == source, molten.name + " flowing form has the wrong source");
            helper.assertTrue(source.getBucket() == molten.bucket.get(), molten.name + " has the wrong bucket");
            helper.assertTrue(source.defaultFluidState().createLegacyBlock().is(molten.block.get()), molten.name + " has the wrong block");
            helper.assertTrue(source.getFluidType() == molten.type.get(), molten.name + " has the wrong fluid type");
            TagKey<Fluid> tag = TagKey.create(Registries.FLUID, new ResourceLocation("forge", molten.name));
            helper.assertTrue(source.defaultFluidState().is(tag), molten.name + " is not in #forge:" + molten.name);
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

    /** With Mariculture, its fish feed the organic matter compressor and the blazefish melts well in the volcanic furnace. */
    @GameTest(template = "empty")
    public static void maricultureCatches(GameTestHelper helper) {
        if (!ModList.get().isLoaded("mariculture")) {
            helper.succeed();
            return;
        }
        Item fish = BuiltInRegistries.ITEM.get(new ResourceLocation("mariculture", "raw_blazefish"));
        helper.assertTrue(fish != Items.AIR, "mariculture:raw_blazefish is missing");
        OrganicMatter organic = OrganicMatter.DATA_MAP.get(fish);
        helper.assertTrue(organic != null && organic.yield() > 0, "raw blazefish gives no organic matter");
        VolcanicMelting melting = VolcanicMelting.DATA_MAP.get(fish);
        helper.assertTrue(melting != null && melting.amount() > 0, "raw blazefish does not melt in the volcanic furnace");
        helper.succeed();
    }

    /** The five dark glow boxes count as night lights for Slowlight's kiln. */
    @GameTest(template = "empty")
    public static void darkGlowBoxes(GameTestHelper helper) {
        TagKey<Block> nightLights = TagKey.create(Registries.BLOCK, new ResourceLocation("slowlight", "night_lights"));
        for (String colour : List.of("black", "gray", "brown", "blue", "purple")) {
            Block box = BuiltInRegistries.BLOCK.get(GanysCollection.id(colour + "_glow_box"));
            helper.assertTrue(box != Blocks.AIR && box.defaultBlockState().is(nightLights),
                    colour + " glow box is not in #slowlight:night_lights");
        }
        helper.succeed();
    }
}
