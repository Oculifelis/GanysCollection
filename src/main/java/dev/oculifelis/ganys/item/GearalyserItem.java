package dev.oculifelis.ganys.item;

import dev.oculifelis.ganys.config.GanysConfig;
import dev.oculifelis.ganys.menu.GearalyserMenu;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.enchantment.Enchantable;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.Level;

/** Gany's Surface gearalyser: opens a screen that shows the stats of the tool or armour put in it. */
public class GearalyserItem extends Item {
    public static final Component TITLE = Component.translatable("container.ganyscollection.gearalyser");
    private static final String K = "container.ganyscollection.gearalyser.";

    public GearalyserItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!GanysConfig.enabled("analysers")) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            player.openMenu(new SimpleMenuProvider((id, inv, p) -> new GearalyserMenu(id, inv), TITLE));
        }
        return InteractionResult.SUCCESS;
    }

    private static double attribute(ItemStack stack, Holder<Attribute> attr) {
        double sum = 0;
        ItemAttributeModifiers mods = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        for (ItemAttributeModifiers.Entry e : mods.modifiers()) if (e.attribute().equals(attr)) sum += e.modifier().amount();
        return sum;
    }

    /** The lines the original showed for armour and tools, read from the item's own components. */
    public static List<Component> stats(ItemStack stack) {
        List<Component> lines = new ArrayList<>();
        if (stack.isEmpty()) return lines;
        Enchantable ench = stack.get(DataComponents.ENCHANTABLE);
        int enchantability = ench == null ? 0 : ench.value();
        Component durability = Component.translatable(K + "durability", stack.getMaxDamage() - stack.getDamageValue(), stack.getMaxDamage());
        Equippable eq = stack.get(DataComponents.EQUIPPABLE);
        Tool tool = stack.get(DataComponents.TOOL);
        if (eq != null && eq.slot().isArmor()) {
            lines.add(Component.translatable(K + "enchantability", enchantability));
            if (stack.isDamageableItem()) lines.add(durability);
            lines.add(Component.translatable(K + "armour", (int) attribute(stack, Attributes.ARMOR)));
        } else if (tool != null || stack.has(DataComponents.WEAPON)) {
            if (stack.isDamageableItem()) lines.add(durability);
            float speed = tool == null ? 1.0F : tool.defaultMiningSpeed();
            if (tool != null) for (Tool.Rule r : tool.rules()) if (r.speed().isPresent()) speed = Math.max(speed, r.speed().get());
            lines.add(Component.translatable(K + "efficiency", String.format(Locale.ROOT, "%.1f", speed)));
            lines.add(Component.translatable(K + "damage", String.format(Locale.ROOT, "%.1f", attribute(stack, Attributes.ATTACK_DAMAGE) + 1)));
            lines.add(Component.translatable(K + "enchantability", enchantability));
        } else {
            lines.add(Component.translatable(K + "gear"));
        }
        return lines;
    }
}
