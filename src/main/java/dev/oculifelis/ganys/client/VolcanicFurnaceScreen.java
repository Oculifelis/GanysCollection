package dev.oculifelis.ganys.client;

import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.block.VolcanicFurnaceBlockEntity;
import dev.oculifelis.ganys.menu.VolcanicFurnaceMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/** The original volcanic furnace GUI: lava left to melt, the melting arrow and the 16 bucket tank. */
public class VolcanicFurnaceScreen extends AbstractContainerScreen<VolcanicFurnaceMenu> {
    private static final Identifier TEXTURE = GanysCollection.id("textures/gui/container/volcanic_furnace.png");
    private static final Identifier LAVA = Identifier.withDefaultNamespace("textures/block/lava_still.png");
    private static final Component FLUID_TO_GO = Component.translatable("container.ganyscollection.volcanic_furnace.fluid_to_go");

    public VolcanicFurnaceScreen(VolcanicFurnaceMenu menu, Inventory inventory, Component title) {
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
        LavaGui.tank(graphics, x + 104, y + 17, 16, 52, (int) ((long) menu.lava() * 52 / VolcanicFurnaceBlockEntity.CAPACITY));
        int current = menu.currentMeltTime();
        int scaled = current > 0 ? (int) ((long) menu.meltTime() * 24 / current) : 0;
        if (scaled > 0) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, LAVA, x + 73, y + 36, 0.0F, 0.0F, Math.max(0, 22 - scaled), 15, 16, 320);
        }
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 73, y + 35, 177.0F, 13.0F, 24, 16, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 104, y + 17, 176.0F, 31.0F, 16, 52, 256, 256);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int xm, int ym) {
        super.extractLabels(graphics, xm, ym);
        graphics.text(font, FLUID_TO_GO, 10, 15, 0xFF000000, false);
        String amount = LavaGui.units(menu.meltTime());
        graphics.text(font, amount, 10 + font.width(FLUID_TO_GO) / 2 - font.width(amount) / 2, 25, 0xFF000000, false);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        if (isHovering(104, 17, 16, 52, mouseX, mouseY)) {
            graphics.setTooltipForNextFrame(font, Component.literal(menu.lava() + " mB"), mouseX, mouseY);
        }
    }
}
