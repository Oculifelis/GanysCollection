package dev.oculifelis.ganys.item;

import dev.oculifelis.ganys.menu.WorkTableMenu;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** A dual work table carried in the hand. Its two grids are kept in the item. */
public class PortableDualWorkTableItem extends Item {
    public PortableDualWorkTableItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND) return InteractionResultHolder.pass(held);
        if (!level.isClientSide()) {
            int slot = player.getInventory().selected;
            net.minecraftforge.network.NetworkHooks.openScreen((net.minecraft.server.level.ServerPlayer) player,
                    new SimpleMenuProvider((id, inv, p) -> WorkTableMenu.portableServer(id, inv, slot),
                    player.getItemInHand(hand).getHoverName()), buf -> buf.writeVarInt(slot));
        }
        return InteractionResultHolder.success(held);
    }
}
