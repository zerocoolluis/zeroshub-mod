package de.zero.zeroshub.tools;

import de.zero.zeroshub.Config;
import de.zero.zeroshub.ui.Glass;
import de.zero.zeroshub.ui.Tool;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

import java.util.Locale;

public class SkyTool extends Tool {
    public static final String[] TINT_NAMES = {"Aus", "Sonnenuntergang", "Neon", "Ozean", "Wald", "Rosé", "Gold", "Dämmerung"};
    public static final int[] TINT_RGB = {0x000000, 0xFF7A3C, 0xB04BFF, 0x2D7DFF, 0x3FBF5A, 0xFF5FA2, 0xFFC83D, 0x0A1030};

    @Override public String id() { return "sky"; }

    @Override public String title() { return "Sky-Studio"; }

    @Override protected Item icon() { return Items.DAYLIGHT_DETECTOR; }

    @Override
    protected void render(DrawContext c, int mx, int my) {
        Config cf = Config.I;
        int yy = y;

        label(c, "Tageszeit", x, yy, Glass.accent());
        yy += 14;
        toggleRow(c, x, yy, w, "Zeit festhalten", cf.skyTime, mx, my, () -> cf.skyTime = !cf.skyTime);
        yy += 18;
        slider(c, x + 4, yy + 2, w - 70, cf.skyTimeValue / 24000.0, v -> cf.skyTimeValue = (int) Math.round(v * 23999));
        int t = cf.skyTimeValue;
        label(c, String.format(Locale.ROOT, "%02d:%02d", ((t / 1000) + 6) % 24, (t % 1000) * 60 / 1000), x + w - 52, yy + 1, Glass.TEXT);
        yy += 16;
        String[] pn = {"Morgen", "Mittag", "Abend", "Nacht", "Mitternacht"};
        int[] pv = {0, 6000, 12000, 14500, 18000};
        int bw = (w - 4 * 4) / 5;
        for (int i = 0; i < 5; i++) {
            final int v = pv[i];
            btn(c, x + i * (bw + 4), yy, bw, 15, pn[i], Math.abs(cf.skyTimeValue - v) < 300, mx, my, () -> cf.skyTimeValue = v);
        }

        yy += 26;
        label(c, "Wetter", x, yy, Glass.accent());
        yy += 14;
        toggleRow(c, x, yy, w, "Wetter festhalten", cf.skyWeather, mx, my, () -> cf.skyWeather = !cf.skyWeather);
        yy += 18;
        String[] wn = {"Klar", "Regen", "Gewitter"};
        int ww = (w - 2 * 4) / 3;
        for (int i = 0; i < 3; i++) {
            final int m = i;
            btn(c, x + i * (ww + 4), yy, ww, 15, wn[i], cf.skyWeatherMode == i, mx, my, () -> cf.skyWeatherMode = m);
        }

        yy += 26;
        label(c, "Farbfilter", x, yy, Glass.accent());
        yy += 14;
        int cw = (w - 7 * 4) / 8;
        for (int i = 0; i < TINT_NAMES.length; i++) {
            final int idx = i;
            int sx = x + i * (cw + 4);
            boolean sel = cf.tint == i;
            c.fill(sx - 1, yy - 1, sx + cw + 1, yy + 17, sel ? 0xFFFFFFFF : 0x30FFFFFF);
            c.fill(sx, yy, sx + cw, yy + 16, i == 0 ? 0xFF1A2230 : 0xFF000000 | TINT_RGB[i]);
            if (i == 0) centered(c, "x", sx + cw / 2, yy + 4, Glass.MUTED);
            hit(sx, yy, cw, 16, () -> cf.tint = idx);
        }
        yy += 20;
        label(c, TINT_NAMES[Math.min(cf.tint, TINT_NAMES.length - 1)], x, yy + 1, Glass.TEXT);
        slider(c, x + 110, yy + 1, w - 160, cf.tintStrength / 100.0, v -> cf.tintStrength = (int) Math.round(v * 100));
        label(c, cf.tintStrength + "%", x + w - 40, yy + 1, Glass.MUTED);

        label(c, "Wirkt nur auf deinem Client. Der Filter liegt über dem Bild und dem HUD.", x, y + h - 10, Glass.MUTED);
    }
}
