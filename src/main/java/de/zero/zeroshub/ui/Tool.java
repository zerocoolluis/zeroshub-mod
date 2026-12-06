package de.zero.zeroshub.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public abstract class Tool {
    public interface Act { void run(double mx, double my); }

    protected record Hit(int x, int y, int w, int h, Act left, Act right) {}

    protected final MinecraftClient mc = MinecraftClient.getInstance();
    protected HubScreen hub;
    protected TextRenderer tr;
    protected int x, y, w, h;

    private ItemStack stack;
    private final List<Hit> hits = new ArrayList<>();
    private final List<TextField> fields = new ArrayList<>();
    private Consumer<Double> dragSet;
    private int dragX, dragW = 1;

    public abstract String id();

    public abstract String title();

    protected abstract Item icon();

    protected abstract void render(DrawContext c, int mx, int my);

    public ItemStack stack() {
        if (stack == null) stack = new ItemStack(icon());
        return stack;
    }

    public void init(HubScreen hub) {
        this.hub = hub;
        this.tr = mc.textRenderer;
    }

    public void onOpen() {}

    public final void draw(DrawContext c, int x, int y, int w, int h, int mx, int my) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        hits.clear();
        fields.clear();
        render(c, mx, my);
    }

    // ----- Eingaben -----

    public final boolean click(double mx, double my, int btn) {
        blur();
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit k = hits.get(i);
            if (Glass.in(mx, my, k.x(), k.y(), k.w(), k.h())) {
                Act a = btn == 0 ? k.left() : btn == 1 ? k.right() : null;
                if (a != null) {
                    a.run(mx, my);
                    return true;
                }
            }
        }
        return onClick(mx, my, btn);
    }

    public boolean key(int key, int scan, int mod) {
        for (TextField f : fields) {
            if (f.focus) {
                if (key == 257 || key == 335) {
                    onEnter(f);
                    return true;
                }
                return f.key(key, scan, mod);
            }
        }
        return onKey(key, scan, mod);
    }

    public boolean chr(char ch) {
        for (TextField f : fields) if (f.focus) return f.chr(ch);
        return onChar(ch);
    }

    public boolean drag(double mx, double my, int btn) {
        if (dragSet != null) {
            dragSet.accept(Math.max(0, Math.min(1, (mx - dragX) / dragW)));
            return true;
        }
        return onDrag(mx, my, btn);
    }

    public void release() {
        dragSet = null;
        onRelease();
    }

    public boolean scroll(double mx, double my, double amount) { return false; }

    public boolean typing() {
        for (TextField f : fields) if (f.focus) return true;
        return false;
    }

    public void blur() {
        for (TextField f : fields) f.focus = false;
    }

    protected boolean onClick(double mx, double my, int btn) { return false; }

    protected boolean onKey(int key, int scan, int mod) { return false; }

    protected boolean onChar(char ch) { return false; }

    protected boolean onDrag(double mx, double my, int btn) { return false; }

    protected void onRelease() {}

    protected void onEnter(TextField f) {}

    // ----- Zeichen-Helfer, die gleichzeitig Klickflaechen anlegen -----

    protected void hit(int hx, int hy, int hw, int hh, Runnable left) {
        hits.add(new Hit(hx, hy, hw, hh, (a, b) -> left.run(), null));
    }

    protected void hit(int hx, int hy, int hw, int hh, Runnable left, Runnable right) {
        hits.add(new Hit(hx, hy, hw, hh, (a, b) -> left.run(), (a, b) -> right.run()));
    }

    protected void hitAt(int hx, int hy, int hw, int hh, Act left, Act right) {
        hits.add(new Hit(hx, hy, hw, hh, left, right));
    }

    protected void btn(DrawContext c, int bx, int by, int bw, int bh, String label, boolean active, int mx, int my, Runnable on) {
        Glass.button(c, tr, bx, by, bw, bh, label, Glass.in(mx, my, bx, by, bw, bh), active);
        hit(bx, by, bw, bh, on);
    }

    protected void toggleRow(DrawContext c, int rx, int ry, int rw, String label, boolean on, int mx, int my, Runnable flip) {
        Glass.card(c, rx, ry - 2, rw, 14, Glass.in(mx, my, rx, ry - 2, rw, 14));
        Glass.text(c, tr, label, rx + 5, ry, Glass.TEXT);
        Glass.toggle(c, rx + rw - 25, ry - 1, on);
        hit(rx, ry - 2, rw, 14, flip);
    }

    protected void slider(DrawContext c, int sx, int sy, int sw, double t, Consumer<Double> set) {
        Glass.slider(c, sx, sy, sw, t);
        hitAt(sx - 3, sy - 2, sw + 6, 12, (mx, my) -> {
            dragSet = set;
            dragX = sx;
            dragW = sw;
            set.accept(Math.max(0, Math.min(1, (mx - sx) / sw)));
        }, null);
    }

    protected void field(DrawContext c, TextField f, int fx, int fy, int fw, int fh) {
        f.render(c, tr, fx, fy, fw, fh);
        fields.add(f);
        hits.add(new Hit(fx, fy, fw, fh, (a, b) -> f.focus = true, null));
    }

    protected void label(DrawContext c, String s, int lx, int ly, int col) {
        Glass.text(c, tr, s, lx, ly, col);
    }

    protected void centered(DrawContext c, String s, int cx, int cy, int col) {
        c.drawText(tr, s, cx - tr.getWidth(s) / 2, cy, col, false);
    }
}
