package dev.oculifelis.ganys.client;

import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.menu.MarketMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/** The original market GUI. The menu title carries the owner's name. */
public class MarketScreen extends AbstractContainerScreen<MarketMenu> {
    private static final Identifier TEXTURE = GanysCollection.id("textures/gui/container/market.png");

    public MarketScreen(MarketMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 192);
    }

    @Override
    protected void init() {
        super.init();
        inventoryLabelY = imageHeight - 94;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, leftPos, topPos, 0.0F, 0.0F, imageWidth, imageHeight, 256, 256);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int xm, int ym) {
        graphics.text(font, Component.translatable("gui.ganyscollection.market.selling", title), 28, 6, 0xFF404040, false);
        graphics.text(font, Component.translatable("gui.ganyscollection.market.for"), 35, 32, 0xFF404040, false);
        graphics.text(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xFF404040, false);
        if (menu.isOwner())
            graphics.text(font, Component.translatable("gui.ganyscollection.market.stock"), 8, 58, 0xFFFF0000, false);
        else
            graphics.text(font, Component.translatable("gui.ganyscollection.market.pay"), 8, 58, 0xFF404040, false);
    }
}
