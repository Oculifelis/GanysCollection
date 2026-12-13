package dev.oculifelis.ganys.test;

import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.GanysMachines;
import dev.oculifelis.ganys.OrganicMatter;
import dev.oculifelis.ganys.SpawnerUpgrade;
import dev.oculifelis.ganys.block.DislocatorBlock;
import dev.oculifelis.ganys.block.DislocatorBlockEntity;
import dev.oculifelis.ganys.block.ExtendedSpawnerBlock;
import dev.oculifelis.ganys.block.ExtendedSpawnerBlockEntity;
import dev.oculifelis.ganys.block.OrganicMatterCompressorBlockEntity;
import dev.oculifelis.ganys.item.GearalyserItem;
import dev.oculifelis.ganys.item.HorsalyserItem;
import dev.oculifelis.ganys.item.SkeletonSpawnerItem;
import dev.oculifelis.ganys.world.NetherCropFeature;
import dev.oculifelis.ganys.world.WitherShrubFeature;
import dev.oculifelis.ganys.EnderFurnaceFuel;
import dev.oculifelis.ganys.GanysWorks;
import dev.oculifelis.ganys.block.EnderFurnaceBlock;
import dev.oculifelis.ganys.block.EnderFurnaceBlockEntity;
import dev.oculifelis.ganys.block.FocusedLavaCellBlock;
import dev.oculifelis.ganys.block.RainDetectorBlock;
import dev.oculifelis.ganys.block.WorkTableBlockEntity;
import dev.oculifelis.ganys.item.VillageFinderItem;
import dev.oculifelis.ganys.menu.WorkTableMenu;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import dev.oculifelis.ganys.GanysBlocks;
import dev.oculifelis.ganys.GanysComponents;
import dev.oculifelis.ganys.GanysItems;
import dev.oculifelis.ganys.SoulTnt;
import dev.oculifelis.ganys.block.AnchoredEnderChestBlockEntity;
import dev.oculifelis.ganys.block.BlockDetectorBlock;
import dev.oculifelis.ganys.block.BlockDetectorBlockEntity;
import dev.oculifelis.ganys.block.InvertedLampBlock;
import dev.oculifelis.ganys.block.SlowRailBlock;
import dev.oculifelis.ganys.block.SoulChestBlockEntity;
import dev.oculifelis.ganys.block.VoidCrateBlockEntity;
import dev.oculifelis.ganys.block.WeepingPodBlock;
import java.util.UUID;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import dev.oculifelis.ganys.block.ItemDisplayBlockEntity;
import dev.oculifelis.ganys.block.ChestPropellantBlock;
import dev.oculifelis.ganys.config.GanysConfig;
import dev.oculifelis.ganys.item.StorageCaseItem;
import java.io.Reader;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.item.ItemUtil;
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
import net.minecraft.world.entity.EntityTypes;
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
    private static final Map<String, Consumer<GameTestHelper>> TESTS = Map.ofEntries(
            Map.entry("horse_armour_stand", GanysGameTests::horseArmourStand),
            Map.entry("anchored_ender_chest_minecart", GanysGameTests::minecart),
            Map.entry("thrown_poop", GanysGameTests::thrownPoop),
            Map.entry("lightning_ball", GanysGameTests::lightningBall),
            Map.entry("sceptre_of_fire_charging", GanysGameTests::sceptreOfFireCharging),
            Map.entry("sceptre_of_lightning", GanysGameTests::sceptreOfLightning),
            Map.entry("sceptre_of_withering", GanysGameTests::sceptreOfWithering),
            Map.entry("sceptre_of_concealment", GanysGameTests::sceptreOfConcealment),
            Map.entry("sceptre_without_ammo", GanysGameTests::sceptreWithoutAmmo),
            Map.entry("horse_armour_stand_use", GanysGameTests::horseArmourStandUse),
            Map.entry("minecart_owner_offline", GanysGameTests::minecartOwnerOffline),
            Map.entry("anchored_ender_chest_owner_offline", GanysGameTests::anchoredChestOwnerOffline),
            Map.entry("anchored_ender_chest_claim", GanysGameTests::anchoredChestClaim),
            Map.entry("void_crate", GanysGameTests::voidCrate),
            Map.entry("void_crate_comparator", GanysGameTests::voidCrateComparator),
            Map.entry("soul_chest", GanysGameTests::soulChest),
            Map.entry("soul_chest_pulls_items", GanysGameTests::soulChestPullsItems),
            Map.entry("dispense_infinite_bucket", GanysGameTests::dispenseInfiniteBucket),
            Map.entry("dispense_bottomless_bucket", GanysGameTests::dispenseBottomlessBucket),
            Map.entry("dispense_ghast_tear", GanysGameTests::dispenseGhastTear),
            Map.entry("dispense_poop", GanysGameTests::dispensePoop),
            Map.entry("dispense_sceptre_of_fire_charging", GanysGameTests::dispenseFireSceptre),
            Map.entry("dispense_sceptre_breaks", GanysGameTests::dispenseSceptreBreaks),
            Map.entry("block_detector", GanysGameTests::blockDetector),
            Map.entry("inverted_redstone_lamp", GanysGameTests::invertedLamp),
            Map.entry("wooden_wrench", GanysGameTests::woodenWrench),
            Map.entry("icy_pickaxe", GanysGameTests::icyPickaxe),
            Map.entry("tilled_netherrack", GanysGameTests::tilledNetherrack),
            Map.entry("chocolate_cake", GanysGameTests::chocolateCake),
            Map.entry("blaze_golem", GanysGameTests::blazeGolem),
            Map.entry("weeping_pod", GanysGameTests::weepingPod),
            Map.entry("endium_chestplate", GanysGameTests::endiumChestplate),
            Map.entry("tagged_inventory", GanysGameTests::taggedInventory),
            Map.entry("slow_rail", GanysGameTests::slowRail),
            Map.entry("cushion", GanysGameTests::cushion),
            Map.entry("soul_tnt_data", GanysGameTests::soulTntData),
            Map.entry("item_display_store", GanysGameTests::itemDisplay),
            Map.entry("chest_propellant", GanysGameTests::chestPropellant),
            Map.entry("endstone_tiles", GanysGameTests::endstoneTiles),
            Map.entry("storage_case", GanysGameTests::storageCase),
            Map.entry("ender_furnace", GanysGameTests::enderFurnace),
            Map.entry("work_tables", GanysGameTests::workTables),
            Map.entry("portable_dual_work_table", GanysGameTests::portableWorkTable),
            Map.entry("rain_detector", GanysGameTests::rainDetector),
            Map.entry("fertilised_soil", GanysGameTests::fertilisedSoil),
            Map.entry("lava_cells", GanysGameTests::lavaCells),
            Map.entry("village_finder", GanysGameTests::villageFinder),
            Map.entry("wither_seed_loot", GanysGameTests::witherSeedLoot),
            Map.entry("extended_spawner", GanysGameTests::extendedSpawner),
            Map.entry("skeleton_spawners", GanysGameTests::skeletonSpawners),
            Map.entry("dislocators", GanysGameTests::dislocators),
            Map.entry("organic_matter_compressor", GanysGameTests::organicMatterCompressor),
            Map.entry("analysers", GanysGameTests::analysers),
            Map.entry("wither_shrub_patches", GanysGameTests::witherShrubPatches),
            Map.entry("nether_crop_patches", GanysGameTests::netherCropPatches),
            Map.entry("feature_toggle_drops_recipe", GanysGameTests::featureToggle),
            Map.entry("volcanic_furnace", GanysGameTests::volcanicFurnace),
            Map.entry("thermal_smelter", GanysGameTests::thermalSmelter),
            Map.entry("magmatic_centrifuge", GanysGameTests::magmaticCentrifuge),
            Map.entry("market", GanysGameTests::market),
            Map.entry("time_manipulator", GanysGameTests::timeManipulator),
            Map.entry("infinite_water_source", GanysGameTests::infiniteWaterSource),
            Map.entry("ender_toggler", GanysGameTests::enderToggler),
            Map.entry("shifters", GanysGameTests::shifters),
            Map.entry("filtering_hoppers", GanysGameTests::filteringHoppers),
            Map.entry("inventory_binder", GanysGameTests::inventoryBinder),
            Map.entry("compat_data_optional", GanysGameTests::compatDataOptional),
            Map.entry("silent_gear_materials", GanysGameTests::silentGearMaterials));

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
        List<LargeFireball> shots = helper.getEntities(EntityTypes.FIREBALL);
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
        List<WitherSkull> shots = helper.getEntities(EntityTypes.WITHER_SKULL);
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
        Cow cow = helper.spawn(EntityTypes.COW, new Vec3(3.5, 1.0, 3.5));
        helper.assertTrue(sceptre.getItem().onLeftClickEntity(sceptre, player, cow), "cow not concealed");
        helper.assertTrue(cow.isRemoved(), "cow still there");
        helper.assertTrue(egg.isEmpty(), "egg not spent");
        helper.assertTrue(sceptre.getDamageValue() == 1, "sceptre did not wear");
        helper.assertItemEntityPresent(Items.COW_SPAWN_EGG);
        helper.assertTrue(EntityTypes.WITHER.builtInRegistryHolder().is(GanysTags.CANNOT_BE_CONCEALED), "wither can be concealed");
        helper.succeed();
    }

    private static BlockHitResult hit(GameTestHelper helper, BlockPos rel, Direction face) {
        BlockPos at = helper.absolutePos(rel);
        return new BlockHitResult(Vec3.atCenterOf(at).relative(face, 0.5), face, at, false);
    }

    /** With no ammo the fire sceptre still shoots and pays with durability. */
    static void sceptreWithoutAmmo(GameTestHelper helper) {
        ItemStack sceptre = new ItemStack(GanysSurface.SCEPTRE_OF_FIRE_CHARGING.get());
        ServerPlayer player = holding(helper, sceptre);
        sceptre.getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(sceptre.getDamageValue() == 1, "sceptre did not wear without ammo");
        List<LargeFireball> shots = helper.getEntities(EntityTypes.FIREBALL);
        helper.assertTrue(shots.size() == 1, "no fireball without ammo");
        shots.forEach(Entity::discard);
        helper.succeed();
    }

    /** The stand turns away a saddle, takes one horse armour from the hand, gives it back, and drops it when broken. */
    static void horseArmourStandUse(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos main = helper.absolutePos(new BlockPos(3, 1, 2));
        HorseArmourStandBlock block = GanysSurface.HORSE_ARMOUR_STAND.get();
        BlockState placed = block.defaultBlockState().setValue(HorseArmourStandBlock.FACING, Direction.NORTH);
        level.setBlock(main, placed, 3);
        block.setPlacedBy(level, main, placed, null, new ItemStack(block));
        HorseArmourStandBlockEntity stand = (HorseArmourStandBlockEntity) level.getBlockEntity(main);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(main), Direction.NORTH, main, false);
        ServerPlayer player = holding(helper, new ItemStack(Items.SADDLE));
        InteractionResult r = level.getBlockState(main).useItemOn(player.getMainHandItem(), level, player, InteractionHand.MAIN_HAND, hit);
        helper.assertFalse(r.consumesAction(), "stand took a saddle");
        helper.assertTrue(stand.getArmour().isEmpty() && player.getMainHandItem().is(Items.SADDLE), "saddle went on the stand");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GOLDEN_HORSE_ARMOR, 2));
        r = level.getBlockState(main).useItemOn(player.getMainHandItem(), level, player, InteractionHand.MAIN_HAND, hit);
        helper.assertTrue(r.consumesAction() && stand.getArmour().is(Items.GOLDEN_HORSE_ARMOR), "stand refused golden armour");
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "stand took more than one armour");
        r = level.getBlockState(main).useItemOn(player.getMainHandItem(), level, player, InteractionHand.MAIN_HAND, hit);
        helper.assertFalse(r.consumesAction(), "a full stand took a second armour");
        player.getInventory().clearContent();
        level.getBlockState(main).useWithoutItem(level, player, hit);
        helper.assertTrue(stand.getArmour().isEmpty() && player.getInventory().countItem(Items.GOLDEN_HORSE_ARMOR) == 1,
                "empty hand did not take the armour back");
        stand.setArmour(new ItemStack(Items.IRON_HORSE_ARMOR));
        level.destroyBlock(main, true);
        helper.assertItemEntityPresent(Items.IRON_HORSE_ARMOR);
        helper.succeed();
    }

    /** A cart whose owner is offline is an empty, closed inventory that ignores items put in it. */
    static void minecartOwnerOffline(GameTestHelper helper) {
        AnchoredEnderChestMinecart cart = helper.spawn(GanysSurface.ANCHORED_ENDER_CHEST_MINECART.get(), new Vec3(2.5, 1.0, 2.5));
        UUID owner = UUID.randomUUID();
        cart.setOwner(owner);
        helper.assertTrue(owner.equals(cart.getOwner()), "cart lost its owner");
        helper.assertTrue(cart.ender() == null && cart.getContainerSize() == 0 && cart.isEmpty(), "offline owner's cart has an inventory");
        cart.setItem(0, new ItemStack(Items.STONE));
        helper.assertTrue(cart.getItem(0).isEmpty(), "offline owner's cart kept an item");
        helper.succeed();
    }

    /** The anchored chest of an offline owner offers no item handler and breaks without spilling anything. */
    static void anchoredChestOwnerOffline(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
        level.setBlock(pos, GanysSurface.ANCHORED_ENDER_CHEST.get().defaultBlockState(), 3);
        AnchoredEnderChestBlockEntity chest = (AnchoredEnderChestBlockEntity) level.getBlockEntity(pos);
        chest.setOwner(UUID.randomUUID());
        helper.assertTrue(chest.ender() == null && chest.getContainerSize() == 0, "offline owner's chest has an inventory");
        helper.assertTrue(level.getCapability(Capabilities.Item.BLOCK, pos, null) == null, "offline owner's chest offers an item handler");
        level.destroyBlock(pos, false);
        helper.assertTrue(level.getBlockState(pos).isAir(), "chest did not break");
        helper.succeed();
    }

    /** A chest with no owner (command or structure) belongs to the first player who opens it; later players don't take it. */
    static void anchoredChestClaim(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
        level.setBlock(pos, GanysSurface.ANCHORED_ENDER_CHEST.get().defaultBlockState(), 3);
        AnchoredEnderChestBlockEntity chest = (AnchoredEnderChestBlockEntity) level.getBlockEntity(pos);
        helper.assertTrue(!chest.hasOwner(), "a set chest already has an owner");
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        ServerPlayer first = FakePlayerFactory.getMinecraft(level);
        level.getBlockState(pos).useWithoutItem(level, first, hit);
        helper.assertTrue(first.getUUID().equals(chest.getOwner()), "the first player to open it did not claim it");
        ServerPlayer second = FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(UUID.randomUUID(), "ganys_second"));
        level.getBlockState(pos).useWithoutItem(level, second, hit);
        helper.assertTrue(first.getUUID().equals(chest.getOwner()), "a second player took over an owned chest");
        helper.succeed();
    }

    /** The comparator counts the 54 storage slots only: empty reads 0, full reads 15. */
    static void voidCrateComparator(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
        level.setBlock(pos, GanysSurface.VOID_CRATE.get().defaultBlockState(), 3);
        VoidCrateBlockEntity crate = (VoidCrateBlockEntity) level.getBlockEntity(pos);
        int empty = level.getBlockState(pos).getAnalogOutputSignal(level, pos, Direction.NORTH);
        helper.assertTrue(empty == 0, "an empty crate reads " + empty);
        for (int i = 0; i < VoidCrateBlockEntity.STORAGE; i++) crate.setItem(i, new ItemStack(Items.COBBLESTONE, 64));
        int full = level.getBlockState(pos).getAnalogOutputSignal(level, pos, Direction.NORTH);
        helper.assertTrue(full == 15, "a full crate reads " + full);
        crate.setItem(0, new ItemStack(Items.COBBLESTONE, 1));
        int one = level.getBlockState(pos).getAnalogOutputSignal(level, pos, Direction.NORTH);
        helper.assertTrue(one > 0 && one < 15, "a nearly full crate reads " + one);
        helper.succeed();
    }

    /** Hoppers fill the crate's 54 slots, then the overflow is destroyed; breaking it drops what it held. */
    static void voidCrate(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
        level.setBlock(pos, GanysSurface.VOID_CRATE.get().defaultBlockState(), 3);
        VoidCrateBlockEntity crate = (VoidCrateBlockEntity) level.getBlockEntity(pos);
        var handler = level.getCapability(Capabilities.Item.BLOCK, pos, null);
        helper.assertTrue(handler != null, "crate has no item handler");
        for (int i = 0; i < VoidCrateBlockEntity.STORAGE; i++) crate.setItem(i, new ItemStack(Items.COBBLESTONE, 64));
        ItemStack left = ItemUtil.insertItemReturnRemaining(handler, new ItemStack(Items.DIRT, 64), false, null);
        helper.assertTrue(left.isEmpty(), "a full crate refused the overflow");
        helper.assertTrue(crate.getItem(VoidCrateBlockEntity.STORAGE).isEmpty() && crate.countItem(Items.DIRT) == 0, "the void slot kept an item");
        crate.setItem(0, new ItemStack(Items.APPLE));
        level.destroyBlock(pos, true);
        helper.assertItemEntityPresent(Items.APPLE);
        helper.assertItemEntityNotPresent(Items.DIRT);
        helper.succeed();
    }

    /** Using an item on the soul chest stores it, and breaking the chest drops its contents. */
    static void soulChest(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
        level.setBlock(pos, GanysSurface.SOUL_CHEST.get().defaultBlockState(), 3);
        SoulChestBlockEntity chest = (SoulChestBlockEntity) level.getBlockEntity(pos);
        ServerPlayer player = holding(helper, new ItemStack(Items.STONE, 10));
        level.getBlockState(pos).useItemOn(player.getMainHandItem(), level, player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
        helper.assertTrue(player.getMainHandItem().isEmpty(), "held stack not stored");
        helper.assertTrue(chest.countItem(Items.STONE) == 10, "chest does not hold the stack");
        level.destroyBlock(pos, true);
        helper.assertItemEntityPresent(Items.STONE);
        helper.succeed();
    }

    /** An item dropped on the soul chest goes inside. */
    static void soulChestPullsItems(GameTestHelper helper) {
        BlockPos rel = new BlockPos(2, 1, 2);
        helper.setBlock(rel, GanysSurface.SOUL_CHEST.get());
        helper.spawnItem(Items.APPLE, new Vec3(2.5, 1.9, 2.5));
        helper.succeedWhen(() -> helper.assertTrue(
                helper.getBlockEntity(rel, SoulChestBlockEntity.class).countItem(Items.APPLE) == 1, "apple not pulled in"));
    }

    /** A dispenser at (1,1,3) facing east, loaded with the stack and powered from the west. */
    private static DispenserBlockEntity dispenser(GameTestHelper helper, ItemStack stack) {
        BlockPos rel = new BlockPos(1, 1, 3);
        helper.setBlock(rel, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.EAST));
        DispenserBlockEntity d = helper.getBlockEntity(rel, DispenserBlockEntity.class);
        d.setItem(0, stack);
        helper.setBlock(new BlockPos(0, 1, 3), Blocks.REDSTONE_BLOCK);
        return d;
    }

    /** A dispensed infinite bucket places water and stays in the dispenser. */
    static void dispenseInfiniteBucket(GameTestHelper helper) {
        DispenserBlockEntity d = dispenser(helper, new ItemStack(GanysItems.INFINITE_BUCKET.get()));
        BlockPos target = helper.absolutePos(new BlockPos(2, 1, 3));
        helper.succeedWhen(() -> {
            helper.assertTrue(helper.getLevel().getFluidState(target).is(Fluids.WATER), "no water placed");
            helper.assertTrue(d.getItem(0).is(GanysItems.INFINITE_BUCKET.get()), "bucket left the dispenser");
        });
    }

    /** A dispensed bottomless bucket deletes the water source in front and stays in the dispenser. */
    static void dispenseBottomlessBucket(GameTestHelper helper) {
        BlockPos rel = new BlockPos(2, 1, 3);
        helper.setBlock(rel.below(), Blocks.STONE);
        helper.setBlock(rel, Blocks.WATER);
        DispenserBlockEntity d = dispenser(helper, new ItemStack(GanysItems.BOTTOMLESS_BUCKET.get()));
        BlockPos target = helper.absolutePos(rel);
        helper.succeedWhen(() -> {
            helper.assertFalse(helper.getLevel().getFluidState(target).isSource(), "water source still there");
            helper.assertTrue(d.getItem(0).is(GanysItems.BOTTOMLESS_BUCKET.get()), "bucket left the dispenser");
        });
    }

    /** A dispensed ghast tear plants a weeping pod on obsidian. */
    static void dispenseGhastTear(GameTestHelper helper) {
        helper.setBlock(new BlockPos(3, 1, 3), Blocks.OBSIDIAN);
        DispenserBlockEntity d = dispenser(helper, new ItemStack(Items.GHAST_TEAR));
        helper.succeedWhen(() -> {
            helper.assertBlockPresent(GanysSurface.WEEPING_POD.get(), new BlockPos(2, 1, 3));
            helper.assertTrue(d.getItem(0).isEmpty(), "ghast tear not used");
        });
    }

    /** Dispensers throw poop. */
    static void dispensePoop(GameTestHelper helper) {
        dispenser(helper, new ItemStack(GanysSurface.BAT_POOP.get()));
        helper.succeedWhen(() -> helper.assertEntityPresent(GanysSurface.THROWN_POOP.get()));
    }

    /** A dispenser fires the fire sceptre and wears it by one. */
    static void dispenseFireSceptre(GameTestHelper helper) {
        DispenserBlockEntity d = dispenser(helper, new ItemStack(GanysSurface.SCEPTRE_OF_FIRE_CHARGING.get()));
        helper.succeedWhen(() -> {
            List<LargeFireball> shots = helper.getEntities(EntityTypes.FIREBALL);
            shots.forEach(Entity::discard);
            helper.assertTrue(shots.size() == 1, "no fireball");
            helper.assertTrue(d.getItem(0).getDamageValue() == 1, "dispensed sceptre did not wear");
        });
    }

    /** A sceptre on its last use still fires from a dispenser, then breaks. */
    static void dispenseSceptreBreaks(GameTestHelper helper) {
        ItemStack sceptre = new ItemStack(GanysSurface.SCEPTRE_OF_LIGHTNING.get());
        sceptre.setDamageValue(sceptre.getMaxDamage() - 1);
        DispenserBlockEntity d = dispenser(helper, sceptre);
        helper.succeedWhen(() -> {
            List<LightningBall> shots = helper.getEntities(GanysSurface.LIGHTNING_BALL.get());
            shots.forEach(Entity::discard);
            helper.assertTrue(shots.size() == 1, "no lightning ball");
            helper.assertTrue(d.getItem(0).isEmpty(), "worn out sceptre did not break");
        });
    }

    /** The detector keeps one item as its filter and powers on when a neighbour matches it. */
    static void blockDetector(GameTestHelper helper) {
        BlockPos rel = new BlockPos(2, 1, 2);
        helper.setBlock(rel, GanysSurface.BLOCK_DETECTOR.get());
        BlockDetectorBlockEntity detector = helper.getBlockEntity(rel, BlockDetectorBlockEntity.class);
        detector.setFilter(new ItemStack(Items.GOLD_BLOCK, 5));
        helper.assertTrue(detector.filter().getCount() == 1, "filter kept a whole stack");
        helper.setBlock(new BlockPos(3, 1, 2), Blocks.GOLD_BLOCK);
        helper.succeedWhen(() -> helper.assertBlockProperty(rel, BlockDetectorBlock.POWERED, true));
    }

    /** The inverted lamp goes dark when powered and lights again once the power is gone. */
    static void invertedLamp(GameTestHelper helper) {
        BlockPos rel = new BlockPos(2, 1, 2);
        helper.setBlock(rel, GanysSurface.INVERTED_REDSTONE_LAMP.get().defaultBlockState().setValue(InvertedLampBlock.LIT, true));
        helper.setBlock(new BlockPos(3, 1, 2), Blocks.REDSTONE_BLOCK);
        helper.assertBlockProperty(rel, InvertedLampBlock.LIT, false);
        helper.setBlock(new BlockPos(3, 1, 2), Blocks.AIR);
        helper.succeedWhen(() -> helper.assertBlockProperty(rel, InvertedLampBlock.LIT, true));
    }

    /** The wrench turns a log Y, X, Z and back to Y. */
    static void woodenWrench(GameTestHelper helper) {
        BlockPos rel = new BlockPos(2, 1, 2);
        helper.setBlock(rel, Blocks.OAK_LOG);
        ItemStack wrench = new ItemStack(GanysSurface.WOODEN_WRENCH.get());
        ServerPlayer player = holding(helper, wrench);
        for (Direction.Axis want : new Direction.Axis[]{Direction.Axis.X, Direction.Axis.Z, Direction.Axis.Y}) {
            wrench.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit(helper, rel, Direction.UP)));
            helper.assertBlockProperty(rel, BlockStateProperties.AXIS, want);
        }
        helper.succeed();
    }

    /** The icy pickaxe freezes water to ice and lava to obsidian around the clicked block, one durability each. */
    static void icyPickaxe(GameTestHelper helper) {
        helper.setBlock(new BlockPos(3, 1, 2), Blocks.STONE);
        helper.setBlock(new BlockPos(2, 1, 2), Blocks.WATER);
        helper.setBlock(new BlockPos(4, 1, 2), Blocks.LAVA);
        ItemStack pick = new ItemStack(GanysSurface.ICY_PICKAXE.get());
        ServerPlayer player = holding(helper, pick);
        pick.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit(helper, new BlockPos(3, 1, 2), Direction.UP)));
        helper.assertBlockPresent(Blocks.ICE, new BlockPos(2, 1, 2));
        helper.assertBlockPresent(Blocks.OBSIDIAN, new BlockPos(4, 1, 2));
        helper.assertTrue(pick.getDamageValue() == 2, "pick wore " + pick.getDamageValue() + ", not 2");
        helper.succeed();
    }

    /** A hoe tills netherrack. */
    static void tilledNetherrack(GameTestHelper helper) {
        BlockPos rel = new BlockPos(2, 1, 2);
        helper.setBlock(rel, Blocks.NETHERRACK);
        ItemStack hoe = new ItemStack(Items.IRON_HOE);
        ServerPlayer player = holding(helper, hoe);
        hoe.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit(helper, rel, Direction.UP)));
        helper.assertBlockPresent(GanysBlocks.TILLED_NETHERRACK.get(), rel);
        helper.succeed();
    }

    /** The chocolate cake feeds six slices, then is gone. */
    static void chocolateCake(GameTestHelper helper) {
        BlockPos rel = new BlockPos(2, 1, 2);
        helper.setBlock(rel, GanysSurface.CHOCOLATE_CAKE.get());
        ServerPlayer player = holding(helper, ItemStack.EMPTY);
        player.getFoodData().setFoodLevel(0);
        ServerLevel level = helper.getLevel();
        BlockPos at = helper.absolutePos(rel);
        for (int i = 0; i < 6; i++) {
            helper.assertBlockPresent(GanysSurface.CHOCOLATE_CAKE.get(), rel);
            level.getBlockState(at).useWithoutItem(level, player, hit(helper, rel, Direction.UP));
        }
        helper.assertTrue(level.getBlockState(at).isAir(), "cake left after six slices");
        helper.assertTrue(player.getFoodData().getFoodLevel() > 0, "cake did not feed");
        helper.succeed();
    }

    /** Two blaze blocks under a carved pumpkin make a blaze golem. */
    static void blazeGolem(GameTestHelper helper) {
        helper.setBlock(new BlockPos(2, 1, 2), GanysBlocks.BLAZE_BLOCK.get());
        helper.setBlock(new BlockPos(2, 2, 2), GanysBlocks.BLAZE_BLOCK.get());
        helper.setBlock(new BlockPos(2, 3, 2), Blocks.CARVED_PUMPKIN);
        helper.succeedWhen(() -> {
            helper.assertEntityPresent(GanysSurface.BLAZE_GOLEM.get());
            helper.assertBlockNotPresent(GanysBlocks.BLAZE_BLOCK.get(), new BlockPos(2, 1, 2));
        });
    }

    /** A pod planted on obsidian grows one stage per living soul, and bone meal does nothing. */
    static void weepingPod(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        helper.setBlock(new BlockPos(3, 1, 2), Blocks.OBSIDIAN);
        BlockPos at = helper.absolutePos(new BlockPos(2, 1, 2));
        helper.assertTrue(WeepingPodBlock.plant(level, at, Direction.EAST), "pod not planted on obsidian");
        helper.assertFalse(WeepingPodBlock.plant(level, helper.absolutePos(new BlockPos(2, 1, 4)), Direction.EAST), "pod planted on air");
        ItemStack soul = new ItemStack(GanysSurface.LIVING_SOUL.get(), 2);
        ServerPlayer player = holding(helper, soul);
        level.getBlockState(at).useItemOn(soul, level, player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false));
        helper.assertBlockProperty(new BlockPos(2, 1, 2), WeepingPodBlock.AGE, 1);
        helper.assertTrue(soul.getCount() == 1, "living soul not spent");
        helper.assertFalse(GanysSurface.WEEPING_POD.get().isValidBonemealTarget(level, at, level.getBlockState(at)), "bone meal grows the pod");
        helper.succeed();
    }

    /** The endium chestplate stops fire and lava damage, not other damage. */
    static void endiumChestplate(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Zombie zombie = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new Vec3(2.5, 1.0, 2.5));
        zombie.setItemSlot(EquipmentSlot.CHEST, new ItemStack(GanysItems.ENDIUM_CHESTPLATE.get()));
        float full = zombie.getHealth();
        zombie.hurtServer(level, level.damageSources().inFire(), 4.0F);
        zombie.hurtServer(level, level.damageSources().lava(), 4.0F);
        helper.assertTrue(zombie.getHealth() == full, "fire hurt a zombie in an endium chestplate");
        zombie.invulnerableTime = 0;
        zombie.hurtServer(level, level.damageSources().generic(), 4.0F);
        helper.assertTrue(zombie.getHealth() < full, "endium chestplate stopped plain damage");
        helper.succeed();
    }

    /** Breaking a block with a tagged endium pickaxe sends the drop into the tagged chest. */
    static void taggedInventory(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos chest = new BlockPos(1, 1, 1);
        BlockPos stone = new BlockPos(3, 1, 3);
        helper.setBlock(chest, Blocks.CHEST);
        helper.setBlock(stone, Blocks.STONE);
        ItemStack pick = new ItemStack(GanysItems.ENDIUM_PICKAXE.get());
        pick.set(GanysComponents.TAGGED_INVENTORY.get(), GlobalPos.of(level.dimension(), helper.absolutePos(chest)));
        ServerPlayer player = holding(helper, pick);
        player.gameMode.destroyBlock(helper.absolutePos(stone));
        helper.assertBlockNotPresent(Blocks.STONE, stone);
        ChestBlockEntity box = helper.getBlockEntity(chest, ChestBlockEntity.class);
        helper.assertTrue(box.countItem(Items.COBBLESTONE) == 1, "drop did not go to the tagged chest");
        helper.assertItemEntityNotPresent(Items.COBBLESTONE);
        helper.succeed();
    }

    /** A powered slow rail holds a fast cart to a crawl without stopping it. */
    static void slowRail(GameTestHelper helper) {
        for (int x = 1; x <= 5; x++) {
            helper.setBlock(new BlockPos(x, 0, 2), Blocks.REDSTONE_BLOCK);
            helper.setBlock(new BlockPos(x, 1, 2), GanysSurface.SLOW_RAIL.get().defaultBlockState()
                    .setValue(PoweredRailBlock.SHAPE, RailShape.EAST_WEST));
        }
        Entity cart = helper.spawn(EntityTypes.MINECART, new Vec3(1.5, 1.1, 2.5));
        cart.setDeltaMovement(0.6, 0.0, 0.0);
        helper.runAfterDelay(6, () -> {
            Vec3 v = cart.getDeltaMovement();
            double h = Math.sqrt(v.x * v.x + v.z * v.z);
            helper.assertTrue(h <= SlowRailBlock.MAX_SPEED + 1.0E-3 && h > 0.0, "cart speed " + h);
            helper.succeed();
        });
    }

    /** Landing on a cushion takes 20 blocks off the fall. */
    static void cushion(GameTestHelper helper) {
        helper.setBlock(new BlockPos(2, 0, 2), Blocks.STONE);
        helper.setBlock(new BlockPos(2, 1, 2), GanysSurface.CUSHION.get());
        helper.setBlock(new BlockPos(4, 1, 4), Blocks.STONE);
        Cow soft = helper.spawnWithNoFreeWill(EntityTypes.COW, new Vec3(2.5, 2.3, 2.5));
        Cow hard = helper.spawnWithNoFreeWill(EntityTypes.COW, new Vec3(4.5, 2.3, 4.5));
        soft.fallDistance = 23;
        hard.fallDistance = 8;
        helper.succeedWhen(() -> {
            helper.assertTrue(soft.onGround() && hard.onGround(), "cows still falling");
            helper.assertTrue(hard.getHealth() < hard.getMaxHealth(), "control cow took no fall damage");
            helper.assertTrue(soft.getHealth() == soft.getMaxHealth(), "cushion did not soften the fall");
        });
    }

    /** Soul TNT reads its fuse, blast and slowness from the data map. */
    static void soulTntData(GameTestHelper helper) {
        SoulTnt t = SoulTnt.of(GanysSurface.SOUL_TNT.get());
        helper.assertTrue(t != null && t.fuse() == 80 && t.power() == 4.0F && t.slowAmplifier() == 2, "soul tnt data map not loaded");
        helper.succeed();
    }

    private static BlockHitResult hitTop(BlockPos pos) {
        return new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
    }

    /** A display takes one item from the hand, gives it back on an empty-hand use and drops it when broken. */
    static void itemDisplay(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        helper.assertTrue(GanysSurface.ITEM_DISPLAYS.size() == 16, "not 16 item displays");
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
        level.setBlock(pos, GanysSurface.ITEM_DISPLAYS.get(DyeColor.LIME).get().defaultBlockState(), 3);
        ItemDisplayBlockEntity display = (ItemDisplayBlockEntity) level.getBlockEntity(pos);
        ServerPlayer player = FakePlayerFactory.getMinecraft(level);
        player.getInventory().clearContent();
        player.setGameMode(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND, 3));
        level.getBlockState(pos).useItemOn(player.getMainHandItem(), level, player, InteractionHand.MAIN_HAND, hitTop(pos));
        helper.assertTrue(display.getItem().is(Items.DIAMOND) && display.getItem().getCount() == 1, "display did not take one diamond");
        helper.assertTrue(player.getMainHandItem().getCount() == 2, "hand did not lose one diamond");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        level.getBlockState(pos).useWithoutItem(level, player, hitTop(pos));
        helper.assertTrue(display.getItem().isEmpty(), "display kept the diamond");
        helper.assertTrue(player.getInventory().countItem(Items.DIAMOND) == 1, "player did not get the diamond back");
        player.getInventory().clearContent();
        display.setItem(new ItemStack(Items.EMERALD));
        level.destroyBlock(pos, true);
        helper.assertItemEntityPresent(Items.EMERALD);
        helper.succeed();
    }

    /** A propellant pillar on a chest reaches the chest: its item handler fills the chest and a lone propellant has none. */
    static void chestPropellant(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos chest = helper.absolutePos(new BlockPos(2, 1, 2));
        level.setBlock(chest, Blocks.CHEST.defaultBlockState(), 3);
        BlockState prop = GanysSurface.CHEST_PROPELLANT.get().defaultBlockState();
        level.setBlock(chest.above(), prop, 3);
        level.setBlock(chest.above(2), prop, 3);
        helper.assertTrue(chest.equals(ChestPropellantBlock.target(level, chest.above(2))), "pillar top does not reach the chest");
        var handler = level.getCapability(Capabilities.Item.BLOCK, chest.above(2), Direction.UP);
        helper.assertTrue(handler != null, "propellant has no item handler");
        ItemStack left = ItemUtil.insertItemReturnRemaining(handler, new ItemStack(Items.APPLE, 5), false, null);
        helper.assertTrue(left.isEmpty(), "propellant refused the apples");
        helper.assertTrue(((ChestBlockEntity) level.getBlockEntity(chest)).countItem(Items.APPLE) == 5, "apples did not reach the chest");
        BlockPos lone = helper.absolutePos(new BlockPos(4, 1, 4));
        level.setBlock(lone, prop, 3);
        helper.assertTrue(level.getCapability(Capabilities.Item.BLOCK, lone, Direction.UP) == null, "lone propellant offers an item handler");
        helper.succeed();
    }

    private static RecipeManager recipes(GameTestHelper helper) {
        return helper.getLevel().getServer().getRecipeManager();
    }

    private static ResourceKey<Recipe<?>> recipeKey(String name) {
        return ResourceKey.create(Registries.RECIPE, GanysCollection.id(name));
    }

    /** Endstone tiles, stairs and wall place, and four end stone bricks craft four tiles. */
    static void endstoneTiles(GameTestHelper helper) {
        helper.setBlock(new BlockPos(1, 1, 1), GanysBlocks.ENDSTONE_TILES.get());
        helper.setBlock(new BlockPos(2, 1, 1), GanysBlocks.ENDSTONE_TILE_STAIRS.get());
        helper.setBlock(new BlockPos(3, 1, 1), GanysBlocks.ENDSTONE_TILE_WALL.get());
        helper.assertBlockPresent(GanysBlocks.ENDSTONE_TILES.get(), new BlockPos(1, 1, 1));
        helper.assertTrue(helper.getBlockState(new BlockPos(2, 1, 1)).getBlock() instanceof StairBlock, "stairs missing");
        helper.assertTrue(helper.getBlockState(new BlockPos(3, 1, 1)).getBlock() instanceof WallBlock, "wall missing");
        ItemStack brick = new ItemStack(Items.END_STONE_BRICKS);
        CraftingInput grid = CraftingInput.of(2, 2, List.of(brick, brick.copy(), brick.copy(), brick.copy()));
        ItemStack out = recipes(helper).getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel())
                .map(h -> h.value().assemble(grid)).orElse(ItemStack.EMPTY);
        helper.assertTrue(out.is(GanysBlocks.ENDSTONE_TILES.get().asItem()) && out.getCount() == 4, "bricks did not craft 4 tiles");
        for (String n : List.of("endstone_tiles_from_end_stone_stonecutting", "endstone_tile_stairs_from_endstone_tiles_stonecutting",
                "endstone_tile_wall_from_end_stone_bricks_stonecutting"))
            helper.assertTrue(recipes(helper).byKey(recipeKey(n)).isPresent(), "missing recipe " + n);
        helper.succeed();
    }

    private static ItemStack craft(GameTestHelper helper, CraftingInput grid) {
        return recipes(helper).getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel())
                .map(h -> h.value().assemble(grid)).orElse(ItemStack.EMPTY);
    }

    private static CraftingInput packGrid(ItemStack item, ItemStack middle) {
        List<ItemStack> cells = new java.util.ArrayList<>();
        for (int i = 0; i < 9; i++) cells.add(i == 4 ? middle.copy() : item.copy());
        return CraftingInput.of(3, 3, cells);
    }

    /** Eight items around a plank pack into a case, a case unpacks to eight, and cases nest. */
    static void storageCase(GameTestHelper helper) {
        ItemStack cobble = new ItemStack(Items.COBBLESTONE);
        ItemStack packed = craft(helper, packGrid(cobble, new ItemStack(Items.OAK_PLANKS)));
        helper.assertTrue(packed.is(GanysSurface.STORAGE_CASE.get()), "packing did not make a storage case");
        ItemStack inner = StorageCaseItem.stored(packed);
        helper.assertTrue(inner != null && inner.is(Items.COBBLESTONE), "case does not hold cobblestone");
        ItemStack unpacked = craft(helper, CraftingInput.of(1, 1, List.of(packed)));
        helper.assertTrue(unpacked.is(Items.COBBLESTONE) && unpacked.getCount() == StorageCaseItem.PER_CASE, "case did not unpack to 8");
        ItemStack nested = craft(helper, packGrid(packed, new ItemStack(Items.BIRCH_PLANKS)));
        helper.assertTrue(StorageCaseItem.depth(nested) == 2, "cases do not nest");
        helper.assertTrue(craft(helper, packGrid(cobble, new ItemStack(Items.STONE))).isEmpty(), "packed without a plank");
        helper.assertTrue(craft(helper, packGrid(new ItemStack(Items.TOTEM_OF_UNDYING), new ItemStack(Items.OAK_PLANKS))).isEmpty(),
                "packed an item that does not stack");
        helper.succeed();
    }

    /** Melting amounts come from the data map, melted lava fills a bucket, and the furnace lights while it holds lava. */
    static void volcanicFurnace(GameTestHelper helper) {
        helper.assertTrue(dev.oculifelis.ganys.VolcanicMelting.amount(new ItemStack(Items.NETHERRACK)) == 35, "netherrack melt amount wrong");
        helper.assertTrue(dev.oculifelis.ganys.VolcanicMelting.amount(new ItemStack(Items.OAK_PLANKS)) == 5, "planks tag melt amount wrong");
        helper.assertTrue(dev.oculifelis.ganys.VolcanicMelting.amount(new ItemStack(Items.SNOWBALL)) == 0, "snowball melts");
        helper.assertTrue(dev.oculifelis.ganys.VolcanicMelting.amount(new ItemStack(Items.COBBLESTONE)) == 16, "default melt amount wrong");
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        level.setBlock(pos, GanysMachines.VOLCANIC_FURNACE.get().defaultBlockState(), 3);
        if (!(level.getBlockEntity(pos) instanceof dev.oculifelis.ganys.block.VolcanicFurnaceBlockEntity be)) {
            helper.fail("volcanic furnace has no block entity");
            return;
        }
        be.tank().set(990);
        be.setItem(dev.oculifelis.ganys.block.VolcanicFurnaceBlockEntity.MELT, new ItemStack(Items.NETHERRACK));
        be.setItem(dev.oculifelis.ganys.block.VolcanicFurnaceBlockEntity.BUCKET, new ItemStack(Items.BUCKET));
        for (int i = 0; i < 60; i++)
            dev.oculifelis.ganys.block.VolcanicFurnaceBlockEntity.serverTick(level, pos, level.getBlockState(pos), be);
        helper.assertTrue(be.getItem(dev.oculifelis.ganys.block.VolcanicFurnaceBlockEntity.MELT).isEmpty(), "netherrack not melted");
        helper.assertTrue(be.getItem(dev.oculifelis.ganys.block.VolcanicFurnaceBlockEntity.OUTPUT).is(Items.LAVA_BUCKET), "bucket not filled");
        helper.assertTrue(be.tank().amount() == 25, "tank should hold 25 mB, holds " + be.tank().amount());
        helper.assertTrue(level.getBlockState(pos).getValue(dev.oculifelis.ganys.block.NetherMachineBlock.LIT), "furnace not lit with lava inside");
        helper.succeed();
    }

    /** One lava source beside the smelter cooks in 1200 ticks; six sides would take 700. */
    static void thermalSmelter(GameTestHelper helper) {
        helper.assertTrue(dev.oculifelis.ganys.block.ThermalSmelterBlockEntity.smeltTime(6) == 700, "six-side time wrong");
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
        level.setBlock(pos, GanysMachines.THERMAL_SMELTER.get().defaultBlockState(), 3);
        if (!(level.getBlockEntity(pos) instanceof dev.oculifelis.ganys.block.ThermalSmelterBlockEntity be)) {
            helper.fail("thermal smelter has no block entity");
            return;
        }
        be.setItem(dev.oculifelis.ganys.block.ThermalSmelterBlockEntity.INPUT, new ItemStack(Items.RAW_IRON, 2));
        for (int i = 0; i < 20; i++)
            dev.oculifelis.ganys.block.ThermalSmelterBlockEntity.serverTick(level, pos, level.getBlockState(pos), be);
        helper.assertTrue(be.cookTime() == 0, "smelter cooks without lava");
        level.setBlock(pos.east(), Blocks.LAVA.defaultBlockState(), 2);
        int ticks = 0;
        while (be.getItem(dev.oculifelis.ganys.block.ThermalSmelterBlockEntity.OUTPUT).isEmpty() && ticks < 2000) {
            dev.oculifelis.ganys.block.ThermalSmelterBlockEntity.serverTick(level, pos, level.getBlockState(pos), be);
            ticks++;
        }
        level.setBlock(pos.east(), Blocks.AIR.defaultBlockState(), 2);
        helper.assertTrue(be.getItem(dev.oculifelis.ganys.block.ThermalSmelterBlockEntity.OUTPUT).is(Items.IRON_INGOT), "raw iron not smelted");
        helper.assertTrue(be.speed() == 1, "smelter should see one lava side, sees " + be.speed());
        helper.assertTrue(ticks >= 1200 && ticks <= 1206, "smelt took " + ticks + " ticks, expected about 1200");
        helper.succeed();
    }

    /** Sand and sand spin into two glass in three turns (1080 ticks) for 100 mB; inputs work in either order. */
    static void magmaticCentrifuge(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(3, 1, 3));
        level.setBlock(pos, GanysMachines.MAGMATIC_CENTRIFUGE.get().defaultBlockState(), 3);
        if (!(level.getBlockEntity(pos) instanceof dev.oculifelis.ganys.block.MagmaticCentrifugeBlockEntity be)) {
            helper.fail("centrifuge has no block entity");
            return;
        }
        int first = dev.oculifelis.ganys.block.MagmaticCentrifugeBlockEntity.MATERIAL_1;
        int second = dev.oculifelis.ganys.block.MagmaticCentrifugeBlockEntity.MATERIAL_2;
        int results = dev.oculifelis.ganys.block.MagmaticCentrifugeBlockEntity.FIRST_RESULT;
        be.setItem(dev.oculifelis.ganys.block.MagmaticCentrifugeBlockEntity.FULL_BUCKET, new ItemStack(Items.LAVA_BUCKET));
        be.setItem(first, new ItemStack(Items.SAND));
        be.setItem(second, new ItemStack(Items.SAND));
        for (int i = 0; i < 1079; i++)
            dev.oculifelis.ganys.block.MagmaticCentrifugeBlockEntity.serverTick(level, pos, level.getBlockState(pos), be);
        helper.assertTrue(be.getItem(results).isEmpty(), "centrifuge finished early");
        dev.oculifelis.ganys.block.MagmaticCentrifugeBlockEntity.serverTick(level, pos, level.getBlockState(pos), be);
        helper.assertTrue(be.getItem(results).is(Items.GLASS) && be.getItem(results).getCount() == 2, "sand did not spin into 2 glass");
        helper.assertTrue(be.tank().amount() == 900, "lava use wrong, tank holds " + be.tank().amount());
        helper.assertTrue(be.getItem(dev.oculifelis.ganys.block.MagmaticCentrifugeBlockEntity.EMPTY_BUCKET).is(Items.BUCKET), "empty bucket missing");
        helper.assertTrue(be.getItem(first).isEmpty() && be.getItem(second).isEmpty(), "inputs not used");
        be.setItem(first, new ItemStack(Items.BLAZE_POWDER));
        be.setItem(second, new ItemStack(Items.COAL));
        for (int i = 0; i < 1080; i++)
            dev.oculifelis.ganys.block.MagmaticCentrifugeBlockEntity.serverTick(level, pos, level.getBlockState(pos), be);
        boolean gunpowder = false;
        for (int i = results; i < results + 4; i++) gunpowder |= be.getItem(i).is(Items.GUNPOWDER);
        helper.assertTrue(gunpowder, "reversed inputs did not make gunpowder");
        helper.succeed();
    }

    /** The market stands two blocks tall, sells from the owner's ender chest, banks the payment there, and breaks as one. */
    static void market(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 4));
        dev.oculifelis.ganys.block.MarketBlock block = GanysMachines.MARKET.get();
        BlockState state = block.defaultBlockState();
        level.setBlock(pos, state, 3);
        ServerPlayer owner = FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(UUID.randomUUID(), "ganys_merchant"));
        dev.oculifelis.ganys.block.OnlinePlayers.standIn(owner);
        try {
            block.setPlacedBy(level, pos, state, owner, new ItemStack(block));
            BlockState upper = level.getBlockState(pos.above());
            helper.assertTrue(upper.is(block) && upper.getValue(dev.oculifelis.ganys.block.MarketBlock.HALF)
                    == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER, "market upper half missing");
            if (!(level.getBlockEntity(pos) instanceof dev.oculifelis.ganys.block.MarketBlockEntity market)) {
                helper.fail("market has no block entity");
                return;
            }
            helper.assertTrue(market.isOwner(owner), "placer does not own the market");
            helper.assertTrue(level.getBlockEntity(pos.above()) == null, "upper half has its own block entity");
            // the owner sets the product and price through the ghost slots
            dev.oculifelis.ganys.menu.MarketMenu menu = new dev.oculifelis.ganys.menu.MarketMenu(0, owner.getInventory(), market,
                    new net.minecraft.world.inventory.SimpleContainerData(1) {{ set(0, 1); }});
            menu.setCarried(new ItemStack(Items.DIAMOND));
            menu.clicked(dev.oculifelis.ganys.block.MarketBlockEntity.PRODUCT, 0, net.minecraft.world.inventory.ContainerInput.PICKUP, owner);
            menu.setCarried(new ItemStack(Items.EMERALD, 3));
            menu.clicked(dev.oculifelis.ganys.block.MarketBlockEntity.FIRST_PRICE, 0, net.minecraft.world.inventory.ContainerInput.PICKUP, owner);
            helper.assertTrue(menu.getCarried().getCount() == 3, "ghost slot took the carried stack");
            menu.setCarried(ItemStack.EMPTY);
            helper.assertTrue(market.getItem(dev.oculifelis.ganys.block.MarketBlockEntity.PRODUCT).is(Items.DIAMOND), "product not set");
            helper.assertTrue(market.getItem(dev.oculifelis.ganys.block.MarketBlockEntity.FIRST_PRICE).getCount() == 3, "price not set");
            helper.assertFalse(market.canPlaceItem(dev.oculifelis.ganys.block.MarketBlockEntity.FIRST_PAYMENT, new ItemStack(Items.DIRT)), "market takes the wrong payment");
            owner.getEnderChestInventory().setItem(0, new ItemStack(Items.DIAMOND, 2));
            market.setItem(dev.oculifelis.ganys.block.MarketBlockEntity.FIRST_PAYMENT, new ItemStack(Items.EMERALD, 5));
            BlockState lower = level.getBlockState(pos);
            dev.oculifelis.ganys.block.MarketBlockEntity.serverTick(level, pos, lower, market);
            dev.oculifelis.ganys.block.MarketBlockEntity.serverTick(level, pos, lower, market);
            helper.assertTrue(market.getItem(dev.oculifelis.ganys.block.MarketBlockEntity.PURCHASE).is(Items.DIAMOND), "nothing was sold");
            helper.assertTrue(market.getItem(dev.oculifelis.ganys.block.MarketBlockEntity.FIRST_PAYMENT).getCount() == 2, "payment not taken");
            int diamonds = 0, emeralds = 0;
            for (int i = 0; i < owner.getEnderChestInventory().getContainerSize(); i++) {
                ItemStack s = owner.getEnderChestInventory().getItem(i);
                if (s.is(Items.DIAMOND)) diamonds += s.getCount();
                if (s.is(Items.EMERALD)) emeralds += s.getCount();
            }
            helper.assertTrue(diamonds == 1, "stock not taken from the ender chest");
            helper.assertTrue(emeralds == 3, "payment not banked in the ender chest");
            level.removeBlock(pos, false);
            helper.assertTrue(level.getBlockState(pos.above()).isAir(), "upper half stayed after the lower half broke");
        } finally {
            dev.oculifelis.ganys.block.OnlinePlayers.forget(owner);
        }
        helper.succeed();
    }


    /** Lava touching the infinite water source hardens (sources to obsidian, flowing to cobblestone), and it gives water forever. */
    static void infiniteWaterSource(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(3, 2, 3));
        level.setBlock(pos.east(), Blocks.LAVA.defaultBlockState(), 2);
        level.setBlock(pos.west(), Blocks.LAVA.defaultBlockState().setValue(net.minecraft.world.level.block.LiquidBlock.LEVEL, 2), 2);
        level.setBlock(pos, dev.oculifelis.ganys.GanysEnd.INFINITE_WATER_SOURCE.get().defaultBlockState(), 3);
        helper.assertTrue(level.getBlockState(pos.east()).is(Blocks.OBSIDIAN), "lava source beside the water source did not turn to obsidian");
        helper.assertTrue(level.getBlockState(pos.west()).is(Blocks.COBBLESTONE), "flowing lava beside the water source did not turn to cobblestone");
        var fluids = level.getCapability(Capabilities.Fluid.BLOCK, pos, net.minecraft.core.Direction.UP);
        helper.assertTrue(fluids != null, "water source has no fluid handler");
        for (int round = 0; round < 3; round++) {
            try (net.neoforged.neoforge.transfer.transaction.Transaction tx = net.neoforged.neoforge.transfer.transaction.Transaction.openRoot()) {
                int got = fluids.extract(dev.oculifelis.ganys.block.InfiniteWaterHandler.WATER, 1000, tx);
                helper.assertTrue(got == 1000, "water source gave " + got + " mB instead of a bucket");
                tx.commit();
            }
        }
        try (net.neoforged.neoforge.transfer.transaction.Transaction tx = net.neoforged.neoforge.transfer.transaction.Transaction.openRoot()) {
            helper.assertTrue(fluids.insert(dev.oculifelis.ganys.block.InfiniteWaterHandler.WATER, 1000, tx) == 0, "water source accepts water");
        }
        helper.succeed();
    }

    /** A powered ender toggler opens, the one stacked on it follows, and both close again when the power goes. */
    static void enderToggler(GameTestHelper helper) {
        Block toggler = dev.oculifelis.ganys.GanysEnd.ENDER_TOGGLER.get();
        Block open = dev.oculifelis.ganys.GanysEnd.ENDER_TOGGLER_AIR.get();
        BlockPos low = new BlockPos(2, 1, 2), high = low.above(), power = low.west();
        helper.setBlock(low, toggler);
        helper.setBlock(high, toggler);
        helper.setBlock(power, Blocks.REDSTONE_BLOCK);
        helper.runAfterDelay(8, () -> {
            helper.assertBlockPresent(open, low);
            helper.assertBlockPresent(open, high);
            helper.setBlock(power, Blocks.AIR);
        });
        helper.runAfterDelay(18, () -> {
            helper.assertBlockPresent(toggler, low);
            helper.assertBlockPresent(toggler, high);
            helper.succeed();
        });
    }

    /** Shifters swap the block above them with the receiver's, keep block entity contents, refuse unbreakable blocks, and carry mobs. */
    static void shifters(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos a = helper.absolutePos(new BlockPos(1, 2, 1)), b = helper.absolutePos(new BlockPos(4, 2, 4));
        level.setBlock(a, Blocks.CHEST.defaultBlockState(), 3);
        if (level.getBlockEntity(a) instanceof ChestBlockEntity chest) chest.setItem(0, new ItemStack(Items.DIAMOND, 3));
        helper.assertTrue(dev.oculifelis.ganys.block.ShifterBlockEntity.moveBlock(level, a, b), "chest did not move");
        helper.assertTrue(level.getBlockState(a).isAir(), "chest left behind");
        helper.assertTrue(level.getBlockEntity(b) instanceof ChestBlockEntity moved && moved.getItem(0).is(Items.DIAMOND)
                && moved.getItem(0).getCount() == 3, "chest lost its contents on the way");
        level.setBlock(b, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(a, Blocks.BEDROCK.defaultBlockState(), 3);
        helper.assertFalse(dev.oculifelis.ganys.block.ShifterBlockEntity.moveBlock(level, a, b), "bedrock was shifted");
        level.setBlock(a, Blocks.AIR.defaultBlockState(), 3);
        // a powered block shifter sends the block above it to the receiver's top
        BlockPos s1 = helper.absolutePos(new BlockPos(1, 1, 4)), s2 = helper.absolutePos(new BlockPos(4, 1, 1));
        level.setBlock(s1, dev.oculifelis.ganys.GanysEnd.BLOCK_SHIFTER.get().defaultBlockState(), 3);
        level.setBlock(s2, dev.oculifelis.ganys.GanysEnd.BLOCK_SHIFTER.get().defaultBlockState(), 3);
        level.setBlock(s1.above(), Blocks.STONE.defaultBlockState(), 3);
        if (!(level.getBlockEntity(s1) instanceof dev.oculifelis.ganys.block.ShifterBlockEntity shifter)) {
            helper.fail("shifter has no block entity");
            return;
        }
        shifter.setReceiver(GlobalPos.of(level.dimension(), s2));
        shifter.setPowered(true);
        dev.oculifelis.ganys.block.ShifterBlockEntity.serverTick(level, s1, level.getBlockState(s1), shifter);
        helper.assertTrue(level.getBlockState(s2.above()).is(Blocks.STONE) && level.getBlockState(s1.above()).isAir(), "powered shifter did not send the stone");
        shifter.setPowered(false);
        dev.oculifelis.ganys.block.ShifterBlockEntity.serverTick(level, s1, level.getBlockState(s1), shifter);
        helper.assertTrue(level.getBlockState(s1.above()).is(Blocks.STONE), "unpowered shifter did not pull the stone back");
        level.setBlock(s1.above(), Blocks.AIR.defaultBlockState(), 3);
        // the entity shifter carries a mob
        net.minecraft.world.entity.animal.pig.Pig pig = helper.spawn(net.minecraft.world.entity.EntityTypes.PIG, new BlockPos(1, 2, 1));
        pig.setNoAi(true);
        helper.assertTrue(dev.oculifelis.ganys.block.ShifterBlockEntity.moveEntities(level, a, b), "pig was not shifted");
        helper.assertTrue(pig.blockPosition().equals(b), "pig landed at " + pig.blockPosition() + " instead of " + b);
        pig.discard();
        helper.succeed();
    }

    /** Basic hoppers take only the filtered items, exclusive ones everything else, and the speedy hopper takes anything. */
    static void filteringHoppers(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        String[] names = {"basic", "exclusive", "speedy"};
        Block[] blocks = {dev.oculifelis.ganys.GanysEnd.BASIC_FILTERING_HOPPER.get(), dev.oculifelis.ganys.GanysEnd.EXCLUSIVE_FILTERING_HOPPER.get(),
                dev.oculifelis.ganys.GanysEnd.SPEEDY_HOPPER.get()};
        boolean[][] expect = {{true, false}, {false, true}, {true, true}};
        for (int i = 0; i < blocks.length; i++) {
            BlockPos pos = helper.absolutePos(new BlockPos(1 + 2 * i, 1, 1));
            level.setBlock(pos, blocks[i].defaultBlockState(), 3);
            if (!(level.getBlockEntity(pos) instanceof dev.oculifelis.ganys.block.FilteringHopperBlockEntity hopper)) {
                helper.fail(names[i] + " hopper has no block entity");
                return;
            }
            if (hopper.kind().filters > 0) hopper.filters().setItem(0, new ItemStack(Items.DIAMOND));
            helper.assertTrue(hopper.passes(new ItemStack(Items.DIAMOND)) == expect[i][0], names[i] + " hopper got the filtered item wrong");
            helper.assertTrue(hopper.passes(new ItemStack(Items.DIRT)) == expect[i][1], names[i] + " hopper got an unfiltered item wrong");
            helper.assertTrue(level.getCapability(Capabilities.Item.BLOCK, pos, null) != null, names[i] + " hopper has no item handler");
        }
        helper.succeed();
    }

    /** The binder stands on the face it was placed against and reaches its owner's inventory only while the owner is online. */
    static void inventoryBinder(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(2, 2, 2));
        dev.oculifelis.ganys.block.InventoryBinderBlock block = dev.oculifelis.ganys.GanysEnd.INVENTORY_BINDER.get();
        ServerPlayer owner = FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(UUID.randomUUID(), "ganys_binder"));
        ItemStack stack = new ItemStack(block);
        BlockState state = block.getStateForPlacement(new net.minecraft.world.item.context.BlockPlaceContext(level, owner,
                net.minecraft.world.InteractionHand.MAIN_HAND, stack,
                new BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos), net.minecraft.core.Direction.NORTH, pos.south(), false)));
        helper.assertTrue(state.getValue(dev.oculifelis.ganys.block.InventoryBinderBlock.FACING) == net.minecraft.core.Direction.NORTH,
                "binder placed on a north face does not face north");
        helper.assertTrue(state.getShape(level, pos).bounds().maxZ == 1.0, "north binder does not stand on the south side of its space");
        level.setBlock(pos, state, 3);
        block.setPlacedBy(level, pos, state, owner, stack);
        if (!(level.getBlockEntity(pos) instanceof dev.oculifelis.ganys.block.InventoryBinderBlockEntity binder)) {
            helper.fail("binder has no block entity");
            return;
        }
        helper.assertTrue(owner.getUUID().equals(binder.getOwner()), "placer does not own the binder");
        helper.assertTrue(binder.inventory() == null, "binder reaches an offline owner's inventory");
        dev.oculifelis.ganys.block.OnlinePlayers.standIn(owner);
        try {
            var items = level.getCapability(Capabilities.Item.BLOCK, pos, null);
            helper.assertTrue(items != null && items.size() == 36, "binder does not show the owner's 36 main slots");
            try (net.neoforged.neoforge.transfer.transaction.Transaction tx = net.neoforged.neoforge.transfer.transaction.Transaction.openRoot()) {
                helper.assertTrue(items.insert(net.neoforged.neoforge.transfer.item.ItemResource.of(Items.DIAMOND), 5, tx) == 5, "binder did not take diamonds");
                tx.commit();
            }
            helper.assertTrue(owner.getInventory().countItem(Items.DIAMOND) == 5, "diamonds did not reach the owner");
        } finally {
            dev.oculifelis.ganys.block.OnlinePlayers.forget(owner);
        }
        helper.succeed();
    }

    /** The clock stands two blocks tall, its hands read the 24-hour dial, and the gems wind the day to dusk or back to dawn. */
    static void timeManipulator(GameTestHelper helper) {
        helper.assertTrue(dev.oculifelis.ganys.block.TimeManipulatorBlockEntity.hourAngle(18000) == 0.0F, "midnight hour hand not at the top");
        helper.assertTrue(dev.oculifelis.ganys.block.TimeManipulatorBlockEntity.hourAngle(6000) == 180.0F, "noon hour hand not at the bottom");
        helper.assertTrue(dev.oculifelis.ganys.block.TimeManipulatorBlockEntity.minuteAngle(6000) == 0.0F, "noon minute hand not at the top");
        helper.assertTrue(dev.oculifelis.ganys.block.TimeManipulatorBlockEntity.hourAngle(1500) == 112.5F, "7:30 hour hand wrong");
        helper.assertTrue(dev.oculifelis.ganys.block.TimeManipulatorBlockEntity.minuteAngle(1500) == 180.0F, "7:30 minute hand wrong");
        helper.assertTrue(dev.oculifelis.ganys.block.TimeManipulatorBlockEntity.hourAngle(12500) == 277.5F, "18:30 hour hand wrong");
        helper.assertTrue(dev.oculifelis.ganys.block.TimeManipulatorBlockEntity.minuteAngle(12500) == 180.0F, "18:30 minute hand wrong");
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(4, 1, 2));
        dev.oculifelis.ganys.block.TimeManipulatorBlock block = GanysMachines.TIME_MANIPULATOR.get();
        BlockState state = block.defaultBlockState();
        level.setBlock(pos, state, 3);
        block.setPlacedBy(level, pos, state, null, new ItemStack(block));
        BlockState upper = level.getBlockState(pos.above());
        helper.assertTrue(upper.is(block) && upper.getValue(dev.oculifelis.ganys.block.TimeManipulatorBlock.HALF)
                == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER, "clock upper half missing");
        if (!(level.getBlockEntity(pos) instanceof dev.oculifelis.ganys.block.TimeManipulatorBlockEntity clock)) {
            helper.fail("clock has no block entity");
            return;
        }
        helper.assertTrue(level.getBlockEntity(pos.above()) == null, "upper half has its own block entity");
        helper.assertFalse(clock.infuse(new ItemStack(Items.DIAMOND)), "a diamond winds the clock");
        if (level.dimension() == net.minecraft.world.level.Level.OVERWORLD) {
            var holder = dev.oculifelis.ganys.block.TimeManipulatorBlockEntity.overworldClock(level).orElseThrow();
            long before = level.clockManager().getTotalTicks(holder);
            long day = 5 * 24000L;
            try {
                level.clockManager().setTotalTicks(holder, day + 12400);
                helper.assertTrue(clock.infuse(new ItemStack(GanysMachines.INFUSED_GEM_NIGHT.get())) && clock.advancing(), "night gem did not start the clock");
                for (int i = 0; i < 5; i++)
                    dev.oculifelis.ganys.block.TimeManipulatorBlockEntity.serverTick(level, pos, level.getBlockState(pos), clock);
                helper.assertTrue(level.clockManager().getTotalTicks(holder) == day + 12500, "night gem did not stop at dusk: "
                        + level.clockManager().getTotalTicks(holder));
                helper.assertFalse(clock.active(), "clock still turning after dusk");
                level.clockManager().setTotalTicks(holder, day + 120);
                helper.assertTrue(clock.infuse(new ItemStack(GanysMachines.INFUSED_GEM_DAY.get())) && clock.reverting(), "day gem did not start the clock");
                dev.oculifelis.ganys.block.TimeManipulatorBlockEntity.serverTick(level, pos, level.getBlockState(pos), clock);
                helper.assertTrue(level.clockManager().getTotalTicks(holder) == day + 70, "day gem should turn back 50 ticks");
                for (int i = 0; i < 4; i++)
                    dev.oculifelis.ganys.block.TimeManipulatorBlockEntity.serverTick(level, pos, level.getBlockState(pos), clock);
                helper.assertTrue(level.clockManager().getTotalTicks(holder) == day, "day gem did not stop at dawn of the same day");
                helper.assertFalse(clock.active(), "clock still turning after dawn");
            } finally {
                level.clockManager().setTotalTicks(holder, before);
            }
        }
        level.removeBlock(pos, false);
        helper.assertTrue(level.getBlockState(pos.above()).isAir(), "upper half stayed after the lower half broke");
        helper.succeed();
    }

    /** Turning a feature off in the config fails the load condition its recipes carry. */
    static void featureToggle(GameTestHelper helper) {
        helper.assertTrue(recipes(helper).byKey(recipeKey("white_item_display")).isPresent(), "item display recipe not loaded");
        List<ICondition> conditions;
        try (Reader reader = helper.getLevel().getServer().getResourceManager()
                .getResourceOrThrow(GanysCollection.id("recipe/white_item_display.json")).openAsReader()) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            conditions = ICondition.LIST_CODEC.parse(JsonOps.INSTANCE, json.get("neoforge:conditions")).getOrThrow();
        } catch (Exception e) {
            helper.fail("could not read the recipe conditions: " + e);
            return;
        }
        helper.assertTrue(!conditions.isEmpty(), "recipe carries no load condition");
        var value = GanysConfig.value("item_display");
        try {
            value.set(false);
            helper.assertTrue(conditions.stream().anyMatch(c -> !c.test(ICondition.IContext.EMPTY)), "condition passes with the feature off");
            value.set(true);
            helper.assertFalse(conditions.stream().anyMatch(c -> !c.test(ICondition.IContext.EMPTY)), "condition fails with the feature on");
        } finally {
            value.set(true);
        }
        helper.succeed();
    }

    /** Netherrack cooks into stone on ender pearl fuel, and a four-input recipe matches in any order. */
    static void enderFurnace(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        level.setBlock(pos, GanysWorks.ENDER_FURNACE.get().defaultBlockState(), 3);
        if (!(level.getBlockEntity(pos) instanceof EnderFurnaceBlockEntity furnace)) {
            helper.fail("ender furnace has no block entity");
            return;
        }
        helper.assertTrue(EnderFurnaceFuel.burnTime(new ItemStack(Items.ENDER_PEARL)) == 1600, "ender pearl fuel value wrong");
        helper.assertTrue(EnderFurnaceFuel.burnTime(new ItemStack(Items.COAL)) == 0, "coal burns in the ender furnace");
        furnace.setItem(EnderFurnaceBlockEntity.FUEL, new ItemStack(Items.ENDER_PEARL));
        furnace.setItem(EnderFurnaceBlockEntity.FIRST_INPUT + 2, new ItemStack(Items.NETHERRACK));
        for (int i = 0; i <= EnderFurnaceBlockEntity.COOK_TIME; i++)
            EnderFurnaceBlockEntity.serverTick(level, pos, level.getBlockState(pos), furnace);
        helper.assertTrue(furnace.getItem(EnderFurnaceBlockEntity.OUTPUT).is(Items.STONE), "netherrack did not cook into stone");
        helper.assertTrue(furnace.getItem(EnderFurnaceBlockEntity.FUEL).isEmpty(), "fuel was not used");
        helper.assertTrue(level.getBlockState(pos).getValue(EnderFurnaceBlock.LIT), "furnace not lit while burning");
        ItemStack poison = PotionContents.createItemStack(Items.POTION, Potions.POISON);
        var emerald = EnderFurnaceBlockEntity.recipeFor(level, List.of(poison, new ItemStack(Items.SKELETON_SKULL),
                new ItemStack(Items.GOLD_INGOT), new ItemStack(Items.DIAMOND)));
        helper.assertTrue(emerald.isPresent() && emerald.get().value().result().create().is(Items.EMERALD), "emerald recipe did not match");
        var water = EnderFurnaceBlockEntity.recipeFor(level, List.of(PotionContents.createItemStack(Items.POTION, Potions.WATER),
                new ItemStack(Items.SKELETON_SKULL), new ItemStack(Items.GOLD_INGOT), new ItemStack(Items.DIAMOND)));
        helper.assertTrue(water.isEmpty(), "emerald recipe took the wrong potion");
        helper.succeed();
    }

    /** Work tables keep their grids, drop them when broken, and the dual table holds two grids. */
    static void workTables(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos single = new BlockPos(1, 1, 1);
        BlockPos dual = new BlockPos(3, 1, 1);
        helper.setBlock(single, GanysWorks.WORK_TABLE.get());
        helper.setBlock(dual, GanysWorks.DUAL_WORK_TABLE.get());
        if (!(level.getBlockEntity(helper.absolutePos(single)) instanceof WorkTableBlockEntity one)
                || !(level.getBlockEntity(helper.absolutePos(dual)) instanceof WorkTableBlockEntity two)) {
            helper.fail("work table has no block entity");
            return;
        }
        helper.assertTrue(one.getContainerSize() == 9 && two.getContainerSize() == 18, "wrong grid sizes");
        one.setItem(4, new ItemStack(Items.DIAMOND));
        helper.destroyBlock(single);
        helper.assertItemEntityPresent(Items.DIAMOND);
        ItemStack out = craft(helper, CraftingInput.of(2, 1, List.of(new ItemStack(Items.CRAFTING_TABLE), new ItemStack(Items.CHEST))));
        helper.assertTrue(out.is(GanysWorks.WORK_TABLE_ITEM.get()), "work table recipe missing");
        helper.assertTrue(recipes(helper).byKey(recipeKey("dual_work_table")).isPresent(), "dual work table recipe missing");
        helper.succeed();
    }

    /** The portable dual work table saves its grids into the item. */
    static void portableWorkTable(GameTestHelper helper) {
        ServerPlayer player = holding(helper, new ItemStack(GanysWorks.PORTABLE_DUAL_WORK_TABLE.get()));
        int slot = player.getInventory().getSelectedSlot();
        WorkTableMenu menu = WorkTableMenu.portableServer(1, player.getInventory(), slot);
        helper.assertTrue(menu.portable() && menu.grids() == 2, "portable menu is not a dual table");
        menu.getSlot(11).set(new ItemStack(Items.STICK, 3));
        menu.removed(player);
        ItemStack held = player.getInventory().getItem(slot);
        List<ItemStack> saved = held.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).allItemsCopyStream().toList();
        helper.assertTrue(saved.stream().anyMatch(s -> s.is(Items.STICK) && s.getCount() == 3), "grid was not saved into the item");
        WorkTableMenu again = WorkTableMenu.portableServer(2, player.getInventory(), slot);
        helper.assertTrue(again.getSlot(11).getItem().is(Items.STICK), "grid did not come back on reopening");
        again.removed(player);
        helper.succeed();
    }

    /** The rain detector follows the weather and powers redstone while powered. */
    static void rainDetector(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        boolean raining = level.isRaining();
        level.setBlock(pos, GanysWorks.RAIN_DETECTOR.get().defaultBlockState().setValue(RainDetectorBlock.POWERED, !raining), 3);
        level.getBlockState(pos).tick(level, pos, level.getRandom());
        BlockState state = level.getBlockState(pos);
        helper.assertTrue(state.getValue(RainDetectorBlock.POWERED) == raining, "detector does not follow the weather");
        helper.assertTrue(state.getSignal(level, pos, Direction.UP) == (raining ? 15 : 0), "wrong redstone signal");
        helper.succeed();
    }

    /** Crops grow on fertilised soil, and it drops dirt without silk touch. */
    static void fertilisedSoil(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos soil = helper.absolutePos(new BlockPos(1, 1, 1));
        level.setBlock(soil, GanysWorks.FERTILISED_SOIL.get().defaultBlockState(), 3);
        helper.assertTrue(Blocks.WHEAT.defaultBlockState().canSurvive(level, soil.above()), "wheat cannot grow on fertilised soil");
        List<ItemStack> drops = Block.getDrops(level.getBlockState(soil), level, soil, null);
        helper.assertTrue(drops.size() == 1 && drops.get(0).is(Items.DIRT), "fertilised soil did not drop dirt");
        helper.succeed();
    }

    /** A dense lava cell sets an entity alight; focused cells are counted around a block. */
    static void lavaCells(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos cell = helper.absolutePos(new BlockPos(1, 1, 1));
        level.setBlock(cell, GanysWorks.DENSE_LAVA_CELL.get().defaultBlockState(), 3);
        Cow cow = helper.spawn(EntityTypes.COW, new Vec3(1.5, 2.0, 1.5));
        level.getBlockState(cell).entityInside(level, cell, cow, InsideBlockEffectApplier.NOOP, true);
        helper.assertTrue(cow.isOnFire(), "dense lava cell did not set the cow alight");
        BlockPos middle = helper.absolutePos(new BlockPos(3, 2, 3));
        level.setBlock(middle.east(), GanysWorks.FOCUSED_LAVA_CELL.get().defaultBlockState(), 3);
        level.setBlock(middle.above(), GanysWorks.FOCUSED_LAVA_CELL.get().defaultBlockState(), 3);
        level.setBlock(middle.west(), GanysWorks.DENSE_LAVA_CELL.get().defaultBlockState(), 3);
        helper.assertTrue(FocusedLavaCellBlock.getCellCount(level, middle) == 2, "focused cell count wrong");
        helper.succeed();
    }

    /** The village finder exists with its recipe; using it only searches, so the test world stays as it is. */
    static void villageFinder(GameTestHelper helper) {
        ItemStack finder = new ItemStack(GanysWorks.VILLAGE_FINDER.get());
        helper.assertTrue(finder.getItem() instanceof VillageFinderItem, "village finder has the wrong item class");
        helper.assertTrue(recipes(helper).byKey(recipeKey("village_finder")).isPresent(), "village finder recipe missing");
        helper.succeed();
    }

    /** Wither seeds are added to nether fortress chests. */
    static void witherSeedLoot(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        helper.assertTrue(server.getResourceManager().getResource(GanysCollection.id("loot_modifiers/wither_seeds_from_fortress.json")).isPresent(),
                "fortress loot modifier missing");
        var table = server.reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, GanysCollection.id("chests/wither_seeds")));
        helper.assertTrue(table != net.minecraft.world.level.storage.loot.LootTable.EMPTY, "wither seed table missing");
        helper.succeed();
    }

    private static boolean key(net.minecraft.network.chat.Component c, String suffix) {
        return c.getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents t && t.getKey().endsWith(suffix);
    }

    /** A coal upgrade turns a vanilla spawner into an extended one; tiers go in order and options need free slots. */
    static void extendedSpawner(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(2, 2, 2));
        level.setBlock(pos, Blocks.SPAWNER.defaultBlockState(), 3);
        if (level.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.SpawnerBlockEntity old)
            old.setEntityId(EntityTypes.PIG, level.getRandom());
        ItemStack coal = new ItemStack(GanysMachines.SPAWNER_UPGRADES.get(SpawnerUpgrade.Kind.TIER_0).get());
        helper.assertTrue(SpawnerUpgrade.of(coal) == SpawnerUpgrade.Kind.TIER_0, "upgrade data map missing");
        helper.assertTrue(ExtendedSpawnerBlock.convert(level, pos, null, coal), "coal upgrade did not convert the spawner");
        if (!(level.getBlockEntity(pos) instanceof ExtendedSpawnerBlockEntity be)) {
            helper.fail("extended spawner has no block entity");
            return;
        }
        helper.assertTrue(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(EntityTypes.PIG).equals(be.mob()),
                "converted spawner lost its mob");
        helper.assertTrue(be.slots() == 0 && be.spawnCount() == 4, "tier 0 spawner has the wrong stats");
        helper.assertFalse(be.apply(SpawnerUpgrade.Kind.TIER_2, ItemStack.EMPTY), "tier 2 went on before tier 1");
        helper.assertFalse(be.apply(SpawnerUpgrade.Kind.QUANTITY, ItemStack.EMPTY), "option went on with no free slot");
        helper.assertTrue(be.apply(SpawnerUpgrade.Kind.TIER_1,
                new ItemStack(GanysMachines.SPAWNER_UPGRADES.get(SpawnerUpgrade.Kind.TIER_1).get())), "tier 1 refused");
        helper.assertTrue(be.slots() == 2, "tier 1 does not give 2 slots");
        helper.assertTrue(be.apply(SpawnerUpgrade.Kind.IGNORE_CONDITIONS,
                new ItemStack(GanysMachines.SPAWNER_UPGRADES.get(SpawnerUpgrade.Kind.IGNORE_CONDITIONS).get())), "option refused");
        helper.assertFalse(be.apply(SpawnerUpgrade.Kind.IGNORE_CONDITIONS, ItemStack.EMPTY), "a single option went on twice");
        helper.assertTrue(be.apply(SpawnerUpgrade.Kind.QUANTITY,
                new ItemStack(GanysMachines.SPAWNER_UPGRADES.get(SpawnerUpgrade.Kind.QUANTITY).get())), "quantity refused");
        helper.assertTrue(be.spawnCount() == 5 && be.slotsUsed() == 2, "quantity did not add a spawn");
        helper.assertFalse(be.apply(SpawnerUpgrade.Kind.RANGE, ItemStack.EMPTY), "option went on with every slot used");
        int spawned = 0;
        for (int i = 0; i < 6 && spawned == 0; i++) spawned = be.spawn(level, level.getRandom());
        helper.assertTrue(spawned > 0, "extended spawner spawned nothing");
        helper.assertTrue(recipes(helper).byKey(recipeKey("spawner_upgrade_silky")).isPresent(), "silky upgrade recipe missing");
        helper.succeed();
    }

    /** The skeleton spawners are items that place a skeleton and a wither skeleton. */
    static void skeletonSpawners(GameTestHelper helper) {
        SkeletonSpawnerItem plain = GanysMachines.SKELETON_SPAWNER.get();
        SkeletonSpawnerItem wither = GanysMachines.WITHER_SKELETON_SPAWNER.get();
        helper.assertTrue(plain.type() == EntityTypes.SKELETON && wither.type() == EntityTypes.WITHER_SKELETON, "spawners hold the wrong mobs");
        if (helper.getLevel().getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL) {
            ItemStack stack = new ItemStack(wither);
            ServerPlayer player = holding(helper, stack);
            BlockPos floor = helper.absolutePos(new BlockPos(2, 0, 2));
            wither.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hitTop(floor)));
            helper.assertEntityPresent(EntityTypes.WITHER_SKELETON);
            helper.assertTrue(stack.isEmpty(), "wither skeleton spawner was not used up");
        }
        helper.succeed();
    }

    /** A powered dislocator breaks the block it faces into the chest behind it; a sensitive one waits for its filter. */
    static void dislocators(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos chest = new BlockPos(1, 1, 1);
        BlockPos self = new BlockPos(2, 1, 1);
        BlockPos target = new BlockPos(3, 1, 1);
        helper.setBlock(chest, Blocks.CHEST);
        BlockState state = GanysMachines.DISLOCATOR.get().defaultBlockState().setValue(DislocatorBlock.FACING, Direction.EAST);
        level.setBlock(helper.absolutePos(self), state, 3);
        helper.setBlock(target, Blocks.DIRT);
        if (!(level.getBlockEntity(helper.absolutePos(self)) instanceof DislocatorBlockEntity be)) {
            helper.fail("dislocator has no block entity");
            return;
        }
        be.onRedstone(level, state, true);
        helper.assertTrue(helper.getBlockState(target).isAir(), "dislocator did not break the block");
        helper.assertTrue(level.getBlockEntity(helper.absolutePos(chest)) instanceof ChestBlockEntity c && c.getItem(0).is(Items.DIRT),
                "drop did not go into the chest");
        BlockState sensing = GanysMachines.SENSORING_DISLOCATOR.get().defaultBlockState().setValue(DislocatorBlock.FACING, Direction.EAST);
        level.setBlock(helper.absolutePos(self), sensing, 3);
        helper.setBlock(target, Blocks.STONE);
        if (!(level.getBlockEntity(helper.absolutePos(self)) instanceof DislocatorBlockEntity s)) {
            helper.fail("sensitive dislocator has no block entity");
            return;
        }
        s.setFilter(new ItemStack(Items.DIRT));
        DislocatorBlockEntity.serverTick(level, helper.absolutePos(self), sensing, s);
        helper.assertBlockPresent(Blocks.STONE, target);
        helper.setBlock(target, Blocks.DIRT);
        for (int i = 0; i < 12; i++) DislocatorBlockEntity.serverTick(level, helper.absolutePos(self), sensing, s);
        helper.assertTrue(helper.getBlockState(target).isAir(), "sensitive dislocator ignored its filter block");
        helper.assertTrue(recipes(helper).byKey(recipeKey("cubic_sensoring_dislocator")).isPresent(), "cubic dislocator recipe missing");
        helper.succeed();
    }

    /** Organic items count as matter from the data map (food falls back to its saturation), and 144 matter and coal press a coal block. */
    static void organicMatterCompressor(GameTestHelper helper) {
        helper.assertTrue(OrganicMatter.yield(new ItemStack(Items.CHARCOAL)) == 16, "charcoal yield wrong");
        helper.assertTrue(OrganicMatter.yield(new ItemStack(Items.OAK_LOG)) == 4, "log tag yield wrong");
        helper.assertTrue(OrganicMatter.yield(new ItemStack(GanysSurface.BLOCK_OF_POOP.get())) == 18, "poop block yield wrong");
        helper.assertTrue(OrganicMatter.yield(new ItemStack(Items.BREAD)) > 0, "food fallback gives nothing");
        helper.assertTrue(OrganicMatter.yield(new ItemStack(Items.COBBLESTONE)) == 0, "cobblestone counts as organic");
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
        level.setBlock(pos, GanysMachines.ORGANIC_MATTER_COMPRESSOR.get().defaultBlockState(), 3);
        if (!(level.getBlockEntity(pos) instanceof OrganicMatterCompressorBlockEntity be)) {
            helper.fail("compressor has no block entity");
            return;
        }
        be.setItem(0, new ItemStack(GanysSurface.BLOCK_OF_POOP.get(), 9));
        be.setItem(OrganicMatterCompressorBlockEntity.COAL, new ItemStack(Items.COAL, 2));
        // the height limit reads the position passed in, so run it as if deep underground
        BlockPos deep = new BlockPos(pos.getX(), -60, pos.getZ());
        BlockState state = level.getBlockState(pos);
        for (int i = 0; i < OrganicMatterCompressorBlockEntity.PRESS_TIME + 20; i++)
            OrganicMatterCompressorBlockEntity.serverTick(level, deep, state, be);
        helper.assertTrue(be.getItem(OrganicMatterCompressorBlockEntity.OUTPUT).is(Items.COAL_BLOCK), "no coal block pressed");
        helper.assertTrue(be.getItem(OrganicMatterCompressorBlockEntity.COAL).getCount() == 1, "coal was not used once");
        helper.assertTrue(be.getItem(0).isEmpty(), "matter use wrong");
        be.setItem(0, new ItemStack(GanysSurface.BLOCK_OF_POOP.get(), 9));
        int before = be.getItem(0).getCount();
        OrganicMatterCompressorBlockEntity.serverTick(level, pos.atY(level.getMaxY() - 1), state, be);
        helper.assertTrue(be.getItem(0).getCount() == before, "compressor ran above its height limit");
        helper.succeed();
    }

    /** The horsalyser reads a horse's stats and the gearalyser reads armour and weapons. */
    static void analysers(GameTestHelper helper) {
        var horse = helper.spawn(EntityTypes.HORSE, new Vec3(2.5, 1.0, 2.5));
        var lines = HorsalyserItem.analyse(horse);
        helper.assertTrue(lines.size() == 8 && key(lines.get(0), "header") && key(lines.get(7), "end"), "horsalyser lines wrong");
        var armour = GearalyserItem.stats(new ItemStack(Items.DIAMOND_CHESTPLATE));
        helper.assertTrue(armour.stream().anyMatch(c -> key(c, "armour")
                && ((net.minecraft.network.chat.contents.TranslatableContents) c.getContents()).getArgs()[0].equals(8)), "chestplate armour wrong");
        var sword = GearalyserItem.stats(new ItemStack(Items.DIAMOND_SWORD));
        helper.assertTrue(sword.stream().anyMatch(c -> key(c, "damage")), "sword has no damage line");
        helper.assertTrue(key(GearalyserItem.stats(new ItemStack(Items.STICK)).get(0), "gear"), "stick is not just a gear");
        helper.assertTrue(recipes(helper).byKey(recipeKey("gearalyser")).isPresent()
                && recipes(helper).byKey(recipeKey("horsalyser")).isPresent(), "analyser recipes missing");
        helper.succeed();
    }

    /** A shrub site needs ground, three air above and lava beside it; it grows on tilled netherrack under glowstone. */
    static void witherShrubPatches(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos ground = new BlockPos(2, 1, 2);
        helper.setBlock(ground, Blocks.NETHERRACK);
        helper.assertFalse(WitherShrubFeature.fits(level, helper.absolutePos(ground)), "site fits with no lava");
        helper.setBlock(new BlockPos(3, 1, 2), Blocks.LAVA);
        helper.assertTrue(WitherShrubFeature.fits(level, helper.absolutePos(ground)), "site beside lava does not fit");
        WitherShrubFeature.grow(level, helper.absolutePos(ground), level.getRandom());
        helper.assertBlockPresent(GanysBlocks.TILLED_NETHERRACK.get(), ground);
        helper.assertBlockPresent(GanysBlocks.WITHER_SHRUB.get(), ground.above());
        helper.assertBlockPresent(Blocks.GLOWSTONE, ground.above(2));
        var features = level.registryAccess().lookupOrThrow(Registries.CONFIGURED_FEATURE);
        helper.assertTrue(features.get(ResourceKey.create(Registries.CONFIGURED_FEATURE, GanysCollection.id("wither_shrub_patches"))).isPresent(),
                "wither shrub configured feature missing");
        helper.succeed();
    }

    /** Each wild nether crop is registered, added to the nether biomes, and grows from its own config on a lava-side site. */
    static void netherCropPatches(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var features = level.registryAccess().lookupOrThrow(Registries.CONFIGURED_FEATURE);
        var wastes = level.registryAccess().lookupOrThrow(Registries.BIOME)
                .getOrThrow(net.minecraft.world.level.biome.Biomes.NETHER_WASTES).value();
        helper.setBlock(new BlockPos(2, 1, 1), Blocks.LAVA);
        helper.setBlock(new BlockPos(2, 1, 3), Blocks.LAVA);
        Object[][] crops = {
                {"glowing_reed_patches", new BlockPos(1, 1, 1), GanysBlocks.GLOWING_REED.get(), Blocks.NETHERRACK},
                {"spectre_wheat_patches", new BlockPos(3, 1, 1), GanysBlocks.SPECTRE_WHEAT.get(), GanysBlocks.TILLED_NETHERRACK.get()},
                {"quartz_berry_patches", new BlockPos(1, 1, 3), GanysBlocks.QUARTZ_BERRY_BUSH.get(), GanysBlocks.TILLED_NETHERRACK.get()},
                {"hell_bush_patches", new BlockPos(3, 1, 3), GanysBlocks.HELL_BUSH.get(), GanysBlocks.TILLED_NETHERRACK.get()}};
        for (Object[] c : crops) {
            String name = (String) c[0];
            BlockPos ground = (BlockPos) c[1];
            var key = ResourceKey.create(Registries.CONFIGURED_FEATURE, GanysCollection.id(name));
            var feature = features.get(key);
            helper.assertTrue(feature.isPresent(), name + " configured feature missing");
            helper.assertTrue(feature.get().value().config() instanceof NetherCropFeature.Config, name + " is not a nether crop feature");
            var placed = ResourceKey.create(Registries.PLACED_FEATURE, GanysCollection.id(name));
            helper.assertTrue(wastes.getGenerationSettings().features().stream().anyMatch(set -> set.stream().anyMatch(h -> h.is(placed))),
                    name + " is not in the nether wastes");
            helper.setBlock(ground, Blocks.SOUL_SAND);
            helper.assertTrue(WitherShrubFeature.fits(level, helper.absolutePos(ground)), name + " lava-side site does not fit");
            NetherCropFeature.grow(level, helper.absolutePos(ground), (NetherCropFeature.Config) feature.get().value().config(), level.getRandom());
            helper.assertBlockPresent((Block) c[3], ground);
            helper.assertBlockPresent((Block) c[2], ground.above());
            BlockPos crop = helper.absolutePos(ground.above());
            helper.assertTrue(level.getBlockState(crop).canSurvive(level, crop), name + " crop cannot stay on its site");
        }
        helper.succeed();
    }

    /** Complicated Bees recipes load only when that mod is present. */
    static void compatDataOptional(GameTestHelper helper) {
        boolean bees = net.neoforged.fml.ModList.get().isLoaded("complicated_bees");
        boolean loaded = recipes(helper).byKey(recipeKey("complicated_bees/centrifuge/endium_comb")).isPresent();
        helper.assertTrue(loaded == bees, "endium comb centrifuge recipe should load only with Complicated Bees");
        helper.succeed();
    }

    /**
     * The Silent Gear materials ship as plain data that only Silent Gear reads: each file parses, its ingredient tag
     * holds the Gany's item, and its numbers match the Gany's tool and armour materials.
     */
    static void silentGearMaterials(GameTestHelper helper) {
        var resources = helper.getLevel().getServer().getResourceManager();
        Object[][] materials = {
                {"endium", new ItemStack(GanysItems.ENDIUM_INGOT.get()), dev.oculifelis.ganys.GanysMaterials.ENDIUM,
                        dev.oculifelis.ganys.GanysMaterials.ENDIUM_ARMOR},
                {"blaze", new ItemStack(GanysItems.BLAZE_INGOT.get()), null, dev.oculifelis.ganys.GanysMaterials.BLAZE_ARMOR},
                {"ice", new ItemStack(Items.PACKED_ICE), GanysSurface.ICE, null}};
        for (Object[] m : materials) {
            String name = (String) m[0];
            JsonObject json;
            try (Reader reader = resources.getResourceOrThrow(GanysCollection.id("silentgear_materials/" + name + ".json")).openAsReader()) {
                json = JsonParser.parseReader(reader).getAsJsonObject();
            } catch (Exception e) {
                helper.fail(name + " material could not be read: " + e);
                return;
            }
            String ingredient = json.getAsJsonObject("crafting").get("ingredient").getAsString();
            helper.assertTrue(ingredient.startsWith("#"), name + " ingredient is not a tag");
            var tag = net.minecraft.tags.TagKey.create(Registries.ITEM, net.minecraft.resources.Identifier.parse(ingredient.substring(1)));
            helper.assertTrue(((ItemStack) m[1]).is(tag), name + " ingredient tag does not hold the Gany's item");
            helper.assertTrue(json.getAsJsonObject("display").getAsJsonObject("name").get("translate").getAsString()
                    .equals("material.ganyscollection." + name), name + " has the wrong name key");
            JsonObject main = json.getAsJsonObject("properties").getAsJsonObject("silentgear:main");
            if (m[2] instanceof net.minecraft.world.item.ToolMaterial tool) {
                helper.assertTrue(main.get("durability").getAsInt() == tool.durability(), name + " durability differs");
                helper.assertTrue(main.get("harvest_speed").getAsFloat() == tool.speed(), name + " speed differs");
                helper.assertTrue(main.get("attack_damage").getAsFloat() == tool.attackDamageBonus(), name + " damage differs");
                // Endium tools take no enchantments in the original, so their material carries 0.
                int enchanting = tool == dev.oculifelis.ganys.GanysMaterials.ENDIUM ? 0 : tool.enchantmentValue();
                helper.assertTrue(main.get("enchantment_value").getAsInt() == enchanting, name + " enchantability differs");
            }
            if (m[3] instanceof net.minecraft.world.item.equipment.ArmorMaterial armour) {
                helper.assertTrue(main.get("armor_durability").getAsInt() == armour.durability(), name + " armour durability differs");
                for (var type : net.minecraft.world.item.equipment.ArmorType.values()) {
                    Integer defence = armour.defense().get(type);
                    if (defence == null) continue;
                    String key = "armor/" + type.getName();
                    helper.assertTrue(main.has(key) && main.get(key).getAsInt() == defence, name + " " + key + " differs");
                }
            }
        }
        helper.succeed();
    }
}
