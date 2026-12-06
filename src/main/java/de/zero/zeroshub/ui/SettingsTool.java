package de.zero.zeroshub.ui;

import de.zero.zeroshub.Config;
import de.zero.zeroshub.tools.Tools;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

import java.util.List;

public class SettingsTool extends Tool {
    private static final int[] ACCENTS = {0x6EC6FF, 0x7FE3A8, 0xFF8FB8, 0xFFC857, 0xB59CFF, 0xFF7A59, 0x5EEAD4, 0xE5E7EB};

    @Override public String id() { return "settings"; }

    @Override public String title() { return "Konfiguration"; }

    @Override protected Item icon() { return Items.REPEATER; }

    @Override
    protected void render(DrawContext c, int mx, int my) {
        int yy = y;
        label(c, "Glas-Transparenz", x, yy + 1, Glass.MUTED);
        double t = (Config.I.glassAlpha - 60) / 170.0;
        slider(c, x + 120, yy + 1, w - 170, t, v -> Config.I.glassAlpha = 60 + (int) Math.round(v * 170));
        label(c, Math.round(t * 100) + "%", x + w - 38, yy + 1, Glass.TEXT);

        yy += 20;
        label(c, "Akzentfarbe", x, yy + 3, Glass.MUTED);
        for (int i = 0; i < ACCENTS.length; i++) {
            int sx = x + 120 + i * 20;
            boolean sel = Config.I.accent == ACCENTS[i];
            c.fill(sx - 1, yy - 1, sx + 15, yy + 15, sel ? 0xFFFFFFFF : 0x30FFFFFF);
            c.fill(sx, yy, sx + 14, yy + 14, 0xFF000000 | ACCENTS[i]);
            final int col = ACCENTS[i];
            hit(sx, yy, 14, 14, () -> Config.I.accent = col);
        }

        yy += 26;
        label(c, "Module (Rechtsklick auf die Icons oben schaltet sie ebenfalls)", x, yy, Glass.MUTED);
        yy += 14;
        List<Tool> tools = Tools.all();
        int colW = (w - 8) / 2;
        for (int i = 0; i < tools.size(); i++) {
            Tool tl = tools.get(i);
            int rx = x + (i % 2) * (colW + 8);
            int ry = yy + (i / 2) * 17;
            toggleRow(c, rx, ry, colW, tl.title(), Config.enabled(tl.id()), mx, my, () -> Config.toggle(tl.id()));
        }

        int by = y + h - 18;
        btn(c, x, by, 110, 16, "Aussehen zurücksetzen", false, mx, my, () -> {
            Config.I.glassAlpha = 150;
            Config.I.accent = 0x6EC6FF;
        });
        btn(c, x + w - 80, by, 80, 16, "Speichern", false, mx, my, Config::save);
    }
}
