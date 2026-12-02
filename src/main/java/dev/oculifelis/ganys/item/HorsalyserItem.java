package dev.oculifelis.ganys.item;

import dev.oculifelis.ganys.config.GanysConfig;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.AttackEntityEvent;

/** Gany's Surface horsalyser: hitting a horse with it prints the horse's stats instead of hurting it much. */
public class HorsalyserItem extends Item {
    public HorsalyserItem(Properties properties) {
        super(properties);
    }

    private static String format(double value) {
        DecimalFormat f = new DecimalFormat("##.##", DecimalFormatSymbols.getInstance(Locale.ROOT));
        f.setRoundingMode(RoundingMode.DOWN);
        return f.format(value);
    }

    public static List<Component> analyse(AbstractHorse horse) {
        String k = "item.ganyscollection.horsalyser.";
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable(k + "header", horse.getName()));
        Component tamed;
        if (!horse.isTamed()) tamed = Component.translatable(k + "no");
        else {
            LivingEntity owner = horse.getOwner();
            tamed = owner != null ? owner.getName() : Component.translatable(k + "yes");
        }
        lines.add(Component.translatable(k + "tamed", tamed));
        lines.add(Component.translatable(k + "type", horse.getType().getDescription()));
        double jump = horse.getAttributeBaseValue(Attributes.JUMP_STRENGTH);
        lines.add(Component.translatable(k + "jump", format((jump - 0.4F) * (500.0F / 3.0F)) + " %"));
        lines.add(Component.translatable(k + "size", format(horse.getScale() * 100) + " %"));
        double health = horse.getAttributeBaseValue(Attributes.MAX_HEALTH);
        lines.add(Component.translatable(k + "health", format(health) + " (" + (int) health / 2 + " H)"));
        double speed = horse.getAttributeBaseValue(Attributes.MOVEMENT_SPEED);
        lines.add(Component.translatable(k + "speed", format((speed - 0.1125D) * (4000D / 9D)) + " %"));
        lines.add(Component.translatable(k + "end"));
        return lines;
    }

    /** Game event hook: a horsalyser hit on a horse shows its stats, costs 1 durability and deals 1 damage outside creative. */
    public static void attack(AttackEntityEvent event) {
        Player player = event.getEntity();
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof HorsalyserItem) || !(event.getTarget() instanceof AbstractHorse horse)) return;
        if (!GanysConfig.enabled("analysers")) return;
        event.setCanceled(true);
        if (!(player.level() instanceof ServerLevel level)) return;
        analyse(horse).forEach(player::sendSystemMessage);
        if (!player.isCreative()) horse.hurt(level.damageSources().generic(), 1.0F);
        stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(EquipmentSlot.MAINHAND));
    }
}
