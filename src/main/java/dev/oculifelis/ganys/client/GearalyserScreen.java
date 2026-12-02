package dev.oculifelis.ganys.client;

import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.item.GearalyserItem;
import dev.oculifelis.ganys.menu.GearalyserMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class GearalyserScreen extends AbstractContainerScreen<GearalyserMenu> {
    private static final ResourceLocation TEXTURE = GanysCollection.id("textures/gui/container/gearalyser.png");

    public GearalyserScreen(GearalyserMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 199;
        imageHeight = 193;
        inventoryLabelY = imageHeight - 94;
        inventoryLabelY = imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float a, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0.0F, 0.0F, imageWidth, imageHeight, 256, 256);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int xm, int ym) {
        super.renderLabels(graphics, xm, ym);
        ItemStack gear = menu.gear();
        if (gear.isEmpty()) return;
        graphics.drawString(font, gear.getHoverName(), 34, 20, 0xFF000000, false);
        int y = 38;
        for (Component line : GearalyserItem.stats(gear)) {
            graphics.drawString(font, line, 10, y, 0xFFFFFFFF, false);
            y += 9;
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
