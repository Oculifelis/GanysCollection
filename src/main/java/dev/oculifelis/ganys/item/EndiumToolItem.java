package dev.oculifelis.ganys.item;

import dev.oculifelis.ganys.GanysComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;

/** Endium pickaxe, axe, shovel and sword: glint and a tooltip while tagged to an inventory, and no enchanting. */
public final class EndiumToolItem {
    private EndiumToolItem() {
    }

    public static boolean tagged(ItemStack stack) {
        return GanysComponents.hasTaggedInventory(stack);
    }

    /** The original's "dim : x, y, z" line, or "not tagged". */
    public static void taggedTooltip(ItemStack stack, List<Component> tooltip) {
        GlobalPos tag = GanysComponents.taggedInventory(stack);
        if (tag == null) {
            tooltip.add(Component.translatable("tooltip.ganyscollection.not_tagged").withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.translatable("tooltip.ganyscollection.tagged", tag.dimension().location().toString(),
                    tag.pos().getX(), tag.pos().getY(), tag.pos().getZ()).withStyle(ChatFormatting.DARK_PURPLE));
        }
    }

    public static class Pickaxe extends PickaxeItem {
        public Pickaxe(Tier tier, int damage, float speed, Properties properties) {
            super(tier, damage, speed, properties);
        }

        @Override
        public boolean isFoil(ItemStack stack) {
            return super.isFoil(stack) || tagged(stack);
        }

        @Override
        public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level level, List<Component> tooltip, TooltipFlag flag) {
            taggedTooltip(stack, tooltip);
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

    public static class Axe extends AxeItem {
        public Axe(Tier tier, float damage, float speed, Properties properties) {
            super(tier, damage, speed, properties);
        }

        @Override
        public boolean isFoil(ItemStack stack) {
            return super.isFoil(stack) || tagged(stack);
        }

        @Override
        public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level level, List<Component> tooltip, TooltipFlag flag) {
            taggedTooltip(stack, tooltip);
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

    public static class Shovel extends ShovelItem {
        public Shovel(Tier tier, float damage, float speed, Properties properties) {
            super(tier, damage, speed, properties);
        }

        @Override
        public boolean isFoil(ItemStack stack) {
            return super.isFoil(stack) || tagged(stack);
        }

        @Override
        public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level level, List<Component> tooltip, TooltipFlag flag) {
            taggedTooltip(stack, tooltip);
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

    public static class Sword extends SwordItem {
        public Sword(Tier tier, int damage, float speed, Properties properties) {
            super(tier, damage, speed, properties);
        }

        @Override
        public boolean isFoil(ItemStack stack) {
            return super.isFoil(stack) || tagged(stack);
        }

        @Override
        public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level level, List<Component> tooltip, TooltipFlag flag) {
            taggedTooltip(stack, tooltip);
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
}
