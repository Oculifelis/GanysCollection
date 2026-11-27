package dev.oculifelis.ganys.item;

import dev.oculifelis.ganys.SpawnerUpgrade;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/** A spawner upgrade. What it does comes from the spawner_upgrade data map; this class only adds the tooltip. */
public class SpawnerUpgradeItem extends Item {
    public SpawnerUpgradeItem(Properties properties) {
        super(properties);
    }

    public static String tooltipKey(SpawnerUpgrade.Kind kind) {
        return "tooltip.ganyscollection.spawner_upgrade." + switch (kind) {
            case TIER_0 -> "first";
            case TIER_1, TIER_2, TIER_3, TIER_4, TIER_5, TIER_6, TIER_7 -> "plus_two_slots";
            default -> kind.getSerializedName();
        };
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        SpawnerUpgrade.Kind kind = SpawnerUpgrade.of(stack);
        if (kind == null) return;
        tooltip.accept(Component.translatable(tooltipKey(kind)).withStyle(ChatFormatting.GRAY));
        if (kind == SpawnerUpgrade.Kind.TIER_7) {
            tooltip.accept(Component.translatable("tooltip.ganyscollection.spawner_upgrade.up_to_three").withStyle(ChatFormatting.GRAY));
        }
    }
}
