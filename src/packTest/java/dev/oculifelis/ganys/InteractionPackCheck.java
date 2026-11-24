package dev.oculifelis.ganys;

import dev.oculifelis.ganys.block.BlockDetectorBlock;
import dev.oculifelis.ganys.block.BlockDetectorBlockEntity;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.entity.player.BonemealEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

@EventBusSubscriber(modid = "ganyscollection")
public final class InteractionPackCheck {
    @SubscribeEvent
    public static void started(ServerStartedEvent event) throws Exception {
        MinecraftServer server = event.getServer();
        try {
            boolean override = Boolean.getBoolean("ganyscollection.packOverride");
            ServerLevel level = server.getLevel(Level.END);
            BlockPos pos = new BlockPos(4, 160, 4);
            var player = FakePlayerFactory.getMinecraft(level);
            var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
            level.setBlock(pos, GanysBlocks.HELL_BUSH.get().defaultBlockState(), 2);
            check(level.getBlockState(pos).getCloneItemStack(level, pos, false)
                    .is(override ? Items.PUMPKIN_SEEDS : GanysItems.HELL_BUSH_SEEDS.get()), "crop seed");

            level.setBlock(pos, Blocks.WATER.defaultBlockState(), 2);
            level.setBlock(pos.east(), Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL, 3), 2);
            use(level, pos, GanysSurface.ICY_PICKAXE.get());
            check(level.getBlockState(pos).is(override ? Blocks.BLUE_ICE : Blocks.ICE), "source water");
            check(level.getBlockState(pos.east()).is(override ? Blocks.PACKED_ICE : Blocks.WATER), "flowing water");

            for (Direction d : Direction.values()) level.setBlock(pos.relative(d), Blocks.AIR.defaultBlockState(), 2);
            level.setBlock(pos, GanysSurface.BLOCK_DETECTOR.get().defaultBlockState(), 2);
            level.setBlock(pos.east(), Blocks.WATER.defaultBlockState(), 2);
            var detector = (BlockDetectorBlockEntity) level.getBlockEntity(pos);
            check(detects(level, pos, detector, Items.STICK) == override, "new bucket filter");
            check(detects(level, pos, detector, Items.WATER_BUCKET) == !override, "replaced bucket filter");

            level.setBlock(pos, Blocks.GOLD_BLOCK.defaultBlockState(), 2);
            use(level, pos, Items.IRON_HOE);
            check(level.getBlockState(pos).is(GanysBlocks.TILLED_NETHERRACK.get()) == override, "hoe substrate");
            level.setBlock(pos.below(), Blocks.GOLD_BLOCK.defaultBlockState(), 2);
            check(GanysBlocks.HELL_BUSH.get().defaultBlockState().canSurvive(level, pos) == override, "crop soil");
            var shrub = GanysBlocks.WITHER_SHRUB.get().defaultBlockState();
            level.setBlock(pos, shrub, 2);
            var random = RandomSource.create(41);
            for (int n = 0; n < 500 && level.getBlockState(pos).equals(shrub); n++) shrub.randomTick(level, pos, random);
            check(!level.getBlockState(pos).equals(shrub) == override, "wither shrub growth soil");
            level.setBlock(pos.east(), Blocks.GOLD_BLOCK.defaultBlockState(), 2);
            shrub.useWithoutItem(level, player, hit);
            check(level.getBlockState(pos.east()).isAir() == override, "wither shrub harvest");

            level.setBlock(pos, Blocks.GOLD_BLOCK.defaultBlockState(), 2);
            level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), 2);
            NeoForge.EVENT_BUS.post(new BonemealEvent(player, level, pos, level.getBlockState(pos), new ItemStack(Items.BONE_MEAL)));
            check(level.getBlockState(pos.above()).is(GanysBlocks.ENDER_FLOWER.get()) == override, "ender flower bone meal");

            var pod = GanysSurface.WEEPING_POD.get().defaultBlockState().setValue(CocoaBlock.AGE, 0);
            level.setBlock(pos.relative(pod.getValue(CocoaBlock.FACING)), Blocks.OBSIDIAN.defaultBlockState(), 2);
            level.setBlock(pos, pod, 2);
            pod.useItemOn(new ItemStack(Items.FLINT), level, player, InteractionHand.MAIN_HAND, hit);
            check((level.getBlockState(pos).getValue(CocoaBlock.AGE) == 1) == override, "weeping pod fertilizer");
            var mob = EntityType.COW.create(level, EntitySpawnReason.COMMAND);
            var drops = new java.util.ArrayList<net.minecraft.world.entity.item.ItemEntity>();
            NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.living.LivingDropsEvent(
                    mob, level.damageSources().generic(), drops, false));
            check(drops.stream().anyMatch(drop -> drop.getItem().is(Items.PAPER)) == override, "head drop odds");
            var zombieHead = MobHead.of(EntityType.ZOMBIE);
            check(zombieHead.rollBound(0) == 200 && zombieHead.rollBound(1) == 150
                    && zombieHead.rollBound(10) == 50, "legacy head drop odds");
            mob.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.LEATHER_CHESTPLATE));
            check(mob.hurtServer(level, level.damageSources().inFire(), 2) == !override, "fireproof chest armor");

            var wire = GanysSurface.COLOURED_WIRES.get(DyeColor.RED).get();
            level.setBlock(pos.west(), Blocks.COBBLESTONE.defaultBlockState(), 2);
            check(wire.foreign(level.getBlockState(pos.west())) == override, "uncoloured redstone");
            check(wire.canConnectRedstone(wire.defaultBlockState(), level, pos, Direction.EAST) == !override, "uncoloured wire");
            level.setBlock(pos.below(), Blocks.TORCH.defaultBlockState(), 2);
            check(wire.defaultBlockState().canSurvive(level, pos) == override, "wire support");
            Files.writeString(Path.of("interaction-rules.passed"), override ? "override" : "defaults");
        } finally {
            server.halt(false);
        }
    }

    private static void use(ServerLevel level, BlockPos pos, Item item) {
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        item.useOn(new UseOnContext(level, null, InteractionHand.MAIN_HAND, new ItemStack(item), hit) {});
    }

    private static boolean detects(ServerLevel level, BlockPos pos, BlockDetectorBlockEntity detector, Item filter) {
        detector.setFilter(new ItemStack(filter));
        BlockDetectorBlockEntity.serverTick(level, pos, level.getBlockState(pos), detector);
        return level.getBlockState(pos).getValue(BlockDetectorBlock.POWERED);
    }

    private static void check(boolean pass, String name) {
        if (!pass) throw new AssertionError(name);
    }
}
