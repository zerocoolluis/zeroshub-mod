package de.zero.zeroshub.tools;

import de.zero.zeroshub.Config;
import de.zero.zeroshub.ui.Glass;
import de.zero.zeroshub.ui.HubScreen;
import de.zero.zeroshub.ui.Tool;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.resource.ResourcePackManager;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;

public class TotemTool extends Tool {
    private static final String PACK = "ZerosTotem";
    private static final int[] PAL = {
            0x1B1B1B, 0x555555, 0xAAAAAA, 0xFFFFFF, 0x7A2E12, 0xC0561F, 0xE8A33D, 0xFFE680,
            0x1B6E2C, 0x2F9E44, 0x7FE3A8, 0x2D7DFF, 0x6A4FB3, 0xB04BFF, 0xFF5FA2, 0xE24B4A};
    private static final String[] TEMPLATE = {
            "................",
            ".....oooooo.....",
            "....oYYyyYYo....",
            "...oYyyyyyyYo...",
            "..oYyGyyyyGyYo..",
            "..oyyGGyyGGyyo..",
            "..oyyyyyyyyyyo..",
            "...oyyyyyyyyo...",
            "...ooyyyyyyoo...",
            ".oooyyyooyyyooo.",
            ".oYyyoyyyyoyyYo.",
            ".oyyyoyyyyoyyyo.",
            "..ooo.oyyo.ooo..",
            "......oyyo......",
            "......oyyo......",
            ".......oo......."};

    private final int[] px = new int[256];
    private final Deque<int[]> undo = new ArrayDeque<>();
    private int tool, r = 232, g = 197, b = 71;
    private boolean grid = true, mirror, ready;
    private String status = "";
    private int gx, gy;

    @Override public String id() { return "totem"; }

    @Override public String title() { return "Totem-Editor"; }

    @Override protected Item icon() { return Items.TOTEM_OF_UNDYING; }

    @Override
    public void init(HubScreen hub) {
        super.init(hub);
        if (!ready) {
            ready = true;
            if (Config.I.totem != null && Config.I.totem.length == 256) System.arraycopy(Config.I.totem, 0, px, 0, 256);
            else template();
        }
    }

    private void template() {
        for (int yy = 0; yy < 16; yy++) {
            for (int xx = 0; xx < 16; xx++) {
                px[yy * 16 + xx] = switch (TEMPLATE[yy].charAt(xx)) {
                    case 'o' -> 0xFF3A2A10;
                    case 'Y' -> 0xFFFFE680;
                    case 'y' -> 0xFFE8C547;
                    case 'G' -> 0xFF2F9E44;
                    default -> 0;
                };
            }
        }
    }

    private int color() { return 0xFF000000 | (r << 16) | (g << 8) | b; }

    private void setColor(int rgb) {
        r = (rgb >> 16) & 255;
        g = (rgb >> 8) & 255;
        b = rgb & 255;
    }

    private void push() {
        undo.push(px.clone());
        if (undo.size() > 40) undo.removeLast();
    }

    private void set(int cx, int cy, int col) {
        px[cy * 16 + cx] = col;
        if (mirror) px[cy * 16 + (15 - cx)] = col;
    }

    private void flood(int sx, int sy, int col) {
        int target = px[sy * 16 + sx];
        if (target == col) return;
        ArrayDeque<Integer> q = new ArrayDeque<>();
        q.add(sy * 16 + sx);
        while (!q.isEmpty()) {
            int i = q.poll();
            if (px[i] != target) continue;
            px[i] = col;
            int xx = i % 16, yy = i / 16;
            if (xx > 0) q.add(i - 1);
            if (xx < 15) q.add(i + 1);
            if (yy > 0) q.add(i - 16);
            if (yy < 15) q.add(i + 16);
        }
    }

