
package dev.pulsefx.render;

import net.minecraft.client.gui.DrawContext;

// ФУНКЦИЯ PULSE DRAW:
// Вспомогательный класс для отрисовки скруглённых прямоугольников в интерфейсе PulseFX.
public final class PulseDraw {

    // Запрещает создание экземпляров класса.
    private PulseDraw() {}

    // ФУНКЦИЯ PULSE DRAW — ROUNDED:
    // Рисует прямоугольник с закруглёнными углами.
    public static void rounded(
            DrawContext ctx,
            int x,
            int y,
            int width,
            int height,
            int radius,
            int color
    ) {
        // Не рисует фигуру, если её ширина или высота некорректны.
        if (width <= 0 || height <= 0) return;

        // Ограничивает радиус, чтобы он не превышал половину размера фигуры.
        int r = Math.max(0, Math.min(radius, Math.min(width, height) / 2));

        // Если радиус равен нулю, рисует обычный прямоугольник.
        if (r == 0) {
            ctx.fill(x, y, x + width, y + height, color);
            return;
        }

        // ФУНКЦИЯ PULSE DRAW:
        // Построчно рассчитывает форму прямоугольника для скругления углов.
        for (int row = 0; row < height; row++) {
            int inset = 0;

            // Расчёт скругления верхних углов.
            if (row < r) {
                double dy = r - row - 0.5;
                inset = r - (int) Math.floor(
                        Math.sqrt(Math.max(0, r * r - dy * dy))
                );

            // Расчёт скругления нижних углов.
            } else if (row >= height - r) {
                double dy = row - (height - r) + 0.5;
                inset = r - (int) Math.floor(
                        Math.sqrt(Math.max(0, r * r - dy * dy))
                );
            }

            // Рисует текущую горизонтальную строку фигуры.
            ctx.fill(
                    x + inset,
                    y + row,
                    x + width - inset,
                    y + row + 1,
                    color
            );
        }
    }

    // ФУНКЦИЯ PULSE DRAW — ROUNDED RECT:
    // Альтернативное название метода rounded() для совместимости
    // с другими классами проекта, которые вызывают roundedRect().
    public static void roundedRect(
            DrawContext ctx,
            int x,
            int y,
            int width,
            int height,
            int radius,
            int color
    ) {
        // Передаёт все параметры основному методу отрисовки.
        rounded(ctx, x, y, width, height, radius, color);
    }
}
