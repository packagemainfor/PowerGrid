package org.patryk3211.powergrid.utility;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/**
 * Adapts the pre-26.2 GuiGraphics helpers to GuiGraphicsExtractor.
 */
public class GuiCompat {
    public static void blit(GuiGraphicsExtractor ctx, Identifier texture, int x, int y, int u, int v, int w, int h) {
        ctx.blit(texture, x, y, u, v, (float) w, (float) h, 256.0f, 256.0f);
    }

    public static void blit(GuiGraphicsExtractor ctx, Identifier texture, int x, int y, int u, int v, int w, int h, int texW, int texH) {
        ctx.blit(texture, x, y, u, v, (float) w, (float) h, (float) texW, (float) texH);
    }

    public static void blit(GuiGraphicsExtractor ctx, Identifier texture, int x, int y, int z, float u, float v, int w, int h, int texW, int texH) {
        ctx.blit(texture, x, y, (int) u, (int) v, (float) w, (float) h, (float) texW, (float) texH);
    }
}
