package de.zero.zeroshub.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.lwjgl.glfw.GLFW;

public class TextField {
    private final StringBuilder sb = new StringBuilder();
    public boolean focus;
    public boolean digits;
    public int max = 200;
    private final String hint;

    public TextField(String hint) { this.hint = hint; }

    public String get() { return sb.toString(); }

    public void set(String s) {
        sb.setLength(0);
        sb.append(s);
    }

    public void render(DrawContext c, TextRenderer tr, int x, int y, int w, int h) {
        Glass.card(c, x, y, w, h, focus);
        String s = get();
        boolean showHint = s.isEmpty() && !focus;
        String vis = showHint ? hint : s;
        while (tr.getWidth(vis) > w - 10 && vis.length() > 1) vis = vis.substring(1);
        c.drawText(tr, vis, x + 5, y + (h - 8) / 2, showHint ? Glass.MUTED : Glass.TEXT, false);
        if (focus && (System.currentTimeMillis() / 500) % 2 == 0) {
            int cx = x + 5 + tr.getWidth(vis);
            c.fill(cx, y + 3, cx + 1, y + h - 3, Glass.TEXT);
        }
    }

    public boolean chr(char ch) {
        if (!focus) return false;
        if (ch >= 32 && ch != 127 && sb.length() < max && (!digits || (ch >= '0' && ch <= '9'))) {
            sb.append(ch);
        }
        return true;
    }

    public boolean key(int key, int scan, int mod) {
        if (!focus) return false;
        if (key == GLFW.GLFW_KEY_BACKSPACE) {
            if (Screen.hasControlDown()) sb.setLength(0);
            else if (sb.length() > 0) sb.setLength(sb.length() - 1);
            return true;
        }
        if (Screen.hasControlDown() && key == GLFW.GLFW_KEY_V) {
            String cb = MinecraftClient.getInstance().keyboard.getClipboard();
            if (cb != null) for (char ch : cb.toCharArray()) chr(ch);
            return true;
        }
        return false;
    }
}
