package dev.oculifelis.ganys.test;

import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.GanysSurface;
import dev.oculifelis.ganys.block.HorseArmourStandBlock;
import dev.oculifelis.ganys.block.HorseArmourStandBlockEntity;
import dev.oculifelis.ganys.entity.AnchoredEnderChestMinecart;
import dev.oculifelis.ganys.entity.LightningBall;
import dev.oculifelis.ganys.entity.ThrownPoop;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Smoke tests run by the GameTest server: each new block or entity places, spawns and keeps its data. */
public final class GanysGameTests {
    private static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS =
            DeferredRegister.create(Registries.TEST_FUNCTION, GanysCollection.MOD_ID);
    private static final Map<String, Consumer<GameTestHelper>> TESTS = Map.of(
            "horse_armour_stand", GanysGameTests::horseArmourStand,
            "anchored_ender_chest_minecart", GanysGameTests::minecart,
            "thrown_poop", GanysGameTests::thrownPoop,
            "lightning_ball", GanysGameTests::lightningBall);

    private GanysGameTests() {
    }

    public static void register(IEventBus bus) {
        TESTS.forEach((name, body) -> FUNCTIONS.register(name, () -> body));
        FUNCTIONS.register(bus);
        bus.addListener(GanysGameTests::onRegisterTests);
    }

    private static void onRegisterTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> env =
                event.registerEnvironment(GanysCollection.id("default"), new TestEnvironmentDefinition.AllOf(List.of()));
        for (String name : TESTS.keySet())
            event.registerTest(GanysCollection.id(name), new FunctionGameTestInstance(
                    ResourceKey.create(Registries.TEST_FUNCTION, GanysCollection.id(name)),
                    new TestData<>(env, GanysCollection.id("empty"), 40, 0, true)));
    }

    /** Placing the stand fills all four spaces, it keeps a horse armour, and breaking one part takes the rest. */
    static void horseArmourStand(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos main = helper.absolutePos(new BlockPos(3, 1, 2));
        HorseArmourStandBlock block = GanysSurface.HORSE_ARMOUR_STAND.get();
        BlockState state = block.defaultBlockState().setValue(HorseArmourStandBlock.FACING, Direction.NORTH);
        level.setBlock(main, state, 3);
        block.setPlacedBy(level, main, state, null, new ItemStack(block));
        for (int part = 0; part < 4; part++) {
            BlockState got = level.getBlockState(HorseArmourStandBlock.partPos(main, Direction.NORTH, part));
            helper.assertTrue(got.is(block) && got.getValue(HorseArmourStandBlock.PART) == part, "stand part " + part + " missing");
        }
        helper.assertTrue(new ItemStack(Items.DIAMOND_HORSE_ARMOR).is(GanysSurface.HORSE_ARMOUR_STAND_ARMOUR), "armour tag lacks diamond");
        helper.assertFalse(new ItemStack(Items.SADDLE).is(GanysSurface.HORSE_ARMOUR_STAND_ARMOUR), "armour tag takes a saddle");
        if (!(level.getBlockEntity(main) instanceof HorseArmourStandBlockEntity stand)) {
            helper.fail("stand has no block entity");
            return;
        }
        stand.setArmour(new ItemStack(Items.IRON_HORSE_ARMOR));
        helper.assertTrue(stand.getArmour().is(Items.IRON_HORSE_ARMOR), "stand lost its armour");
        level.removeBlock(HorseArmourStandBlock.partPos(main, Direction.NORTH, 3), false);
        helper.assertTrue(level.getBlockState(main).isAir(), "stand main part stayed after a part broke");
        helper.succeed();
    }

    /** The cart spawns showing the anchored chest, and with no owner it holds nothing. */
    static void minecart(GameTestHelper helper) {
        AnchoredEnderChestMinecart cart = helper.spawn(GanysSurface.ANCHORED_ENDER_CHEST_MINECART.get(), new Vec3(2.5, 1.0, 2.5));
        helper.assertTrue(cart.getDisplayBlockState().is(GanysSurface.ANCHORED_ENDER_CHEST.get()), "cart shows the wrong block");
        helper.assertTrue(cart.getContainerSize() == 0 && cart.isEmpty(), "ownerless cart has an inventory");
        helper.assertTrue(cart.getPickResult().is(GanysSurface.ANCHORED_ENDER_CHEST_MINECART_ITEM.get()), "cart picks the wrong item");
        helper.succeed();
    }

    /** Both poops are throwable and their projectile carries the thrown item. */
    static void thrownPoop(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Vec3 at = helper.absoluteVec(new Vec3(2.5, 2.0, 2.5));
        for (var item : List.of(GanysSurface.POOP.get(), GanysSurface.BAT_POOP.get())) {
            if (!(item instanceof ProjectileItem thrower)) {
                helper.fail(item + " is not throwable");
                return;
            }
            Projectile shot = thrower.asProjectile(level, at, new ItemStack(item), Direction.UP);
            helper.assertTrue(shot instanceof ThrownPoop poop && poop.getItem().is(item), "projectile lost the thrown item");
            helper.assertTrue(level.addFreshEntity(shot), "projectile did not spawn");
        }
        helper.succeed();
    }

    /** The lightning ball spawns. */
    static void lightningBall(GameTestHelper helper) {
        LightningBall ball = helper.spawn(GanysSurface.LIGHTNING_BALL.get(), new Vec3(2.5, 3.0, 2.5));
        helper.assertTrue(ball.isAlive(), "lightning ball did not spawn");
        helper.succeed();
    }
}
