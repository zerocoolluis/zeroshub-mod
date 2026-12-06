package de.zero.zeroshub.tools;

import de.zero.zeroshub.Config;
import de.zero.zeroshub.ui.Glass;
import de.zero.zeroshub.ui.Tool;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

public class ComfortTool extends Tool {
    @Override public String id() { return "comfort"; }

    @Override public String title() { return "Komfort"; }

    @Override protected Item icon() { return Items.GOLDEN_CARROT; }

    @Override
    protected void render(DrawContext c, int mx, int my) {
        Config cf = Config.I;
        int ry = y;
        toggleRow(c, x, ry, w, "Nachtsicht (nur visuell, wirkt auf deinem Client)", cf.nightVision, mx, my, () -> cf.nightVision = !cf.nightVision);
        ry += 18;
        toggleRow(c, x, ry, w, "Auto-Sprint (beim Vorwärtslaufen)", cf.autoSprint, mx, my, () -> cf.autoSprint = !cf.autoSprint);
        ry += 28;
        label(c, "Zoom (Taste halten, Standard Z)", x, ry, Glass.accent());
        ry += 14;
        label(c, "Sichtfeld", x, ry, Glass.MUTED);
        slider(c, x + 70, ry + 1, w - 120, (cf.zoomFov - 30) / 40.0, v -> cf.zoomFov = 30 + (int) Math.round(v * 40));
        label(c, String.valueOf(cf.zoomFov), x + w - 36, ry, Glass.TEXT);
        ry += 26;
        label(c, "Tasten ändern: Optionen > Steuerung > Zeros Hub", x, ry, Glass.MUTED);
        label(c, "Hinweis: Auf manchen Servern sind Nachtsicht und Auto-Sprint", x, y + h - 22, Glass.WARN);
        label(c, "nicht erlaubt. Schau vorher in die Serverregeln.", x, y + h - 12, Glass.WARN);
    }
}
