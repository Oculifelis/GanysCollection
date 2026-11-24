package dev.oculifelis.ganys.item;

import dev.oculifelis.ganys.GanysSurface;
import dev.oculifelis.ganys.entity.AnchoredEnderChestMinecart;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.gameevent.GameEvent;

/** Places an anchored ender chest minecart on a rail, tied to the player who places it. */
public class AnchoredEnderChestMinecartItem extends Item {
    public AnchoredEnderChestMinecartItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (!state.is(BlockTags.RAILS)) return InteractionResult.FAIL;
        ItemStack stack = context.getItemInHand();
        if (level instanceof ServerLevel server) {
            RailShape shape = state.getBlock() instanceof BaseRailBlock rail ? rail.getRailDirection(state, level, pos, null) : RailShape.NORTH_SOUTH;
            double y = pos.getY() + 0.0625 + (shape.isAscending() ? 0.5 : 0.0);
            AnchoredEnderChestMinecart cart = GanysSurface.ANCHORED_ENDER_CHEST_MINECART.get().create(server);
            if (cart == null) return InteractionResult.FAIL;
            cart.setPos(pos.getX() + 0.5, y, pos.getZ() + 0.5);
            EntityType.<AnchoredEnderChestMinecart>createDefaultStackConfig(server, stack, context.getPlayer()).accept(cart);
            if (context.getPlayer() != null) cart.setOwner(context.getPlayer().getUUID());
            server.addFreshEntity(cart);
            server.gameEvent(GameEvent.ENTITY_PLACE, pos, GameEvent.Context.of(context.getPlayer(), server.getBlockState(pos.below())));
        }
        stack.shrink(1);
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
