package dev.oculifelis.ganys.item;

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
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;

/** Remembers the block it was used on, so a shifter can be linked to it. */
public class EnderTagItem extends Item {
    public EnderTagItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!context.getLevel().isClientSide())
            context.getItemInHand().set(GanysComponents.TAGGED_INVENTORY.get(), GlobalPos.of(context.getLevel().dimension(), context.getClickedPos().immutable()));
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return stack.has(GanysComponents.TAGGED_INVENTORY.get()) || super.isFoil(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        GlobalPos tag = stack.get(GanysComponents.TAGGED_INVENTORY.get());
        if (tag == null) {
            tooltip.accept(Component.translatable("item.ganyscollection.ender_tag.not_tagged").withStyle(ChatFormatting.GRAY));
            return;
        }
        BlockPos pos = tag.pos();
        tooltip.accept(Component.translatable("item.ganyscollection.ender_tag.tagged", tag.dimension().identifier().toString(),
                pos.getX(), pos.getY(), pos.getZ()).withStyle(ChatFormatting.GRAY));
    }
}
