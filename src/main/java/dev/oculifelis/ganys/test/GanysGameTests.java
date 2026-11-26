package dev.oculifelis.ganys.test;

import dev.oculifelis.ganys.GanysCollection;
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
import net.minecraft.core.GlobalPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Zombie;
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
import dev.oculifelis.ganys.GanysEvents;
import dev.oculifelis.ganys.item.PoopItem;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraft.gametest.framework.GameTest;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import dev.oculifelis.ganys.GanysBlocks;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import dev.oculifelis.ganys.GanysSurface;
import dev.oculifelis.ganys.GanysTags;
import dev.oculifelis.ganys.block.HorseArmourStandBlock;
import dev.oculifelis.ganys.block.HorseArmourStandBlockEntity;
import dev.oculifelis.ganys.entity.AnchoredEnderChestMinecart;
import dev.oculifelis.ganys.entity.LightningBall;
import dev.oculifelis.ganys.entity.ThrownPoop;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.level.GameType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayerFactory;

/** Smoke tests run by the GameTest server: each new block or entity places, spawns and keeps its data. */
@GameTestHolder(GanysCollection.MOD_ID)
@PrefixGameTestTemplate(false)
public final class GanysGameTests {
    private GanysGameTests() {
    }

    /** Every block and item registers. */
    @GameTest(template = "empty")
    public static void registriesLoad(GameTestHelper helper) {
        int blocks = 0;
        for (var e : GanysBlocks.BLOCKS.getEntries()) {
            Block b = e.get();
            if (b.defaultBlockState() == null) helper.fail("no default state: " + e.getId());
            blocks++;
        }
        int items = 0;
        for (var e : GanysItems.ITEMS.getEntries()) {
            Item i = e.get();
            if (i == null) helper.fail("missing item: " + e.getId());
            items++;
        }
        if (blocks == 0 || items == 0) helper.fail("nothing registered");
        helper.succeed();
    }

