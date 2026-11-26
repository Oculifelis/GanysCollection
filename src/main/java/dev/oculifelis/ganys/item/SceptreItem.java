package dev.oculifelis.ganys.item;

import dev.oculifelis.ganys.GanysTags;
import dev.oculifelis.ganys.SceptreStats;
import dev.oculifelis.ganys.entity.LightningBall;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayerFactory;

/**
 * The four sceptres. Fire charging shoots a ghast fireball (spending a fire charge instead of durability when it has one),
 * lightning shoots a lightning ball, withering shoots a blue wither skull, and concealment turns a grown mob it hits into
 * its spawn egg for one egg. Numbers and ammo are in the sceptre item data map; repair items are item tags.
 */
public class SceptreItem extends Item {
    public enum Kind { FIRE_CHARGING, LIGHTNING, CONCEALMENT, WITHERING }

    private final Kind kind;
    private final TagKey<Item> repairs;

    public SceptreItem(Kind kind, TagKey<Item> repairs, Properties properties) {
        super(properties);
        this.kind = kind;
        this.repairs = repairs;
    }

    @Override
    public int getEnchantmentValue() {
        return 22;
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
        return repair.is(repairs);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    public Kind kind() {
        return kind;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (kind == Kind.CONCEALMENT) return InteractionResultHolder.pass(stack);
        SceptreStats stats = SceptreStats.of(this);
        if (level instanceof ServerLevel server) {
            boolean paid = stats.ammoSavesDurability() && takeAmmo(player, stats);
            Vec3 look = player.getLookAngle();
            switch (kind) {
                case FIRE_CHARGING -> {
                    LargeFireball ball = new LargeFireball(server, player, look.x, look.y, look.z, stats.explosionPower());
                    aim(ball, player, look, stats.speed());
                    server.addFreshEntity(ball);
                    server.levelEvent(null, LevelEvent.SOUND_GHAST_FIREBALL, player.blockPosition(), 0);
                }
                case WITHERING -> {
                    WitherSkull skull = new WitherSkull(server, player, look.x, look.y, look.z);
                    skull.setDangerous(true);
                    aim(skull, player, look, stats.speed());
                    server.addFreshEntity(skull);
                    server.levelEvent(null, LevelEvent.SOUND_WITHER_BOSS_SHOOT, player.blockPosition(), 0);
                }
                default -> {
                    LightningBall ball = new LightningBall(server, player);
                    ball.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, stats.speed(), 1.0F);
                    server.addFreshEntity(ball);
                }
            }
            if (!paid) stack.hurtAndBreak(1, player, e -> e.broadcastBreakEvent(hand));
        }
        if (stats.cooldown() > 0) player.getCooldowns().addCooldown(this, stats.cooldown());
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    /** Concealment: a hit on a grown mob that has a spawn egg takes one egg and leaves that mob's spawn egg in its place. */
    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (kind != Kind.CONCEALMENT || !(entity instanceof LivingEntity target) || target.isBaby() || !canConceal(target)) return false;
        SceptreStats stats = SceptreStats.of(this);
        if (!(player.level() instanceof ServerLevel server)) return hasAmmo(player, stats);
        if (!takeAmmo(player, stats)) return false;
        SpawnEggItem egg = SpawnEggItem.byId(target.getType());
        if (egg != null) target.spawnAtLocation(new ItemStack(egg), 1.0F);
        server.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.ILLUSIONER_MIRROR_MOVE, player.getSoundSource(),
                1.5F, server.getRandom().nextFloat() * 0.1F + 0.9F);
        target.discard();
        stack.hurtAndBreak(1, player, e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));
        return true;
    }

    /** A mob can be concealed when it has a spawn egg and is not in the cannot_be_concealed entity type tag. */
    public static boolean canConceal(LivingEntity target) {
        return !target.getType().is(GanysTags.CANNOT_BE_CONCEALED) && SpawnEggItem.byId(target.getType()) != null;
    }

    private static boolean hasAmmo(Player player, SceptreStats stats) {
        if (stats.ammo().isEmpty()) return true;
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++)
            if (inv.getItem(i).is(stats.ammo().get())) return true;
        return false;
    }

    /** Takes one ammo item; true when there was one (or the sceptre needs none). */
    private static boolean takeAmmo(Player player, SceptreStats stats) {
        if (stats.ammo().isEmpty()) return true;
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(stats.ammo().get())) {
                s.shrink(1);
                return true;
            }
        }
        return false;
    }

    /** As in the original: one block along the look, a block above the feet, flying at the set acceleration. */
    private static void aim(AbstractHurtingProjectile shot, Entity from, Vec3 look, float speed) {
        shot.setPos(from.getX() + look.x, from.getY() + look.y + 1.0, from.getZ() + look.z);
        accelerate(shot, look, speed);
    }

    /** The push per tick: the shot's direction scaled to the set speed, as acceleration power did on newer versions. */
    private static void accelerate(AbstractHurtingProjectile shot, Vec3 dir, float speed) {
        double len = dir.length();
        if (len == 0.0) return;
        shot.xPower = dir.x / len * speed;
        shot.yPower = dir.y / len * speed;
        shot.zPower = dir.z / len * speed;
    }

    /** Dispensers fire the projectile sceptres straight out of their face and wear them as a use would. */
    public static final DispenseItemBehavior DISPENSE = new DefaultDispenseItemBehavior() {
        @Override
        protected ItemStack execute(BlockSource source, ItemStack stack) {
            if (!(stack.getItem() instanceof SceptreItem sceptre) || sceptre.kind == Kind.CONCEALMENT) return super.execute(source, stack);
            ServerLevel level = source.getLevel();
            Direction face = source.getBlockState().getValue(DispenserBlock.FACING);
            Position at = DispenserBlock.getDispensePosition(source);
            Vec3 dir = new Vec3(face.getStepX(), face.getStepY(), face.getStepZ());
            SceptreStats stats = SceptreStats.of(sceptre);
            Projectile shot;
            if (sceptre.kind == Kind.LIGHTNING) {
                LightningBall ball = new LightningBall(level, at.x(), at.y(), at.z());
                ball.shoot(dir.x, dir.y + 0.1, dir.z, 1.1F, 6.0F);
                shot = ball;
            } else {
                var fake = FakePlayerFactory.getMinecraft(level);
                AbstractHurtingProjectile p = sceptre.kind == Kind.FIRE_CHARGING
                        ? new LargeFireball(level, fake, dir.x, dir.y, dir.z, stats.explosionPower()) : witherSkull(level, fake, dir);
                p.setOwner(null);
                p.setPos(at.x() + dir.x * 0.3, at.y() + dir.y * 0.3, at.z() + dir.z * 0.3);
                accelerate(p, dir, stats.speed());
                shot = p;
                level.levelEvent(sceptre.kind == Kind.FIRE_CHARGING ? LevelEvent.SOUND_GHAST_FIREBALL : LevelEvent.SOUND_WITHER_BOSS_SHOOT,
                        source.getPos(), 0);
            }
            level.addFreshEntity(shot);
            if (stack.hurt(1, level.getRandom(), null)) stack.shrink(1);
            return stack;
        }
    };

    private static WitherSkull witherSkull(ServerLevel level, LivingEntity owner, Vec3 dir) {
        WitherSkull skull = new WitherSkull(level, owner, dir.x, dir.y, dir.z);
        skull.setDangerous(true);
        return skull;
    }
}
