package dev.oculifelis.ganys.item;

import dev.oculifelis.ganys.config.GanysConfig;
import dev.oculifelis.ganys.menu.GearalyserMenu;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.Level;

/** Gany's Surface gearalyser: opens a screen that shows the stats of the tool or armour put in it. */
public class GearalyserItem extends Item {
    public static final Component TITLE = Component.translatable("container.ganyscollection.gearalyser");
    private static final String K = "container.ganyscollection.gearalyser.";

    public GearalyserItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!GanysConfig.enabled("analysers")) return InteractionResultHolder.pass(held);
        if (!level.isClientSide()) {
            player.openMenu(new SimpleMenuProvider((id, inv, p) -> new GearalyserMenu(id, inv), TITLE));
        }
        return InteractionResultHolder.success(held);
    }

    private static double attribute(ItemStack stack, Attribute attr) {
        double sum = 0;
        for (EquipmentSlot slot : EquipmentSlot.values())
            for (AttributeModifier m : stack.getAttributeModifiers(slot).get(attr))
                if (m.getOperation() == AttributeModifier.Operation.ADDITION) sum += m.getAmount();
        return sum;
    }

    /** The lines the original showed for armour and tools, read from the item's own components. */
    public static List<Component> stats(ItemStack stack) {
        List<Component> lines = new ArrayList<>();
        if (stack.isEmpty()) return lines;
        int enchantability = stack.getEnchantmentValue();
        Component durability = Component.translatable(K + "durability", stack.getMaxDamage() - stack.getDamageValue(), stack.getMaxDamage());
        if (stack.getItem() instanceof ArmorItem) {
            lines.add(Component.translatable(K + "enchantability", enchantability));
            if (stack.isDamageableItem()) lines.add(durability);
            lines.add(Component.translatable(K + "armour", (int) attribute(stack, Attributes.ARMOR)));
        } else if (stack.getItem() instanceof TieredItem || stack.getItem() instanceof TridentItem) {
            if (stack.isDamageableItem()) lines.add(durability);
            float speed = stack.getItem() instanceof DiggerItem d ? d.getTier().getSpeed()
                    : stack.getItem() instanceof SwordItem ? 1.5F : 1.0F;
            lines.add(Component.translatable(K + "efficiency", String.format(Locale.ROOT, "%.1f", speed)));
            lines.add(Component.translatable(K + "damage", String.format(Locale.ROOT, "%.1f", attribute(stack, Attributes.ATTACK_DAMAGE) + 1)));
            lines.add(Component.translatable(K + "enchantability", enchantability));
        } else {
            lines.add(Component.translatable(K + "gear"));
        }
        return lines;
    }
}
