package de.zero.zeroshub.tools;

import de.zero.zeroshub.Config;
import de.zero.zeroshub.Messages;
import de.zero.zeroshub.ui.Glass;
import de.zero.zeroshub.ui.TextField;
import de.zero.zeroshub.ui.Tool;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

import java.util.List;

public class MacrosTool extends Tool {
    private final TextField name = new TextField("Name (z. B. Home)");
    private final TextField cmd = new TextField("Befehl (z. B. /home)");
    private int scroll;

    @Override public String id() { return "macros"; }

    @Override public String title() { return "Makros"; }

    @Override protected Item icon() { return Items.COMMAND_BLOCK; }

    @Override
    protected void render(DrawContext c, int mx, int my) {
        field(c, name, x, y, 110, 16);
        field(c, cmd, x + 114, y, w - 114 - 54, 16);
        btn(c, x + w - 50, y, 50, 16, "+ Neu", true, mx, my, this::add);

        List<Config.Macro> ms = Config.I.macros;
        int top = y + 24, rowH = 24, vis = (h - 24 - 14) / rowH;
        scroll = Math.max(0, Math.min(scroll, Math.max(0, ms.size() - vis)));
        if (ms.isEmpty()) {
            label(c, "Noch keine Makros. Lege Schnellbefehle an, zum Beispiel /home oder /spawn.", x, top + 4, Glass.MUTED);
            label(c, "Ohne / am Anfang wird der Text als normale Chatnachricht gesendet.", x, top + 16, Glass.MUTED);
        }
        for (int i = 0; i < vis && i + scroll < ms.size(); i++) {
            final Config.Macro m = ms.get(i + scroll);
            int ry = top + i * rowH;
            boolean hv = Glass.in(mx, my, x, ry, w, rowH - 2);
            Glass.card(c, x, ry, w, rowH - 2, hv);
            label(c, tr.trimToWidth(m.name, w - 20), x + 8, ry + 3, Glass.TEXT);
            label(c, tr.trimToWidth(m.cmd, w - 20), x + 8, ry + 12, Glass.MUTED);
            hit(x, ry, w, rowH - 2, () -> {
                Messages.runCommand(m.cmd);
                hub.close();
            }, () -> ms.remove(m));
        }
        label(c, "Klick: ausführen   Rechtsklick: löschen", x, y + h - 10, Glass.MUTED);
    }

    private void add() {
        String n = name.get().trim(), cm = cmd.get().trim();
        if (cm.isEmpty()) return;
        Config.Macro m = new Config.Macro();
        m.name = n.isEmpty() ? cm : n;
        m.cmd = cm;
        Config.I.macros.add(m);
        name.set("");
        cmd.set("");
    }

    @Override
    protected void onEnter(TextField f) { add(); }

    @Override
    public boolean scroll(double mx, double my, double amt) {
        scroll = Math.max(0, scroll - (int) Math.signum(amt));
        return true;
    }
}
