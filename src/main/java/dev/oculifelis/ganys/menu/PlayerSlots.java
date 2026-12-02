package dev.oculifelis.ganys.menu;

import java.util.function.Function;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/** The player's 27 inventory slots and the hotbar 58 pixels below their top, as vanilla screens lay them out. */
public final class PlayerSlots {
    private PlayerSlots() {
    }

    public static void add(Function<Slot, Slot> addSlot, Inventory inventory, int x, int y) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) addSlot.apply(new Slot(inventory, col + row * 9 + 9, x + col * 18, y + row * 18));
        }
        for (int col = 0; col < 9; col++) addSlot.apply(new Slot(inventory, col, x + col * 18, y + 58));
    }
}
