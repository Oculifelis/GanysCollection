package dev.oculifelis.ganys.item;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** A cup of tea: drunk in 1.75 seconds, clears its listed effects before its own effects land. */
public class TeaItem extends Item {
    private final Supplier<? extends Item> container;
    private final List<MobEffect> clears;

    public TeaItem(Supplier<? extends Item> container, List<MobEffect> clears, Properties properties) {
        super(properties);
        this.container = container;
        this.clears = clears;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide()) {
            for (MobEffect effect : clears) {
                entity.removeEffect(effect);
            }
        }
        ItemStack left = super.finishUsingItem(stack, level, entity);
        // the drained mug comes back, as the food's convert-to item did on 1.21.1
        if (entity instanceof Player player && player.getAbilities().instabuild) return left;
        ItemStack mug = new ItemStack(container.get());
        if (left.isEmpty()) return mug;
        if (entity instanceof Player player && !player.getInventory().add(mug)) player.drop(mug, false);
        return left;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 35;
    }
}
