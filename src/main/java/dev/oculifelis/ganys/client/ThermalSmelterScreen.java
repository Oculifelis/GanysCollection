package dev.oculifelis.ganys.client;

import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.block.ThermalSmelterBlockEntity;
import dev.oculifelis.ganys.menu.ThermalSmelterMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** The original thermal smelter GUI: the flame grows with each lava side and the arrow shows smelting progress. */
public class ThermalSmelterScreen extends AbstractContainerScreen<ThermalSmelterMenu> {
    private static final ResourceLocation TEXTURE = GanysCollection.id("textures/gui/container/thermal_smelter.png");

    public ThermalSmelterScreen(ThermalSmelterMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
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
        int speed = menu.speed();
        if (speed > 0) {
            int fire = Math.min(12, speed * 2);
            graphics.blit(TEXTURE, x + 56, y + 54 + 12 - fire, 176.0F, 12 - fire, 14, fire + 2, 256, 256);
        }
        int max = ThermalSmelterBlockEntity.smeltTime(speed);
        int arrow = speed > 0 ? menu.cookTime() * 24 / max : 0;
        graphics.blit(TEXTURE, x + 79, y + 34, 176.0F, 14.0F, Math.min(24, arrow) + 1, 16, 256, 256);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
