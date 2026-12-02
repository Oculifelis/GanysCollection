package dev.oculifelis.ganys.client;

import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.menu.EnderFurnaceMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class EnderFurnaceScreen extends AbstractContainerScreen<EnderFurnaceMenu> {
    private static final Identifier TEXTURE = GanysCollection.id("textures/gui/container/ender_furnace.png");

    public EnderFurnaceScreen(EnderFurnaceMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        int x = leftPos;
        int y = topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0.0F, 0.0F, imageWidth, imageHeight, 256, 256);
        if (menu.isLit()) {
            int burn = menu.burnScaled(12);
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 14, y + 28 + 12 - burn, 176.0F, 12 - burn, 14, burn + 2, 256, 256);
        }
        int cook = menu.cookScaled(24);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 92, y + 35, 176.0F, 14.0F, cook + 1, 16, 256, 256);
    }
}
