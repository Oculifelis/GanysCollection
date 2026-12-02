package dev.oculifelis.ganys.client;

import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.menu.FilteringHopperMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** The original filtering hopper GUIs, with "Pull Only:" or "Pull all but:" beside the filter slots. */
public class FilteringHopperScreen extends AbstractContainerScreen<FilteringHopperMenu> {
    private static final ResourceLocation BASIC = GanysCollection.id("textures/gui/container/basic_filtering_hopper.png");
    private static final ResourceLocation ADVANCED = GanysCollection.id("textures/gui/container/advanced_filtering_hopper.png");

    public FilteringHopperScreen(FilteringHopperMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float a, int mouseX, int mouseY) {
        graphics.blit(menu.filterCount() > 1 ? ADVANCED : BASIC, leftPos, topPos, 0.0F, 0.0F,
                imageWidth, imageHeight, 256, 256);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int xm, int ym) {
        super.renderLabels(graphics, xm, ym);
        Component line = Component.translatable(menu.exclusive() ? "gui.ganyscollection.filtering_hopper.exclusive"
                : "gui.ganyscollection.filtering_hopper.basic");
        int right = menu.filterCount() > 1 ? 59 : 76;
        graphics.drawString(font, line, right - font.width(line), 57, 0xFF404040, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
