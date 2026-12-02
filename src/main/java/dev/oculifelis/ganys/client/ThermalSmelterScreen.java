package dev.oculifelis.ganys.client;

import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.block.ThermalSmelterBlockEntity;
import dev.oculifelis.ganys.menu.ThermalSmelterMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/** The original thermal smelter GUI: the flame grows with each lava side and the arrow shows smelting progress. */
public class ThermalSmelterScreen extends AbstractContainerScreen<ThermalSmelterMenu> {
    private static final Identifier TEXTURE = GanysCollection.id("textures/gui/container/thermal_smelter.png");

    public ThermalSmelterScreen(ThermalSmelterMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        int x = leftPos;
        int y = topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0.0F, 0.0F, imageWidth, imageHeight, 256, 256);
        int speed = menu.speed();
        if (speed > 0) {
            int fire = Math.min(12, speed * 2);
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 56, y + 54 + 12 - fire, 176.0F, 12 - fire, 14, fire + 2, 256, 256);
        }
        int max = ThermalSmelterBlockEntity.smeltTime(speed);
        int arrow = speed > 0 ? menu.cookTime() * 24 / max : 0;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 79, y + 34, 176.0F, 14.0F, Math.min(24, arrow) + 1, 16, 256, 256);
    }
}