    private void paint(double mx, double my, boolean first) {
        int cx = (int) Math.floor((mx - gx) / 8), cy = (int) Math.floor((my - gy) / 8);
        if (cx < 0 || cy < 0 || cx > 15 || cy > 15) return;
        if (tool == 3) {
            int p = px[cy * 16 + cx];
            if ((p >>> 24) != 0) setColor(p & 0xFFFFFF);
            tool = 0;
            return;
        }
        if (first) push();
        switch (tool) {
            case 0 -> set(cx, cy, color());
            case 1 -> set(cx, cy, 0);
            case 2 -> flood(cx, cy, color());
            default -> {}
        }
    }

    @Override
    protected boolean onDrag(double mx, double my, int btn) {
        if (btn == 0 && (tool == 0 || tool == 1)) {
            paint(mx, my, false);
            return true;
        }
        return false;
    }

    @Override
    protected void render(DrawContext c, int mx, int my) {
        gx = x + 4;
        gy = y + 4;
        for (int yy = 0; yy < 16; yy++) {
            for (int xx = 0; xx < 16; xx++) {
                int p = px[yy * 16 + xx];
                int cx = gx + xx * 8, cy = gy + yy * 8;
                if ((p >>> 24) == 0) c.fill(cx, cy, cx + 8, cy + 8, ((xx + yy) & 1) == 0 ? 0xFF2A3240 : 0xFF222936);
                else c.fill(cx, cy, cx + 8, cy + 8, p);
            }
        }
        if (grid) {
            for (int i = 0; i <= 16; i++) {
                c.fill(gx + i * 8, gy, gx + i * 8 + 1, gy + 128, 0x22FFFFFF);
                c.fill(gx, gy + i * 8, gx + 128, gy + i * 8 + 1, 0x22FFFFFF);
            }
        }
        if (mirror) c.fill(gx + 64, gy, gx + 65, gy + 128, Glass.accentA(0x90));
        if (Glass.in(mx, my, gx, gy, 128, 128)) {
            int hx = gx + ((mx - gx) / 8) * 8, hy = gy + ((my - gy) / 8) * 8;
            c.fill(hx, hy, hx + 8, hy + 1, 0xFFFFFFFF);
            c.fill(hx, hy + 7, hx + 8, hy + 8, 0xFFFFFFFF);
            c.fill(hx, hy, hx + 1, hy + 8, 0xFFFFFFFF);
            c.fill(hx + 7, hy, hx + 8, hy + 8, 0xFFFFFFFF);
        }
        hitAt(gx, gy, 128, 128, (a, b2) -> paint(a, b2, true), (a, b2) -> {
            int cx = (int) Math.floor((a - gx) / 8), cy = (int) Math.floor((b2 - gy) / 8);
            if (cx >= 0 && cy >= 0 && cx < 16 && cy < 16 && (px[cy * 16 + cx] >>> 24) != 0) setColor(px[cy * 16 + cx] & 0xFFFFFF);
        });

        // Vorschau
        label(c, "Vorschau", gx, gy + 134, Glass.MUTED);
        c.fill(gx, gy + 145, gx + 40, gy + 185, 0x40000000);
        previewAt(c, gx + 4, gy + 149, 2);
        c.fill(gx + 46, gy + 145, gx + 62, gy + 161, 0x40000000);
        previewAt(c, gx + 46, gy + 145, 1);

        int rx = x + 146;
        String[] tn = {"Stift", "Radierer", "Füllen", "Pipette"};
        for (int i = 0; i < 4; i++) {
            final int t = i;
            btn(c, rx + i * 54, y + 2, 50, 16, tn[i], tool == i, mx, my, () -> tool = t);
        }

        for (int i = 0; i < 16; i++) {
            int sx = rx + (i % 8) * 14, sy = y + 26 + (i / 8) * 14;
            c.fill(sx - 1, sy - 1, sx + 13, sy + 13, 0x40FFFFFF);
            c.fill(sx, sy, sx + 12, sy + 12, 0xFF000000 | PAL[i]);
            final int col = PAL[i];
            hit(sx, sy, 12, 12, () -> { setColor(col); tool = 0; });
        }
        c.fill(rx + 120, y + 25, rx + 150, y + 55, 0xFFFFFFFF);
        c.fill(rx + 121, y + 26, rx + 149, y + 54, color());

        String[] cn = {"R", "G", "B"};
        for (int i = 0; i < 3; i++) {
            final int ch = i;
            int sy = y + 62 + i * 14;
            label(c, cn[i], rx, sy, Glass.MUTED);
            int val = i == 0 ? r : i == 1 ? g : b;
            slider(c, rx + 12, sy, 120, val / 255.0, v -> {
                int n = (int) Math.round(v * 255);
                if (ch == 0) r = n; else if (ch == 1) g = n; else b = n;
            });
            label(c, String.valueOf(val), rx + 138, sy, Glass.TEXT);
        }

        int by = y + 108;
        btn(c, rx, by, 66, 16, "Rückgängig", false, mx, my, () -> { if (!undo.isEmpty()) System.arraycopy(undo.pop(), 0, px, 0, 256); });
        btn(c, rx + 70, by, 66, 16, "Leeren", false, mx, my, () -> { push(); java.util.Arrays.fill(px, 0); });
        btn(c, rx + 140, by, 66, 16, "Vorlage", false, mx, my, () -> { push(); template(); });
        btn(c, rx, by + 20, 66, 16, grid ? "Raster: an" : "Raster: aus", grid, mx, my, () -> grid = !grid);
        btn(c, rx + 70, by + 20, 66, 16, mirror ? "Spiegel: an" : "Spiegel: aus", mirror, mx, my, () -> mirror = !mirror);
        btn(c, rx + 140, by + 20, 66, 16, "Laden", false, mx, my, this::load);
        btn(c, rx, by + 44, 206, 18, "Speichern und im Spiel aktivieren", true, mx, my, this::save);

        label(c, status.isEmpty() ? "Rechtsklick = Farbe aufnehmen" : status, rx, y + h - 12, status.startsWith("Fehler") ? Glass.BAD : Glass.MUTED);
    }

