package dev.oculifelis.ganys.item;

import dev.oculifelis.ganys.InteractionData;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

/**
 * The icy pickaxe. Right-click freezes the water and lava around the clicked block (water sources to ice, lava sources to
 * obsidian, flowing lava to cobblestone), one durability per block. It slowly mends in cold biomes and wears in hot ones.
 */
public class IcyPickaxeItem extends PickaxeItem {
    public IcyPickaxeItem(Tier tier, int damage, float speed, Properties properties) {
        super(tier, damage, speed, properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        BlockPos centre = ctx.getClickedPos();
        int frozen = 0;
        for (BlockPos p : BlockPos.betweenClosed(centre.offset(-1, -1, -1), centre.offset(1, 1, 1))) {
            if (!(level.getBlockState(p).getBlock() instanceof LiquidBlock)) {
                continue;
            }
            FluidState fluid = level.getFluidState(p);
            Block result = InteractionData.FREEZING.get(fluid.getType());
            if (result != null) {
                BlockState into = result.defaultBlockState();
                BlockPos at = p.immutable();
                level.setBlockAndUpdate(at, into);
                level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, at, Block.getId(into));
                frozen++;
            }
        }
        if (frozen == 0) {
            return InteractionResult.PASS;
        }
        if (ctx.getPlayer() != null) {
            ctx.getItemInHand().hurtAndBreak(frozen, ctx.getPlayer(), e -> e.broadcastBreakEvent(ctx.getHand()));
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity owner, int slot, boolean selected) {
        if (level.isClientSide() || !stack.isDamaged() || level.getRandom().nextInt(80) != 0) {
            return;
        }
        float t = level.getBiome(owner.blockPosition()).value().getBaseTemperature();
        int change = t < 0.2F ? -1 : t > 1.1F ? 1 : 0;
        if (change != 0) {
            stack.setDamageValue(Math.min(stack.getMaxDamage() - 1, Math.max(0, stack.getDamageValue() + change)));
        }
    }
}
