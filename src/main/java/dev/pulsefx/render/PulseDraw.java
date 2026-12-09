
package dev.pulsefx.render;

import net.minecraft.client.gui.DrawContext;

/** Small rounded-rectangle helper using safe GUI fill primitives. */
public final class PulseDraw {
    private PulseDraw() {}

    public static void rounded(DrawContext ctx, int x, int y, int width,
                               int height, int radius, int color) {
        if (width <= 0 || height <= 0) return;

        int r = Math.max(0, Math.min(radius, Math.min(width, height) / 2));

        if (r == 0) {
            ctx.fill(x, y, x + width, y + height, color);
            return;
        }

        for (int row = 0; row < height; row++) {
            int inset = 0;

            if (row < r) {
                double dy = r - row - 0.5;
                inset = r - (int) Math.floor(
                    Math.sqrt(Math.max(0, r * r - dy * dy))
                );
            } else if (row >= height - r) {
                double dy = row - (height - r) + 0.5;
                inset = r - (int) Math.floor(
                    Math.sqrt(Math.max(0, r * r - dy * dy))
                );
            }

            ctx.fill(
                x + inset,
                y + row,
                x + width - inset,
                y + row + 1,
                color
            );
        }
    }

    /**
     * Compatibility method for classes that use roundedRect().
     */
    public static void roundedRect(DrawContext ctx, int x, int y,
                                   int width, int height,
                                   int radius, int color) {
        rounded(ctx, x, y, width, height, radius, color);
    }
}
