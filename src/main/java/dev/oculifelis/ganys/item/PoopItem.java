package dev.oculifelis.ganys.item;

import dev.oculifelis.ganys.entity.ThrownPoop;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.Level;

/** Poop and bat poop: thrown like a snowball, and dispensers fling them too. */
public class PoopItem extends Item implements ProjectileItem {
    public PoopItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.NEUTRAL, 0.5F,
                0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
        if (level instanceof ServerLevel server)
            Projectile.spawnProjectileFromRotation(ThrownPoop::new, server, stack, player, 0.0F, 1.5F, 1.0F);
        player.awardStat(Stats.ITEM_USED.get(this));
        stack.consume(1, player);
        return InteractionResult.SUCCESS;
    }

    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        return new ThrownPoop(level, pos.x(), pos.y(), pos.z(), stack);
    }

    /** The original dispenser flung poop a little slower and much less straight than a snowball. */
    @Override
    public DispenseConfig createDispenseConfig() {
        return DispenseConfig.builder().power(1.1F).uncertainty(6.0F).build();
    }
}