    /** Soul glass places. */
    @GameTest(template = "empty")
    public static void soulGlassPlaces(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, GanysBlocks.SOUL_GLASS.get());
        helper.assertBlockPresent(GanysBlocks.SOUL_GLASS.get(), pos);
        helper.succeed();
    }

    /** Placing the stand fills all four spaces, it keeps a horse armour, and breaking one part takes the rest. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void horseArmourStand(GameTestHelper helper) {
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
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void minecart(GameTestHelper helper) {
        AnchoredEnderChestMinecart cart = helper.spawn(GanysSurface.ANCHORED_ENDER_CHEST_MINECART.get(), new Vec3(2.5, 1.0, 2.5));
        helper.assertTrue(cart.getDisplayBlockState().is(GanysSurface.ANCHORED_ENDER_CHEST.get()), "cart shows the wrong block");
        helper.assertTrue(cart.getContainerSize() == 0 && cart.isEmpty(), "ownerless cart has an inventory");
        helper.assertTrue(cart.getPickResult().is(GanysSurface.ANCHORED_ENDER_CHEST_MINECART_ITEM.get()), "cart picks the wrong item");
        helper.succeed();
    }

    /** Both poops are throwable and their projectile carries the thrown item. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void thrownPoop(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Vec3 at = helper.absoluteVec(new Vec3(2.5, 2.0, 2.5));
        for (var item : List.of(GanysSurface.POOP.get(), GanysSurface.BAT_POOP.get())) {
            if (!(item instanceof PoopItem)) {
                helper.fail(item + " is not throwable");
                return;
            }
            Projectile shot = PoopItem.projectile(level, at, new ItemStack(item));
            helper.assertTrue(shot instanceof ThrownPoop poop && poop.getItem().is(item), "projectile lost the thrown item");
            helper.assertTrue(level.addFreshEntity(shot), "projectile did not spawn");
        }
        helper.succeed();
    }

    /** The lightning ball spawns. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void lightningBall(GameTestHelper helper) {
        LightningBall ball = helper.spawn(GanysSurface.LIGHTNING_BALL.get(), new Vec3(2.5, 3.0, 2.5));
        helper.assertTrue(ball.isAlive(), "lightning ball did not spawn");
        helper.succeed();
    }

    /** The middle of the small test space; item and entity checks look within a few blocks of it. */
    private static final BlockPos CENTRE = new BlockPos(2, 1, 2);

    private static <T extends net.minecraft.world.entity.Entity> List<T> near(GameTestHelper helper, EntityType<T> type) {
        return helper.getEntities(type, CENTRE, 8.0);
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
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void sceptreOfFireCharging(GameTestHelper helper) {
        ItemStack sceptre = new ItemStack(GanysSurface.SCEPTRE_OF_FIRE_CHARGING.get());
        ServerPlayer player = holding(helper, sceptre);
        ItemStack charge = new ItemStack(Items.FIRE_CHARGE);
        player.getInventory().setItem(9, charge);
        sceptre.getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(charge.isEmpty(), "fire charge not spent");
        helper.assertTrue(sceptre.getDamageValue() == 0, "sceptre wore although a fire charge paid");
        List<LargeFireball> shots = near(helper, EntityType.FIREBALL);
        helper.assertTrue(shots.size() == 1, "no fireball");
        shots.forEach(Entity::discard);
        helper.succeed();
    }

    /** The lightning sceptre shoots a lightning ball and wears by one. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void sceptreOfLightning(GameTestHelper helper) {
        ItemStack sceptre = new ItemStack(GanysSurface.SCEPTRE_OF_LIGHTNING.get());
        ServerPlayer player = holding(helper, sceptre);
        sceptre.getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(sceptre.getDamageValue() == 1, "sceptre did not wear");
        List<LightningBall> shots = near(helper, GanysSurface.LIGHTNING_BALL.get());
        helper.assertTrue(shots.size() == 1, "no lightning ball");
        shots.forEach(Entity::discard);
        helper.succeed();
    }

    /** The withering sceptre shoots a blue (dangerous) wither skull and wears by one. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void sceptreOfWithering(GameTestHelper helper) {
        ItemStack sceptre = new ItemStack(GanysSurface.SCEPTRE_OF_WITHERING.get());
        ServerPlayer player = holding(helper, sceptre);
        sceptre.getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(sceptre.getDamageValue() == 1, "sceptre did not wear");
        List<WitherSkull> shots = near(helper, EntityType.WITHER_SKULL);
        helper.assertTrue(shots.size() == 1 && shots.get(0).isDangerous(), "no blue wither skull");
        shots.forEach(Entity::discard);
        helper.succeed();
    }

    /** Hitting a cow takes an egg, removes the cow and drops a cow spawn egg; a wither cannot be concealed. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void sceptreOfConcealment(GameTestHelper helper) {
        ItemStack sceptre = new ItemStack(GanysSurface.SCEPTRE_OF_CONCEALMENT.get());
        ServerPlayer player = holding(helper, sceptre);
        ItemStack egg = new ItemStack(Items.EGG);
        player.getInventory().setItem(9, egg);
        Cow cow = helper.spawn(EntityType.COW, new Vec3(3.5, 1.0, 3.5));
        helper.assertTrue(sceptre.getItem().onLeftClickEntity(sceptre, player, cow), "cow not concealed");
        helper.assertTrue(cow.isRemoved(), "cow still there");
        helper.assertTrue(egg.isEmpty(), "egg not spent");
        helper.assertTrue(sceptre.getDamageValue() == 1, "sceptre did not wear");
        helper.assertItemEntityPresent(Items.COW_SPAWN_EGG, CENTRE, 6.0);
        helper.assertTrue(EntityType.WITHER.builtInRegistryHolder().is(GanysTags.CANNOT_BE_CONCEALED), "wither can be concealed");
        helper.succeed();
    }

    private static BlockHitResult hit(GameTestHelper helper, BlockPos rel, Direction face) {
        BlockPos at = helper.absolutePos(rel);
        return new BlockHitResult(Vec3.atCenterOf(at).relative(face, 0.5), face, at, false);
    }

    /** With no ammo the fire sceptre still shoots and pays with durability. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void sceptreWithoutAmmo(GameTestHelper helper) {
        ItemStack sceptre = new ItemStack(GanysSurface.SCEPTRE_OF_FIRE_CHARGING.get());
        ServerPlayer player = holding(helper, sceptre);
        sceptre.getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(sceptre.getDamageValue() == 1, "sceptre did not wear without ammo");
        List<LargeFireball> shots = near(helper, EntityType.FIREBALL);
        helper.assertTrue(shots.size() == 1, "no fireball without ammo");
        shots.forEach(Entity::discard);
        helper.succeed();
    }

    /** The stand turns away a saddle, takes one horse armour from the hand, gives it back, and drops it when broken. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void horseArmourStandUse(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos main = helper.absolutePos(new BlockPos(3, 1, 2));
        HorseArmourStandBlock block = GanysSurface.HORSE_ARMOUR_STAND.get();
        BlockState placed = block.defaultBlockState().setValue(HorseArmourStandBlock.FACING, Direction.NORTH);
        level.setBlock(main, placed, 3);
        block.setPlacedBy(level, main, placed, null, new ItemStack(block));
        HorseArmourStandBlockEntity stand = (HorseArmourStandBlockEntity) level.getBlockEntity(main);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(main), Direction.NORTH, main, false);
        ServerPlayer player = holding(helper, new ItemStack(Items.SADDLE));
        var r = level.getBlockState(main).use(level, player, InteractionHand.MAIN_HAND, hit);
        helper.assertFalse(r.consumesAction(), "stand took a saddle");
        helper.assertTrue(stand.getArmour().isEmpty() && player.getMainHandItem().is(Items.SADDLE), "saddle went on the stand");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GOLDEN_HORSE_ARMOR, 2));
        r = level.getBlockState(main).use(level, player, InteractionHand.MAIN_HAND, hit);
        helper.assertTrue(r.consumesAction() && stand.getArmour().is(Items.GOLDEN_HORSE_ARMOR), "stand refused golden armour");
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "stand took more than one armour");
        // the off hand tries only the item use, so a full stand's own take-back on the main hand doesn't run
        player.setItemInHand(InteractionHand.OFF_HAND, player.getMainHandItem().copy());
        r = level.getBlockState(main).use(level, player, InteractionHand.OFF_HAND, hit);
        helper.assertFalse(r.consumesAction() || !stand.getArmour().is(Items.GOLDEN_HORSE_ARMOR), "a full stand took a second armour");
        player.getInventory().clearContent();
        level.getBlockState(main).use(level, player, InteractionHand.MAIN_HAND, hit);
        helper.assertTrue(stand.getArmour().isEmpty() && player.getInventory().countItem(Items.GOLDEN_HORSE_ARMOR) == 1,
                "empty hand did not take the armour back");
        stand.setArmour(new ItemStack(Items.IRON_HORSE_ARMOR));
        level.destroyBlock(main, true);
        helper.assertItemEntityPresent(Items.IRON_HORSE_ARMOR, CENTRE, 6.0);
        helper.succeed();
    }

    /** A cart whose owner is offline is an empty, closed inventory that ignores items put in it. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void minecartOwnerOffline(GameTestHelper helper) {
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
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void anchoredChestOwnerOffline(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
        level.setBlock(pos, GanysSurface.ANCHORED_ENDER_CHEST.get().defaultBlockState(), 3);
        AnchoredEnderChestBlockEntity chest = (AnchoredEnderChestBlockEntity) level.getBlockEntity(pos);
        chest.setOwner(UUID.randomUUID());
        helper.assertTrue(chest.ender() == null && chest.getContainerSize() == 0, "offline owner's chest has an inventory");
        helper.assertTrue(GanysEvents.itemHandler(level, pos, null) == null, "offline owner's chest offers an item handler");
        level.destroyBlock(pos, false);
        helper.assertTrue(level.getBlockState(pos).isAir(), "chest did not break");
        helper.succeed();
    }

    /** A chest with no owner (command or structure) belongs to the first player who opens it; later players don't take it. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void anchoredChestClaim(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
        level.setBlock(pos, GanysSurface.ANCHORED_ENDER_CHEST.get().defaultBlockState(), 3);
        AnchoredEnderChestBlockEntity chest = (AnchoredEnderChestBlockEntity) level.getBlockEntity(pos);
        helper.assertTrue(!chest.hasOwner(), "a set chest already has an owner");
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        ServerPlayer first = FakePlayerFactory.getMinecraft(level);
        level.getBlockState(pos).use(level, first, InteractionHand.MAIN_HAND, hit);
        helper.assertTrue(first.getUUID().equals(chest.getOwner()), "the first player to open it did not claim it");
        ServerPlayer second = FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(UUID.randomUUID(), "ganys_second"));
        level.getBlockState(pos).use(level, second, InteractionHand.MAIN_HAND, hit);
        helper.assertTrue(first.getUUID().equals(chest.getOwner()), "a second player took over an owned chest");
        helper.succeed();
    }

    /** The comparator counts the 54 storage slots only: empty reads 0, full reads 15. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void voidCrateComparator(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
        level.setBlock(pos, GanysSurface.VOID_CRATE.get().defaultBlockState(), 3);
        VoidCrateBlockEntity crate = (VoidCrateBlockEntity) level.getBlockEntity(pos);
        int empty = level.getBlockState(pos).getAnalogOutputSignal(level, pos);
        helper.assertTrue(empty == 0, "an empty crate reads " + empty);
        for (int i = 0; i < VoidCrateBlockEntity.STORAGE; i++) crate.setItem(i, new ItemStack(Items.COBBLESTONE, 64));
        int full = level.getBlockState(pos).getAnalogOutputSignal(level, pos);
        helper.assertTrue(full == 15, "a full crate reads " + full);
        crate.setItem(0, new ItemStack(Items.COBBLESTONE, 1));
        int one = level.getBlockState(pos).getAnalogOutputSignal(level, pos);
        helper.assertTrue(one > 0 && one < 15, "a nearly full crate reads " + one);
        helper.succeed();
    }

    /** Hoppers fill the crate's 54 slots, then the overflow is destroyed; breaking it drops what it held. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void voidCrate(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
        level.setBlock(pos, GanysSurface.VOID_CRATE.get().defaultBlockState(), 3);
        VoidCrateBlockEntity crate = (VoidCrateBlockEntity) level.getBlockEntity(pos);
        var handler = GanysEvents.itemHandler(level, pos, null);
        helper.assertTrue(handler != null, "crate has no item handler");
        for (int i = 0; i < VoidCrateBlockEntity.STORAGE; i++) crate.setItem(i, new ItemStack(Items.COBBLESTONE, 64));
        ItemStack left = ItemHandlerHelper.insertItemStacked(handler, new ItemStack(Items.DIRT, 64), false);
        helper.assertTrue(left.isEmpty(), "a full crate refused the overflow");
        helper.assertTrue(crate.getItem(VoidCrateBlockEntity.STORAGE).isEmpty() && crate.countItem(Items.DIRT) == 0, "the void slot kept an item");
        crate.setItem(0, new ItemStack(Items.APPLE));
        level.destroyBlock(pos, true);
        helper.assertItemEntityPresent(Items.APPLE, CENTRE, 6.0);
        helper.assertItemEntityNotPresent(Items.DIRT, CENTRE, 6.0);
        helper.succeed();
    }

    /** Using an item on the soul chest stores it, and breaking the chest drops its contents. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void soulChest(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
        level.setBlock(pos, GanysSurface.SOUL_CHEST.get().defaultBlockState(), 3);
        SoulChestBlockEntity chest = (SoulChestBlockEntity) level.getBlockEntity(pos);
        ServerPlayer player = holding(helper, new ItemStack(Items.STONE, 10));
        level.getBlockState(pos).use(level, player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
        helper.assertTrue(player.getMainHandItem().isEmpty(), "held stack not stored");
        helper.assertTrue(chest.countItem(Items.STONE) == 10, "chest does not hold the stack");
        level.destroyBlock(pos, true);
        helper.assertItemEntityPresent(Items.STONE, CENTRE, 6.0);
        helper.succeed();
    }

    /** An item dropped on the soul chest goes inside. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void soulChestPullsItems(GameTestHelper helper) {
        BlockPos rel = new BlockPos(2, 1, 2);
        helper.setBlock(rel, GanysSurface.SOUL_CHEST.get());
        helper.spawnItem(Items.APPLE, 2.5F, 1.9F, 2.5F);
        helper.succeedWhen(() -> helper.assertTrue(
                ((SoulChestBlockEntity) helper.getBlockEntity(rel)).countItem(Items.APPLE) == 1, "apple not pulled in"));
    }

    /** A dispenser at (1,1,3) facing east, loaded with the stack and powered from the west. */
    private static DispenserBlockEntity dispenser(GameTestHelper helper, ItemStack stack) {
        BlockPos rel = new BlockPos(1, 1, 3);
        helper.setBlock(rel, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.EAST));
        DispenserBlockEntity d = ((DispenserBlockEntity) helper.getBlockEntity(rel));
        d.setItem(0, stack);
        helper.setBlock(new BlockPos(0, 1, 3), Blocks.REDSTONE_BLOCK);
        return d;
    }

    /** A dispensed infinite bucket places water and stays in the dispenser. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void dispenseInfiniteBucket(GameTestHelper helper) {
        DispenserBlockEntity d = dispenser(helper, new ItemStack(GanysItems.INFINITE_BUCKET.get()));
        BlockPos target = helper.absolutePos(new BlockPos(2, 1, 3));
        helper.succeedWhen(() -> {
            helper.assertTrue(helper.getLevel().getFluidState(target).is(Fluids.WATER), "no water placed");
            helper.assertTrue(d.getItem(0).is(GanysItems.INFINITE_BUCKET.get()), "bucket left the dispenser");
        });
    }

    /** A dispensed bottomless bucket deletes the water source in front and stays in the dispenser. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void dispenseBottomlessBucket(GameTestHelper helper) {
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
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void dispenseGhastTear(GameTestHelper helper) {
        helper.setBlock(new BlockPos(3, 1, 3), Blocks.OBSIDIAN);
        DispenserBlockEntity d = dispenser(helper, new ItemStack(Items.GHAST_TEAR));
        helper.succeedWhen(() -> {
            helper.assertBlockPresent(GanysSurface.WEEPING_POD.get(), new BlockPos(2, 1, 3));
            helper.assertTrue(d.getItem(0).isEmpty(), "ghast tear not used");
        });
    }

    /** Dispensers throw poop. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void dispensePoop(GameTestHelper helper) {
        dispenser(helper, new ItemStack(GanysSurface.BAT_POOP.get()));
        helper.succeedWhen(() -> helper.assertEntityPresent(GanysSurface.THROWN_POOP.get()));
    }

    /** A dispenser fires the fire sceptre and wears it by one. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void dispenseFireSceptre(GameTestHelper helper) {
        DispenserBlockEntity d = dispenser(helper, new ItemStack(GanysSurface.SCEPTRE_OF_FIRE_CHARGING.get()));
        helper.succeedWhen(() -> {
            List<LargeFireball> shots = near(helper, EntityType.FIREBALL);
            shots.forEach(Entity::discard);
            helper.assertTrue(shots.size() == 1, "no fireball");
            helper.assertTrue(d.getItem(0).getDamageValue() == 1, "dispensed sceptre did not wear");
        });
    }

    /** A sceptre on its last use still fires from a dispenser, then breaks. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void dispenseSceptreBreaks(GameTestHelper helper) {
        ItemStack sceptre = new ItemStack(GanysSurface.SCEPTRE_OF_LIGHTNING.get());
        sceptre.setDamageValue(sceptre.getMaxDamage() - 1);
        DispenserBlockEntity d = dispenser(helper, sceptre);
        helper.succeedWhen(() -> {
            List<LightningBall> shots = near(helper, GanysSurface.LIGHTNING_BALL.get());
            shots.forEach(Entity::discard);
            helper.assertTrue(shots.size() == 1, "no lightning ball");
            helper.assertTrue(d.getItem(0).isEmpty(), "worn out sceptre did not break");
        });
    }

    /** The detector keeps one item as its filter and powers on when a neighbour matches it. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void blockDetector(GameTestHelper helper) {
        BlockPos rel = new BlockPos(2, 1, 2);
        helper.setBlock(rel, GanysSurface.BLOCK_DETECTOR.get());
        BlockDetectorBlockEntity detector = ((BlockDetectorBlockEntity) helper.getBlockEntity(rel));
        detector.setFilter(new ItemStack(Items.GOLD_BLOCK, 5));
        helper.assertTrue(detector.filter().getCount() == 1, "filter kept a whole stack");
        helper.setBlock(new BlockPos(3, 1, 2), Blocks.GOLD_BLOCK);
        helper.succeedWhen(() -> helper.assertBlockProperty(rel, BlockDetectorBlock.POWERED, true));
    }

    /** The inverted lamp goes dark when powered and lights again once the power is gone. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void invertedLamp(GameTestHelper helper) {
        BlockPos rel = new BlockPos(2, 1, 2);
        helper.setBlock(rel, GanysSurface.INVERTED_REDSTONE_LAMP.get().defaultBlockState().setValue(InvertedLampBlock.LIT, true));
        helper.setBlock(new BlockPos(3, 1, 2), Blocks.REDSTONE_BLOCK);
        helper.assertBlockProperty(rel, InvertedLampBlock.LIT, false);
        helper.setBlock(new BlockPos(3, 1, 2), Blocks.AIR);
        helper.succeedWhen(() -> helper.assertBlockProperty(rel, InvertedLampBlock.LIT, true));
    }

    /** The wrench turns a log Y, X, Z and back to Y. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void woodenWrench(GameTestHelper helper) {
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
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void icyPickaxe(GameTestHelper helper) {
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
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void tilledNetherrack(GameTestHelper helper) {
        BlockPos rel = new BlockPos(2, 1, 2);
        helper.setBlock(rel, Blocks.NETHERRACK);
        ItemStack hoe = new ItemStack(Items.IRON_HOE);
        ServerPlayer player = holding(helper, hoe);
        hoe.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit(helper, rel, Direction.UP)));
        helper.assertBlockPresent(GanysBlocks.TILLED_NETHERRACK.get(), rel);
        helper.succeed();
    }

    /** The chocolate cake feeds six slices, then is gone. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void chocolateCake(GameTestHelper helper) {
        BlockPos rel = new BlockPos(2, 1, 2);
        helper.setBlock(rel, GanysSurface.CHOCOLATE_CAKE.get());
        ServerPlayer player = holding(helper, ItemStack.EMPTY);
        player.getFoodData().setFoodLevel(0);
        ServerLevel level = helper.getLevel();
        BlockPos at = helper.absolutePos(rel);
        for (int i = 0; i < 6; i++) {
            helper.assertBlockPresent(GanysSurface.CHOCOLATE_CAKE.get(), rel);
            level.getBlockState(at).use(level, player, InteractionHand.MAIN_HAND, hit(helper, rel, Direction.UP));
        }
        helper.assertTrue(level.getBlockState(at).isAir(), "cake left after six slices");
        helper.assertTrue(player.getFoodData().getFoodLevel() > 0, "cake did not feed");
        helper.succeed();
    }

    /** Two blaze blocks under a carved pumpkin make a blaze golem. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void blazeGolem(GameTestHelper helper) {
        helper.setBlock(new BlockPos(2, 1, 2), GanysBlocks.BLAZE_BLOCK.get());
        helper.setBlock(new BlockPos(2, 2, 2), GanysBlocks.BLAZE_BLOCK.get());
        helper.setBlock(new BlockPos(2, 3, 2), Blocks.CARVED_PUMPKIN);
        helper.succeedWhen(() -> {
            helper.assertEntityPresent(GanysSurface.BLAZE_GOLEM.get());
            helper.assertBlockNotPresent(GanysBlocks.BLAZE_BLOCK.get(), new BlockPos(2, 1, 2));
        });
    }

    /** A pod planted on obsidian grows one stage per living soul, and bone meal does nothing. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void weepingPod(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        helper.setBlock(new BlockPos(3, 1, 2), Blocks.OBSIDIAN);
        BlockPos at = helper.absolutePos(new BlockPos(2, 1, 2));
        helper.assertTrue(WeepingPodBlock.plant(level, at, Direction.EAST), "pod not planted on obsidian");
        helper.assertFalse(WeepingPodBlock.plant(level, helper.absolutePos(new BlockPos(2, 1, 4)), Direction.EAST), "pod planted on air");
        ItemStack soul = new ItemStack(GanysSurface.LIVING_SOUL.get(), 2);
        ServerPlayer player = holding(helper, soul);
        level.getBlockState(at).use(level, player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false));
        helper.assertBlockProperty(new BlockPos(2, 1, 2), WeepingPodBlock.AGE, 1);
        helper.assertTrue(soul.getCount() == 1, "living soul not spent");
        helper.assertFalse(GanysSurface.WEEPING_POD.get().isValidBonemealTarget(level, at, level.getBlockState(at), false), "bone meal grows the pod");
        helper.succeed();
    }

    /** The endium chestplate stops fire and lava damage, not other damage. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void endiumChestplate(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(2.5, 1.0, 2.5));
        zombie.setItemSlot(EquipmentSlot.CHEST, new ItemStack(GanysItems.ENDIUM_CHESTPLATE.get()));
        float full = zombie.getHealth();
        zombie.hurt(level.damageSources().inFire(), 4.0F);
        zombie.hurt(level.damageSources().lava(), 4.0F);
        helper.assertTrue(zombie.getHealth() == full, "fire hurt a zombie in an endium chestplate");
        zombie.invulnerableTime = 0;
        zombie.hurt(level.damageSources().generic(), 4.0F);
        helper.assertTrue(zombie.getHealth() < full, "endium chestplate stopped plain damage");
        helper.succeed();
    }

    /** Breaking a block with a tagged endium pickaxe sends the drop into the tagged chest. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void taggedInventory(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos chest = new BlockPos(1, 1, 1);
        BlockPos stone = new BlockPos(3, 1, 3);
        helper.setBlock(chest, Blocks.CHEST);
        helper.setBlock(stone, Blocks.STONE);
        ItemStack pick = new ItemStack(GanysItems.ENDIUM_PICKAXE.get());
        GanysComponents.setTaggedInventory(pick, GlobalPos.of(level.dimension(), helper.absolutePos(chest)));
        ServerPlayer player = holding(helper, pick);
        player.gameMode.destroyBlock(helper.absolutePos(stone));
        helper.assertBlockNotPresent(Blocks.STONE, stone);
        ChestBlockEntity box = ((ChestBlockEntity) helper.getBlockEntity(chest));
        helper.assertTrue(box.countItem(Items.COBBLESTONE) == 1, "drop did not go to the tagged chest");
        helper.assertItemEntityNotPresent(Items.COBBLESTONE, CENTRE, 6.0);
        helper.succeed();
    }

    /** A powered slow rail holds a fast cart to a crawl without stopping it. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void slowRail(GameTestHelper helper) {
        for (int x = 1; x <= 5; x++) {
            helper.setBlock(new BlockPos(x, 0, 2), Blocks.REDSTONE_BLOCK);
            helper.setBlock(new BlockPos(x, 1, 2), GanysSurface.SLOW_RAIL.get().defaultBlockState()
                    .setValue(PoweredRailBlock.SHAPE, RailShape.EAST_WEST));
        }
        Entity cart = helper.spawn(EntityType.MINECART, new Vec3(1.5, 1.1, 2.5));
        cart.setDeltaMovement(0.6, 0.0, 0.0);
        helper.runAfterDelay(6, () -> {
            Vec3 v = cart.getDeltaMovement();
            double h = Math.sqrt(v.x * v.x + v.z * v.z);
            helper.assertTrue(h <= SlowRailBlock.MAX_SPEED + 1.0E-3 && h > 0.0, "cart speed " + h);
            helper.succeed();
        });
    }

    /** Landing on a cushion takes 20 blocks off the fall. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void cushion(GameTestHelper helper) {
        helper.setBlock(new BlockPos(2, 0, 2), Blocks.STONE);
        helper.setBlock(new BlockPos(2, 1, 2), GanysSurface.CUSHION.get());
        helper.setBlock(new BlockPos(4, 1, 4), Blocks.STONE);
        Cow soft = helper.spawnWithNoFreeWill(EntityType.COW, new Vec3(2.5, 2.3, 2.5));
        Cow hard = helper.spawnWithNoFreeWill(EntityType.COW, new Vec3(4.5, 2.3, 4.5));
        soft.fallDistance = 22; // 1.21.1 adds the last drop before fallOn, so 23 lands at 3.4 blocks and hurts
        hard.fallDistance = 8;
        helper.succeedWhen(() -> {
            helper.assertTrue(soft.onGround() && hard.onGround(), "cows still falling");
            helper.assertTrue(hard.getHealth() < hard.getMaxHealth(), "control cow took no fall damage");
            helper.assertTrue(soft.getHealth() == soft.getMaxHealth(), "cushion did not soften the fall");
        });
    }

    /** Soul TNT reads its fuse, blast and slowness from the data map. */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void soulTntData(GameTestHelper helper) {
        SoulTnt t = SoulTnt.of(GanysSurface.SOUL_TNT.get());
        helper.assertTrue(t != null && t.fuse() == 80 && t.power() == 4.0F && t.slowAmplifier() == 2, "soul tnt data map not loaded");
        helper.succeed();
    }
}
