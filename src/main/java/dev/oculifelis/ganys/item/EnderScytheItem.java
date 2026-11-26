package dev.oculifelis.ganys.item;

import dev.oculifelis.ganys.GanysComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;

/** Ender scythe: lightning charges it, and each charged kill drops the victim's head. */
public class EnderScytheItem extends SwordItem {
    public EnderScytheItem(Tier tier, int damage, float speed, Properties properties) {
        super(tier, damage, speed, properties);
    }

    public static int charges(ItemStack stack) {
        return GanysComponents.scytheCharges(stack);
    }

    public static void setCharges(ItemStack stack, int charges) {
        GanysComponents.setScytheCharges(stack, charges);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return super.isFoil(stack) || charges(stack) > 0;
    }

    @Override
    public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ganyscollection.charges", charges(stack)).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        return false;
    }
}
