package dev.oculifelis.ganys.item;

import dev.oculifelis.ganys.GanysComponents;
import java.util.List;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.items.IItemHandler;
import javax.annotation.Nullable;

/** Endium bow: while tagged it takes arrows from the tagged inventory before the player's own. */
public class EndiumBowItem extends BowItem {
    public EndiumBowItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return super.isFoil(stack) || GanysComponents.hasTaggedInventory(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        EndiumToolItem.taggedTooltip(stack, tooltip);
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        return false;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack bow = player.getItemInHand(hand);
        // The client can't see the tagged inventory, so a tagged bow always draws; release checks for arrows.
        if (GanysComponents.hasTaggedInventory(bow) && player.getProjectile(bow).isEmpty()) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(bow);
        }
        return super.use(level, player, hand);
    }

    @Override
    public void releaseUsing(ItemStack bow, Level level, LivingEntity entity, int remainingTime) {
        if (!(entity instanceof Player player) || !(level instanceof ServerLevel server)) {
            super.releaseUsing(bow, level, entity, remainingTime);
            return;
        }
        Source source = taggedArrows(bow, server);
        if (source == null) {
            super.releaseUsing(bow, level, entity, remainingTime);
            return;
        }
        int timeHeld = getUseDuration(bow) - remainingTime;
        timeHeld = net.minecraftforge.event.ForgeEventFactory.onArrowLoose(bow, level, player, timeHeld, true);
        if (timeHeld < 0) return;
        float pow = getPowerForTime(timeHeld);
        if (pow < 0.1) return;
        ItemStack arrow = source.handler.getStackInSlot(source.slot).copyWithCount(1);
        ArrowItem arrowItem = (ArrowItem) (arrow.getItem() instanceof ArrowItem a ? a : Items.ARROW);
        boolean infinite = player.getAbilities().instabuild || arrowItem.isInfinite(arrow, bow, player);
        AbstractArrow shot = customArrow(arrowItem.createArrow(level, arrow, player));
        shot.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, pow * 3.0F, 1.0F);
        if (pow == 1.0F) shot.setCritArrow(true);
        int power = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.POWER_ARROWS, bow);
        if (power > 0) shot.setBaseDamage(shot.getBaseDamage() + power * 0.5 + 0.5);
        int punch = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.PUNCH_ARROWS, bow);
        if (punch > 0) shot.setKnockback(punch);
        if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FLAMING_ARROWS, bow) > 0) shot.setSecondsOnFire(100);
        InteractionHand hand = player.getUsedItemHand();
        bow.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        if (infinite) shot.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
        else source.handler.extractItem(source.slot, 1, false);
        level.addFreshEntity(shot);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS,
                1.0F, 1.0F / (level.getRandom().nextFloat() * 0.4F + 1.2F) + pow * 0.5F);
        player.awardStat(Stats.ITEM_USED.get(this));
    }

    private record Source(IItemHandler handler, int slot) {
    }

    /** The first arrow in the tagged inventory, when it is loaded and in this dimension. */
    private static @Nullable Source taggedArrows(ItemStack bow, ServerLevel level) {
        GlobalPos tag = GanysComponents.taggedInventory(bow);
        if (tag == null || tag.dimension() != level.dimension() || !level.isLoaded(tag.pos())) return null;
        var be = level.getBlockEntity(tag.pos());
        IItemHandler handler = be == null ? null : be.getCapability(ForgeCapabilities.ITEM_HANDLER, null).resolve().orElse(null);
        if (handler == null) return null;
        for (int i = 0; i < handler.getSlots(); i++) {
            ItemStack stack = handler.getStackInSlot(i);
            if (!stack.isEmpty() && stack.is(ItemTags.ARROWS)) return new Source(handler, i);
        }
        return null;
    }
}
