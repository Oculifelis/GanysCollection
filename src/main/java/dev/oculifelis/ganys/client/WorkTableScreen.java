package dev.oculifelis.ganys.client;

import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.menu.WorkTableMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** Work table screens. The single table uses the crafting table background, the dual ones their own wider one. */
public class WorkTableScreen extends AbstractContainerScreen<WorkTableMenu> {
    private static final ResourceLocation SINGLE = ResourceLocation.withDefaultNamespace("textures/gui/container/crafting_table.png");
    private static final ResourceLocation DUAL = GanysCollection.id("textures/gui/container/dual_work_table.png");

    public WorkTableScreen(WorkTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = menu.grids() > 1 ? 200 : 176;
        imageHeight = 166;
        inventoryLabelY = imageHeight - 94;
        if (menu.grids() > 1) {
            titleLabelX = 12;
            inventoryLabelX = 19;
        } else {
            titleLabelX = 28;
        }
        inventoryLabelY = imageHeight - 94;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float a, int mouseX, int mouseY) {
        graphics.blit(menu.grids() > 1 ? DUAL : SINGLE, leftPos, topPos, 0.0F, 0.0F, imageWidth, imageHeight, 256, 256);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
