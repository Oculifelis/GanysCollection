package dev.oculifelis.ganys.client;

import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.item.GearalyserItem;
import dev.oculifelis.ganys.menu.GearalyserMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class GearalyserScreen extends AbstractContainerScreen<GearalyserMenu> {
    private static final Identifier TEXTURE = GanysCollection.id("textures/gui/container/gearalyser.png");

    public GearalyserScreen(GearalyserMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 199, 193);
        inventoryLabelY = imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, leftPos, topPos, 0.0F, 0.0F, imageWidth, imageHeight, 256, 256);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int xm, int ym) {
        super.extractLabels(graphics, xm, ym);
        ItemStack gear = menu.gear();
        if (gear.isEmpty()) return;
        graphics.text(font, gear.getHoverName(), 34, 20, 0xFF000000, false);
        int y = 38;
        for (Component line : GearalyserItem.stats(gear)) {
            graphics.text(font, line, 10, y, 0xFFFFFFFF, false);
            y += 9;
        }
    }
}
