package dev.oculifelis.ganys.item;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** A cup of tea: drunk in 1.75 seconds, clears its listed effects before its own effects land. */
public class TeaItem extends Item {
    private final List<Holder<MobEffect>> clears;

    public TeaItem(List<Holder<MobEffect>> clears, Properties properties) {
        super(properties);
        this.clears = clears;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide()) {
            for (Holder<MobEffect> effect : clears) {
                entity.removeEffect(effect);
            }
        }
        return super.finishUsingItem(stack, level, entity);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 35;
    }
}
