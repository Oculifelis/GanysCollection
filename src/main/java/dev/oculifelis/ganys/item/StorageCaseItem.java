package dev.oculifelis.ganys.item;

import dev.oculifelis.ganys.GanysComponents;
import dev.oculifelis.ganys.GanysSurface;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jspecify.annotations.Nullable;

/** A case packed with eight of one item. Cases can hold cases; the name and tooltip show the item at the bottom. */
public class StorageCaseItem extends Item {
    public static final int PER_CASE = 8;

    public StorageCaseItem(Properties properties) {
        super(properties);
    }

    public static @Nullable ItemStack stored(ItemStack stack) {
        ItemStackTemplate t = stack.get(GanysComponents.STORED_ITEM.get());
        return t == null ? null : t.create();
    }

    public static ItemStack of(ItemStack contents) {
        ItemStack stack = new ItemStack(GanysSurface.STORAGE_CASE.get());
        stack.set(GanysComponents.STORED_ITEM.get(), ItemStackTemplate.fromNonEmptyStack(contents.copyWithCount(1)));
        return stack;
    }

    /** How many cases deep the innermost item sits (0 for an empty case). */
    public static int depth(ItemStack stack) {
        int depth = 0;
        ItemStack s = stack;
        while (s != null && s.getItem() instanceof StorageCaseItem) {
            s = stored(s);
            if (s == null || s.isEmpty()) break;
            depth++;
        }
        return depth;
    }

    public static @Nullable ItemStack innermost(ItemStack stack) {
        ItemStack s = stack, inner = null;
        while (s != null && s.getItem() instanceof StorageCaseItem) {
            s = stored(s);
            if (s != null && !s.isEmpty()) inner = s;
        }
        return inner;
    }

    @Override
    public Component getName(ItemStack stack) {
        ItemStack inner = innermost(stack);
        return inner == null ? super.getName(stack) : Component.translatable(getDescriptionId() + ".of", inner.getHoverName());
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip,
                                TooltipFlag flag) {
        ItemStack inner = innermost(stack);
        if (inner == null) return;
        long count = (long) Math.pow(PER_CASE, depth(stack));
        tooltip.accept(Component.literal(count + "x ").append(inner.getHoverName()).withStyle(ChatFormatting.GRAY));
    }
}
