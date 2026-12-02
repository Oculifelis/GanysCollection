package dev.oculifelis.ganys.item;

import dev.oculifelis.ganys.menu.WorkTableMenu;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            int slot = player.getInventory().getSelectedSlot();
            player.openMenu(new SimpleMenuProvider((id, inv, p) -> WorkTableMenu.portableServer(id, inv, slot),
                    player.getItemInHand(hand).getHoverName()), buf -> buf.writeVarInt(slot));
        }
        return InteractionResult.SUCCESS;
    }
}
