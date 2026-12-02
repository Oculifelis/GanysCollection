package dev.oculifelis.ganys.item;

import java.util.List;
import dev.oculifelis.ganys.GanysComponents;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;

/** Remembers the block it was used on, so a shifter can be linked to it. */
public class EnderTagItem extends Item {
    public EnderTagItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!context.getLevel().isClientSide())
            GanysComponents.setTaggedInventory(context.getItemInHand(), GlobalPos.of(context.getLevel().dimension(), context.getClickedPos().immutable()));
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return GanysComponents.hasTaggedInventory(stack) || super.isFoil(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level level, List<Component> tooltip, TooltipFlag flag) {
        GlobalPos tag = GanysComponents.taggedInventory(stack);
        if (tag == null) {
            tooltip.add(Component.translatable("item.ganyscollection.ender_tag.not_tagged").withStyle(ChatFormatting.GRAY));
            return;
        }
        BlockPos pos = tag.pos();
        tooltip.add(Component.translatable("item.ganyscollection.ender_tag.tagged", tag.dimension().location().toString(),
                pos.getX(), pos.getY(), pos.getZ()).withStyle(ChatFormatting.GRAY));
    }
}
