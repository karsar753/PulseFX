
package dev.pulsefx.render;

import net.minecraft.client.gui.DrawContext;

public final class PulseDraw {

    private PulseDraw() {
    }

    /**
     * Рисует прямоугольник с закруглёнными углами.
     */
    public static void roundedRect(
            DrawContext context,
            int x,
            int y,
            int width,
            int height,
            int radius,
            int color
    ) {
        if (width <= 0 || height <= 0) {
            return;
        }

        int r = Math.max(0,
                Math.min(radius, Math.min(width, height) / 2));

        if (r == 0) {
            context.fill(x, y, x + width, y + height, color);
            return;
        }

        for (int row = 0; row < height; row++) {
            double dy = 0;

            if (row < r) {
                dy = r - row - 0.5;
            } else if (row >= height - r) {
                dy = row - (height - r) + 0.5;
            }

            int inset = 0;

            if (dy > 0) {
                inset = (int) Math.ceil(
                        r - Math.sqrt(r * r - dy * dy)
                );
            }

            context.fill(
                    x + inset,
                    y + row,
                    x + width - inset,
                    y + row + 1,
                    color
            );
        }
    }

    /**
     * Рисует закруглённую рамку.
     */
    public static void roundedOutline(
            DrawContext context,
            int x,
            int y,
            int width,
            int height,
            int radius,
            int thickness,
            int color,
            int backgroundColor
    ) {
        if (width <= 0 || height <= 0) {
            return;
        }

        int t = Math.max(1,
                Math.min(thickness, Math.min(width, height) / 2));

        roundedRect(
                context,
                x,
                y,
                width,
                height,
                radius,
                color
        );

        roundedRect(
                context,
                x + t,
                y + t,
                width - t * 2,
                height - t * 2,
                Math.max(0, radius - t),
                backgroundColor
        );
    }

    /**
     * Рисует закруглённую кнопку.
     */
    public static void roundedButton(
            DrawContext context,
            int x,
            int y,
            int width,
            int height,
            int radius,
            int color
    ) {
        roundedRect(
                context,
                x,
                y,
                width,
                height,
                radius,
                color
        );
    }
}
