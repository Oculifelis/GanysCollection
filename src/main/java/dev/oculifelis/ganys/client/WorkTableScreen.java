package dev.oculifelis.ganys.client;

import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.menu.WorkTableMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/** Work table screens. The single table uses the crafting table background, the dual ones their own wider one. */
public class WorkTableScreen extends AbstractContainerScreen<WorkTableMenu> {
    private static final Identifier SINGLE = Identifier.withDefaultNamespace("textures/gui/container/crafting_table.png");
    private static final Identifier DUAL = GanysCollection.id("textures/gui/container/dual_work_table.png");

    public WorkTableScreen(WorkTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, menu.grids() > 1 ? 200 : 176, 166);
        if (menu.grids() > 1) {
            titleLabelX = 12;
            inventoryLabelX = 19;
        } else {
            titleLabelX = 28;
        }
        inventoryLabelY = imageHeight - 94;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        graphics.blit(RenderPipelines.GUI_TEXTURED, menu.grids() > 1 ? DUAL : SINGLE, leftPos, topPos, 0.0F, 0.0F, imageWidth, imageHeight, 256, 256);
    }
}
