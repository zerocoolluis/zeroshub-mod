package de.zero.zeroshub.ui;

import de.zero.zeroshub.Config;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

public final class Glass {
    public static final int TEXT = 0xFFF2F6FA, MUTED = 0xFF9FB0C0, OK = 0xFF7FE3A8, BAD = 0xFFFF7A7A, WARN = 0xFFFFD27A;
    private static final int[] R3 = {3, 1, 1};
    private static final int[] R2 = {2, 1};

    private Glass() {}

    public static int accent() { return 0xFF000000 | Config.I.accent; }

    public static int accentA(int a) { return (a << 24) | (Config.I.accent & 0xFFFFFF); }

    public static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static void shape(DrawContext c, int x, int y, int w, int h, int[] ins, int col) {
        int r = ins.length;
        for (int i = 0; i < r; i++) {
            c.fill(x + ins[i], y + i, x + w - ins[i], y + i + 1, col);
            c.fill(x + ins[i], y + h - 1 - i, x + w - ins[i], y + h - i, col);
        }
        c.fill(x, y + r, x + w, y + h - r, col);
    }

    private static void edge(DrawContext c, int x, int y, int w, int h, int[] ins, int col) {
        int r = ins.length;
        c.fill(x + ins[0], y, x + w - ins[0], y + 1, col);
        c.fill(x + ins[0], y + h - 1, x + w - ins[0], y + h, col);
        for (int i = 1; i < r; i++) {
            int a = x + ins[i];
            int b = Math.max(a + 1, x + ins[i - 1]);
            c.fill(a, y + i, b, y + i + 1, col);
            c.fill(x + w - (b - x), y + i, x + w - (a - x), y + i + 1, col);
            c.fill(a, y + h - 1 - i, b, y + h - i, col);
            c.fill(x + w - (b - x), y + h - 1 - i, x + w - (a - x), y + h - i, col);
        }
        c.fill(x, y + r, x + 1, y + h - r, col);
        c.fill(x + w - 1, y + r, x + w, y + h - r, col);
    }

    public static void panel(DrawContext c, int x, int y, int w, int h) {
        shape(c, x - 2, y - 2, w + 4, h + 4, R3, 0x28000000);
        shape(c, x, y, w, h, R3, (Config.I.glassAlpha << 24) | 0x0C121C);
        c.fill(x + 3, y + 2, x + w - 3, y + 2 + h / 5, 0x10FFFFFF);
        edge(c, x, y, w, h, R3, 0x58FFFFFF);
        c.fill(x + 5, y + 1, x + w - 5, y + 2, 0x40FFFFFF);
    }

    public static void card(DrawContext c, int x, int y, int w, int h, boolean hot) {
        shape(c, x, y, w, h, R2, hot ? 0x34FFFFFF : 0x18FFFFFF);
        edge(c, x, y, w, h, R2, hot ? accentA(0xA0) : 0x30FFFFFF);
    }

    public static void bubble(DrawContext c, int x, int y, int w, int h, boolean mine) {
        shape(c, x, y, w, h, R2, mine ? accentA(0x78) : 0x2EFFFFFF);
        edge(c, x, y, w, h, R2, mine ? accentA(0xB0) : 0x38FFFFFF);
    }

    public static void button(DrawContext c, TextRenderer tr, int x, int y, int w, int h, String label, boolean hover, boolean active) {
        int fill = active ? accentA(0x88) : hover ? 0x40FFFFFF : 0x20FFFFFF;
        shape(c, x, y, w, h, R2, fill);
        edge(c, x, y, w, h, R2, active ? accentA(0xFF) : 0x40FFFFFF);
        c.drawText(tr, label, x + (w - tr.getWidth(label)) / 2, y + (h - 8) / 2, TEXT, false);
    }

    public static void toggle(DrawContext c, int x, int y, boolean on) {
        shape(c, x, y, 20, 10, R2, on ? accentA(0xC0) : 0x40FFFFFF);
        c.fill(on ? x + 11 : x + 1, y + 1, on ? x + 19 : x + 9, y + 9, 0xFFFFFFFF);
    }

    public static void slider(DrawContext c, int x, int y, int w, double t) {
        int k = (int) (w * Math.max(0, Math.min(1, t)));
        c.fill(x, y + 3, x + w, y + 5, 0x40FFFFFF);
        c.fill(x, y + 3, x + k, y + 5, accent());
        c.fill(x + k - 2, y, x + k + 2, y + 8, 0xFFFFFFFF);
    }

    public static void text(DrawContext c, TextRenderer tr, String s, int x, int y, int col) {
        c.drawText(tr, s, x, y, col, false);
    }

    public static void big(DrawContext c, TextRenderer tr, String s, int x, int y, float scale, int col) {
        c.getMatrices().push();
        c.getMatrices().translate((float) x, (float) y, 0f);
        c.getMatrices().scale(scale, scale, 1f);
        c.drawText(tr, s, 0, 0, col, false);
        c.getMatrices().pop();
    }

    /** Zeichnet alles bis back() ueber Items (Items liegen bei z=150). */
    public static void front(DrawContext c) {
        c.getMatrices().push();
        c.getMatrices().translate(0f, 0f, 200f);
    }

    public static void back(DrawContext c) {
        c.getMatrices().pop();
    }
}
