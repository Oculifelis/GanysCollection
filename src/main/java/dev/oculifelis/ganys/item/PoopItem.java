package dev.oculifelis.ganys.item;

import dev.oculifelis.ganys.entity.ThrownPoop;
import net.minecraft.core.dispenser.AbstractProjectileDispenseBehavior;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Poop and bat poop: thrown like a snowball, and dispensers fling them too. */
public class PoopItem extends Item {
    public PoopItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.NEUTRAL, 0.5F,
                0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
        if (level instanceof ServerLevel server) {
            ThrownPoop poop = new ThrownPoop(server, player, stack);
            poop.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F, 1.0F);
            server.addFreshEntity(poop);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        if (!player.getAbilities().instabuild) stack.shrink(1);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    /** The original dispenser flung poop a little slower and much less straight than a snowball. */
    /** The poop a dispenser fires. */
    public static Projectile projectile(Level level, Position pos, ItemStack stack) {
        return new ThrownPoop(level, pos.x(), pos.y(), pos.z(), stack.copyWithCount(1));
    }

    public static final AbstractProjectileDispenseBehavior DISPENSE = new AbstractProjectileDispenseBehavior() {
        @Override
        protected Projectile getProjectile(Level level, Position pos, ItemStack stack) {
            return projectile(level, pos, stack);
        }

        @Override
        protected float getUncertainty() {
            return 6.0F;
        }

        @Override
        protected float getPower() {
            return 1.1F;
        }
    };
}
