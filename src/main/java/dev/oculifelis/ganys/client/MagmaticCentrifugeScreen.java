package dev.oculifelis.ganys.client;

import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.block.MagmaticCentrifugeBlockEntity;
import dev.oculifelis.ganys.menu.MagmaticCentrifugeMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** The original magmatic centrifuge GUI: progress in percent, highlighted material slots and the lava tank. */
public class MagmaticCentrifugeScreen extends AbstractContainerScreen<MagmaticCentrifugeMenu> {
    private static final ResourceLocation TEXTURE = GanysCollection.id("textures/gui/container/magmatic_centrifuge.png");

    public MagmaticCentrifugeScreen(MagmaticCentrifugeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 238;
        inventoryLabelY = imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float a, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        graphics.blit(TEXTURE, x, y, 0.0F, 0.0F, imageWidth, imageHeight, 256, 256);
        graphics.blit(TEXTURE, x + 29, y + 68, 176.0F, 3.0F, 18, 18, 256, 256);
        graphics.blit(TEXTURE, x + 127, y + 68, 176.0F, 3.0F, 18, 18, 256, 256);
        LavaGui.tank(graphics, x + 153, y + 53, 16, 52, (int) ((long) menu.lava() * 52 / MagmaticCentrifugeBlockEntity.CAPACITY));
        graphics.blit(TEXTURE, x + 153, y + 53, 176.0F, 21.0F, 16, 52, 256, 256);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int xm, int ym) {
        super.renderLabels(graphics, xm, ym);
        int percent = (int) Math.floor((menu.turns() / (double) MagmaticCentrifugeBlockEntity.TURNS
                + menu.angle() / 360.0 / MagmaticCentrifugeBlockEntity.TURNS) * 100);
        String text = percent + "%";
        graphics.drawString(font, text, (imageWidth - font.width(text)) / 2, 100, 0xFF000000, false);
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderTooltip(graphics, mouseX, mouseY);
        if (isHovering(153, 53, 16, 52, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.literal(menu.lava() + " mB"), mouseX, mouseY);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
