package de.zero.zeroshub.ui;

import de.zero.zeroshub.ChatStore;
import de.zero.zeroshub.Config;
import de.zero.zeroshub.ZerosHubClient;
import de.zero.zeroshub.tools.Tools;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class HubScreen extends Screen {
    private static final int TOP = 24;
    private final Screen parent;
    private String startTool;
    private final List<Tool> tools = Tools.all();
    private final SettingsTool settings = new SettingsTool();
    private Tool active;
    private int px, py, pw, ph;
    private ItemStack gear;

    public HubScreen(Screen parent, String startTool) {
        super(Text.literal("Zeros Hub"));
        this.parent = parent;
        this.startTool = startTool;
    }

    @Override
    protected void init() {
        for (Tool t : tools) t.init(this);
        settings.init(this);
        pw = Math.min(380, width - 16);
        ph = Math.min(252, height - 16);
        px = (width - pw) / 2;
        py = (height - ph) / 2;
        gear = new ItemStack(Items.REPEATER);
        if (startTool != null) {
            open(startTool);
            startTool = null;
        }
    }

    public void open(String id) {
        for (Tool t : tools) {
            if (t.id().equals(id) && Config.enabled(id)) {
                active = t;
                t.onOpen();
            }
        }
    }

    public void back() {
        if (active != null) active.blur();
        active = null;
    }

    private int stripX() { return px + pw - 8 - 20 - 6 - tools.size() * 20; }

    private int bx() { return px + 8; }

    private int by() { return py + TOP + 6; }

    private int bw() { return pw - 16; }

    private int bh() { return ph - TOP - 12; }

    private int tileW() { return (bw() - 18) / 4; }

    private int tileX(int i) { return bx() + (i % 4) * (tileW() + 6); }

    private int tileY(int i) { return by() + (i / 4) * 52; }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        Glass.panel(c, px, py, pw, ph);

        boolean backHover = active != null && Glass.in(mx, my, px + 8, py + 4, 120, 16);
        String title = active == null ? "Zeros Hub" : "<  " + active.title();
        c.drawText(textRenderer, title, px + 10, py + 8, backHover ? Glass.accent() : Glass.TEXT, false);

        String tip = null;
        int sx = stripX();
        for (int i = 0; i < tools.size(); i++) {
            Tool t = tools.get(i);
            int ix = sx + i * 20, iy = py + 4;
            boolean on = Config.enabled(t.id());
            boolean hv = Glass.in(mx, my, ix - 1, iy - 1, 18, 18);
            if (t == active || hv) c.fill(ix - 2, iy - 2, ix + 18, iy + 18, t == active ? Glass.accentA(0x55) : 0x26FFFFFF);
            c.drawItem(t.stack(), ix, iy);
            Glass.front(c);
            if (!on) c.fill(ix, iy, ix + 16, iy + 16, 0xB00C121C);
            c.fill(ix + 12, iy + 12, ix + 16, iy + 16, on ? 0xFF7FE3A8 : 0xFF8A8F96);
            if (t.id().equals("chat") && on && ChatStore.I.totalUnread() > 0) c.fill(ix + 12, iy, ix + 16, iy + 4, 0xFFE24B4A);
            Glass.back(c);
            if (hv) tip = t.title() + (on ? "" : " (aus)");
        }

        int gx = px + pw - 8 - 18;
        boolean gh = Glass.in(mx, my, gx - 1, py + 3, 18, 18);
        if (active == settings || gh) c.fill(gx - 2, py + 2, gx + 18, py + 22, active == settings ? Glass.accentA(0x55) : 0x26FFFFFF);
        c.drawItem(gear, gx, py + 4);
        if (gh) tip = "Konfiguration";

        c.fill(px + 6, py + TOP - 1, px + pw - 6, py + TOP, 0x30FFFFFF);

        if (active == null) {
            renderHome(c, mx, my);
        } else {
            active.draw(c, bx(), by(), bw(), bh(), mx, my);
        }
        if (tip != null) c.drawTooltip(textRenderer, Text.literal(tip), mx, my);
    }

    private void renderHome(DrawContext c, int mx, int my) {
        for (int i = 0; i < tools.size(); i++) {
            Tool t = tools.get(i);
            int tx = tileX(i), ty = tileY(i), tw = tileW();
            boolean on = Config.enabled(t.id());
            boolean hv = Glass.in(mx, my, tx, ty, tw, 46);
            Glass.card(c, tx, ty, tw, 46, hv && on);
            c.drawItem(t.stack(), tx + (tw - 16) / 2, ty + 8);
            if (!on) {
                Glass.front(c);
                c.fill(tx + (tw - 16) / 2, ty + 8, tx + (tw - 16) / 2 + 16, ty + 24, 0xB00C121C);
                Glass.back(c);
            }
            String s = textRenderer.trimToWidth(t.title(), tw - 4);
            c.drawText(textRenderer, s, tx + (tw - textRenderer.getWidth(s)) / 2, ty + 31, on ? Glass.TEXT : Glass.MUTED, false);
        }
        String keyName = ZerosHubClient.OPEN != null ? ZerosHubClient.OPEN.getBoundKeyLocalizedText().getString() : "J";
        c.drawText(textRenderer, "Linksklick: öffnen   Rechtsklick: an/aus   " + keyName + ": schließen", bx(), by() + bh() - 10, Glass.MUTED, false);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        if (active != null && btn == 0 && Glass.in(mx, my, px + 8, py + 4, 120, 16)) {
            back();
            return true;
        }
        int sx = stripX();
        for (int i = 0; i < tools.size(); i++) {
            Tool t = tools.get(i);
            if (Glass.in(mx, my, sx + i * 20 - 1, py + 3, 18, 18)) {
                if (btn == 1 || (btn == 0 && hasShiftDown())) {
                    Config.toggle(t.id());
                    if (active == t && !Config.enabled(t.id())) back();
                } else if (btn == 0 && Config.enabled(t.id())) {
                    if (active != null) active.blur();
                    active = t;
                    t.onOpen();
                }
                return true;
            }
        }
        if (Glass.in(mx, my, px + pw - 27, py + 3, 18, 18) && btn == 0) {
            if (active != null) active.blur();
            active = active == settings ? null : settings;
            return true;
        }
        if (active == null) {
            for (int i = 0; i < tools.size(); i++) {
                if (Glass.in(mx, my, tileX(i), tileY(i), tileW(), 46)) {
                    Tool t = tools.get(i);
                    if (btn == 0 && Config.enabled(t.id())) {
                        active = t;
                        t.onOpen();
                    } else if (btn == 1) {
                        Config.toggle(t.id());
                    }
                    return true;
                }
            }
        } else if (active.click(mx, my, btn)) {
            return true;
        }
        return super.mouseClicked(mx, my, btn);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mod) {
        boolean typing = active != null && active.typing();
        if (key == GLFW.GLFW_KEY_ESCAPE && typing) {
            active.blur();
            return true;
        }
        if (active != null && active.key(key, scan, mod)) return true;
        if (!typing && ZerosHubClient.OPEN.matchesKey(key, scan)) {
            close();
            return true;
        }
        return super.keyPressed(key, scan, mod);
    }

    @Override
    public boolean charTyped(char chr, int mod) {
        if (active != null && active.chr(chr)) return true;
        return super.charTyped(chr, mod);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double h, double v) {
        if (active != null && active.scroll(mx, my, v)) return true;
        return super.mouseScrolled(mx, my, h, v);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy) {
        if (active != null && active.drag(mx, my, btn)) return true;
        return super.mouseDragged(mx, my, btn, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int btn) {
        if (active != null) active.release();
        return super.mouseReleased(mx, my, btn);
    }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void close() { client.setScreen(parent); }

    @Override
    public void removed() {
        ChatStore.I.open = null;
        Config.save();
        ChatStore.save();
    }
}