    private void previewAt(DrawContext c, int ox, int oy, int s) {
        for (int i = 0; i < 256; i++) {
            if ((px[i] >>> 24) == 0) continue;
            int cx = ox + (i % 16) * s, cy = oy + (i / 16) * s;
            c.fill(cx, cy, cx + s, cy + s, px[i]);
        }
    }

    private Path texPath() {
        return mc.getResourcePackDir().resolve(PACK).resolve("assets/minecraft/textures/item/totem_of_undying.png");
    }

    private void save() {
        try {
            Path tex = texPath();
            Path dir = mc.getResourcePackDir().resolve(PACK);
            Files.createDirectories(tex.getParent());
            Files.writeString(dir.resolve("pack.mcmeta"), "{\"pack\":{\"pack_format\":42,\"description\":\"Zeros Hub Totem\"}}");
            BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
            for (int i = 0; i < 256; i++) img.setRGB(i % 16, i / 16, px[i]);
            ImageIO.write(img, "png", tex.toFile());
            Config.I.totem = px.clone();
            Config.save();
            ResourcePackManager m = mc.getResourcePackManager();
            m.scanPacks();
            if (m.enable("file/" + PACK)) mc.options.refreshResourcePacks(m);
            else mc.reloadResources();
            status = "Gespeichert, Pack wird geladen";
        } catch (Exception e) {
            status = "Fehler: " + e.getMessage();
        }
    }

    private void load() {
        try {
            Path tex = texPath();
            if (!Files.exists(tex)) { status = "Noch keine gespeicherte Datei"; return; }
            BufferedImage img = ImageIO.read(tex.toFile());
            push();
            for (int i = 0; i < 256; i++) {
                px[i] = img.getRGB((i % 16) * img.getWidth() / 16, (i / 16) * img.getHeight() / 16);
            }
            status = "Geladen";
        } catch (Exception e) {
            status = "Fehler: " + e.getMessage();
        }
    }
}
