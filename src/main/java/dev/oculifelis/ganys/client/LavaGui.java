package dev.oculifelis.ganys.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** Shared drawing for the Nether machines' lava tanks: the first frame of the still lava texture, tiled up from the bottom. */
final class LavaGui {
    private static final Identifier LAVA = Identifier.withDefaultNamespace("textures/block/lava_still.png");

    private LavaGui() {
    }

    static void tank(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int filled) {
        int top = y + height - filled;
        for (int drawn = 0; drawn < filled; drawn += 16) {
            int h = Math.min(16, filled - drawn);
            int yy = y + height - drawn - h;
            for (int dx = 0; dx < width; dx += 16) {
                graphics.blit(RenderPipelines.GUI_TEXTURED, LAVA, x + dx, Math.max(top, yy), 0.0F, 16 - h, Math.min(16, width - dx), h, 16, 320);
            }
        }
    }

    /** "N mB" below a bucket, then B, kB and MB. */
    static String units(int mb) {
        if (mb < 1000) return mb + " mB";
        long b = mb / 1000L;
        if (b < 1000) return b + " B";
        if (b < 1000000) return b / 1000 + " kB";
        return b / 1000000 + " MB";
    }
}
