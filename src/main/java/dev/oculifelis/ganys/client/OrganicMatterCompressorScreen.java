package dev.oculifelis.ganys.client;

import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.block.OrganicMatterCompressorBlockEntity;
import dev.oculifelis.ganys.menu.OrganicMatterCompressorMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class OrganicMatterCompressorScreen extends AbstractContainerScreen<OrganicMatterCompressorMenu> {
    private static final ResourceLocation TEXTURE = GanysCollection.id("textures/gui/container/organic_matter_compressor.png");
    private static final Component MATTER = Component.translatable("container.ganyscollection.organic_matter_compressor.matter");

    public OrganicMatterCompressorScreen(OrganicMatterCompressorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float a, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0.0F, 0.0F, imageWidth, imageHeight, 256, 256);
        int work = 24 - menu.time() * 24 / OrganicMatterCompressorBlockEntity.PRESS_TIME;
        if (work > 0) {
            graphics.blit(TEXTURE, leftPos + 95, topPos + 36, 177.0F, 14.0F, work, 16, 256, 256);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int xm, int ym) {
        super.renderLabels(graphics, xm, ym);
        int y = imageHeight - 94;
        graphics.drawString(font, MATTER, 89, y, 0xFF000000, false);
        int percent = Math.round(menu.matter() * 100.0F / OrganicMatterCompressorBlockEntity.MATTER_PER_BLOCK);
        graphics.drawString(font, percent + "%", 89 + font.width(MATTER) + 3, y, 0xFF404040, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
