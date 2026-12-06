package de.zero.zeroshub.tools;

import de.zero.zeroshub.Config;
import de.zero.zeroshub.ui.Glass;
import de.zero.zeroshub.ui.Tool;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class NotesTool extends Tool {
    private int page, scroll;
    private boolean focus;

    @Override public String id() { return "notes"; }

    @Override public String title() { return "Notizen"; }

    @Override protected Item icon() { return Items.PAPER; }

    private String text() { return Config.I.notes.get(page); }

    private void set(String s) { Config.I.notes.set(page, s); }

    @Override
    protected void render(DrawContext c, int mx, int my) {
        for (int i = 0; i < 3; i++) {
            final int p = i;
            btn(c, x + i * 58, y, 54, 16, "Seite " + (i + 1), i == page, mx, my, () -> { page = p; scroll = 0; });
        }
        btn(c, x + w - 124, y, 60, 16, "Kopieren", false, mx, my, () -> mc.keyboard.setClipboard(text()));
        btn(c, x + w - 60, y, 60, 16, "Leeren", false, mx, my, () -> set(""));

        int ay = y + 22, ah = h - 22;
        Glass.card(c, x, ay, w, ah, focus);
        hit(x, ay, w, ah, () -> focus = true);

        List<OrderedText> lines = new ArrayList<>();
        for (String para : text().split("\n", -1)) {
            List<OrderedText> ls = tr.wrapLines(Text.literal(para), w - 14);
            if (ls.isEmpty()) lines.add(OrderedText.EMPTY);
            else lines.addAll(ls);
        }
        int vis = (ah - 10) / 10;
        int maxScroll = Math.max(0, lines.size() - vis);
        scroll = Math.max(0, Math.min(scroll, maxScroll));
        int start = Math.max(0, lines.size() - vis - scroll);
        int end = Math.min(lines.size(), start + vis);
        for (int i = start; i < end; i++) {
            c.drawText(tr, lines.get(i), x + 7, ay + 6 + (i - start) * 10, Glass.TEXT, false);
        }
        if (text().isEmpty() && !focus) label(c, "Klicke hier und schreibe los.", x + 7, ay + 6, Glass.MUTED);
        if (focus && scroll == 0 && (System.currentTimeMillis() / 500) % 2 == 0 && end > start) {
            int lx = x + 7 + tr.getWidth(lines.get(end - 1));
            int ly = ay + 6 + (end - 1 - start) * 10;
            c.fill(lx, ly, lx + 1, ly + 9, Glass.TEXT);
        }
    }

    @Override
    public void blur() {
        super.blur();
        focus = false;
    }

    @Override
    public boolean typing() { return focus || super.typing(); }

    @Override
    protected boolean onChar(char ch) {
        if (!focus) return false;
        if (ch >= 32 && ch != 127 && text().length() < 4000) set(text() + ch);
        scroll = 0;
        return true;
    }

    @Override
    protected boolean onKey(int key, int scan, int mod) {
        if (!focus) return false;
        if (key == 257 || key == 335) { set(text() + "\n"); return true; }
        if (key == 259) {
            String t = text();
            if (!t.isEmpty()) set(t.substring(0, t.length() - 1));
            return true;
        }
        if (Screen.hasControlDown() && key == 86) {
            String cb = mc.keyboard.getClipboard();
            if (cb != null) set((text() + cb).substring(0, Math.min(4000, text().length() + cb.length())));
            return true;
        }
        return false;
    }

    @Override
    public boolean scroll(double mx, double my, double amt) {
        scroll = Math.max(0, scroll + (int) Math.signum(amt) * 2);
        return true;
    }
}
