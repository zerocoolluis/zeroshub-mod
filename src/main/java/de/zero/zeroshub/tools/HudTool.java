package de.zero.zeroshub.tools;

import de.zero.zeroshub.Config;
import de.zero.zeroshub.ui.Glass;
import de.zero.zeroshub.ui.Tool;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

public class HudTool extends Tool {
    @Override public String id() { return "hud"; }

    @Override public String title() { return "HUD"; }

    @Override protected Item icon() { return Items.SPYGLASS; }

    @Override
    protected void render(DrawContext c, int mx, int my) {
        Config cf = Config.I;
        label(c, "Was das HUD anzeigt", x, y, Glass.accent());
        int colW = (w - 8) / 2, ry = y + 14;
        toggleRow(c, x, ry, colW, "Koordinaten", cf.hudCoords, mx, my, () -> cf.hudCoords = !cf.hudCoords);
        toggleRow(c, x + colW + 8, ry, colW, "Richtung", cf.hudDirection, mx, my, () -> cf.hudDirection = !cf.hudDirection);
        ry += 18;
        toggleRow(c, x, ry, colW, "Biom", cf.hudBiome, mx, my, () -> cf.hudBiome = !cf.hudBiome);
        toggleRow(c, x + colW + 8, ry, colW, "FPS", cf.hudFps, mx, my, () -> cf.hudFps = !cf.hudFps);
        ry += 18;
        toggleRow(c, x, ry, colW, "Ping", cf.hudPing, mx, my, () -> cf.hudPing = !cf.hudPing);
        toggleRow(c, x + colW + 8, ry, colW, "Zeit", cf.hudTime, mx, my, () -> cf.hudTime = !cf.hudTime);
        ry += 18;
        toggleRow(c, x, ry, colW, "Totem-Zähler", cf.hudTotems, mx, my, () -> cf.hudTotems = !cf.hudTotems);

        ry += 26;
        label(c, "Position", x, ry, Glass.accent());
        ry += 14;
        String[] cn = {"Oben links", "Oben rechts", "Unten links", "Unten rechts"};
        int bw = (w - 3 * 4) / 4;
        for (int i = 0; i < 4; i++) {
            final int k = i;
            btn(c, x + i * (bw + 4), ry, bw, 16, cn[i], cf.hudCorner == i, mx, my, () -> cf.hudCorner = k);
        }
        label(c, "Das HUD erscheint nur, wenn kein Menü offen ist und F3 aus ist.", x, y + h - 10, Glass.MUTED);
    }
}
