package dev.oculifelis.ganys.test;

import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.GanysSurface;
import dev.oculifelis.ganys.GanysTags;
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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.level.GameType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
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
            "lightning_ball", GanysGameTests::lightningBall,
            "sceptre_of_fire_charging", GanysGameTests::sceptreOfFireCharging,
            "sceptre_of_lightning", GanysGameTests::sceptreOfLightning,
            "sceptre_of_withering", GanysGameTests::sceptreOfWithering,
            "sceptre_of_concealment", GanysGameTests::sceptreOfConcealment);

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

    /** A survival player standing in the test space, looking south, holding the sceptre. */
    private static ServerPlayer holding(GameTestHelper helper, ItemStack sceptre) {
        // a fake player never joins the player list, so no mod tries to sync data to it
        ServerPlayer player = FakePlayerFactory.getMinecraft(helper.getLevel());
        player.getInventory().clearContent();
        player.setGameMode(GameType.SURVIVAL);
        Vec3 at = helper.absoluteVec(new Vec3(3.5, 1.0, 1.5));
        player.setPos(at.x, at.y, at.z);
        player.setXRot(0.0F);
        player.setYRot(0.0F);
        player.setItemInHand(InteractionHand.MAIN_HAND, sceptre);
        return player;
    }

    /** With a fire charge the sceptre spends the charge, not durability, and shoots a fireball. */
    static void sceptreOfFireCharging(GameTestHelper helper) {
        ItemStack sceptre = new ItemStack(GanysSurface.SCEPTRE_OF_FIRE_CHARGING.get());
        ServerPlayer player = holding(helper, sceptre);
        ItemStack charge = new ItemStack(Items.FIRE_CHARGE);
        player.getInventory().setItem(9, charge);
        sceptre.getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(charge.isEmpty(), "fire charge not spent");
        helper.assertTrue(sceptre.getDamageValue() == 0, "sceptre wore although a fire charge paid");
        List<LargeFireball> shots = helper.getEntities(EntityType.FIREBALL);
        helper.assertTrue(shots.size() == 1, "no fireball");
        shots.forEach(Entity::discard);
        helper.succeed();
    }

    /** The lightning sceptre shoots a lightning ball and wears by one. */
    static void sceptreOfLightning(GameTestHelper helper) {
        ItemStack sceptre = new ItemStack(GanysSurface.SCEPTRE_OF_LIGHTNING.get());
        ServerPlayer player = holding(helper, sceptre);
        sceptre.getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(sceptre.getDamageValue() == 1, "sceptre did not wear");
        List<LightningBall> shots = helper.getEntities(GanysSurface.LIGHTNING_BALL.get());
        helper.assertTrue(shots.size() == 1, "no lightning ball");
        shots.forEach(Entity::discard);
        helper.succeed();
    }

    /** The withering sceptre shoots a blue (dangerous) wither skull and wears by one. */
    static void sceptreOfWithering(GameTestHelper helper) {
        ItemStack sceptre = new ItemStack(GanysSurface.SCEPTRE_OF_WITHERING.get());
        ServerPlayer player = holding(helper, sceptre);
        sceptre.getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(sceptre.getDamageValue() == 1, "sceptre did not wear");
        List<WitherSkull> shots = helper.getEntities(EntityType.WITHER_SKULL);
        helper.assertTrue(shots.size() == 1 && shots.get(0).isDangerous(), "no blue wither skull");
        shots.forEach(Entity::discard);
        helper.succeed();
    }

    /** Hitting a cow takes an egg, removes the cow and drops a cow spawn egg; a wither cannot be concealed. */
    static void sceptreOfConcealment(GameTestHelper helper) {
        ItemStack sceptre = new ItemStack(GanysSurface.SCEPTRE_OF_CONCEALMENT.get());
        ServerPlayer player = holding(helper, sceptre);
        ItemStack egg = new ItemStack(Items.EGG);
        player.getInventory().setItem(9, egg);
        Cow cow = helper.spawn(EntityType.COW, new Vec3(3.5, 1.0, 3.5));
        helper.assertTrue(sceptre.getItem().onLeftClickEntity(sceptre, player, cow), "cow not concealed");
        helper.assertTrue(cow.isRemoved(), "cow still there");
        helper.assertTrue(egg.isEmpty(), "egg not spent");
        helper.assertTrue(sceptre.getDamageValue() == 1, "sceptre did not wear");
        helper.assertItemEntityPresent(Items.COW_SPAWN_EGG);
        helper.assertTrue(EntityType.WITHER.builtInRegistryHolder().is(GanysTags.CANNOT_BE_CONCEALED), "wither can be concealed");
        helper.succeed();
    }
}
