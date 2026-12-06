package de.zero.zeroshub.tools;

import de.zero.zeroshub.Messages;
import de.zero.zeroshub.ui.Glass;
import de.zero.zeroshub.ui.TextField;
import de.zero.zeroshub.ui.Tool;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

import java.util.ArrayList;
import java.util.List;

public class PlayersTool extends Tool {
    private final TextField search = new TextField("Spieler suchen");
    private int scroll;

    @Override public String id() { return "players"; }

    @Override public String title() { return "Spieler"; }

    @Override protected Item icon() { return Items.PLAYER_HEAD; }

    @Override
    protected void render(DrawContext c, int mx, int my) {
        field(c, search, x, y, w - 120, 16);
        List<PlayerListEntry> all = Messages.entries();
        label(c, all.size() + " online", x + w - 110, y + 4, Glass.MUTED);

        String q = search.get().toLowerCase();
        List<PlayerListEntry> es = new ArrayList<>();
        for (PlayerListEntry e : all) {
            if (q.isEmpty() || e.getProfile().getName().toLowerCase().contains(q)) es.add(e);
        }
        int top = y + 22, rowH = 18, vis = (h - 22 - 12) / rowH;
        scroll = Math.max(0, Math.min(scroll, Math.max(0, es.size() - vis)));
        if (es.isEmpty()) label(c, "Keine Spieler gefunden.", x, top + 4, Glass.MUTED);
        for (int i = 0; i < vis && i + scroll < es.size(); i++) {
            PlayerListEntry e = es.get(i + scroll);
            final String n = e.getProfile().getName();
            int ry = top + i * rowH;
            Glass.card(c, x, ry, w, rowH - 2, Glass.in(mx, my, x, ry, w, rowH - 2));
            label(c, n, x + 8, ry + 4, Glass.TEXT);
            int ping = e.getLatency();
            String p = ping + " ms";
            label(c, p, x + w - 8 - tr.getWidth(p), ry + 4, ping < 80 ? Glass.OK : ping < 200 ? Glass.WARN : Glass.BAD);
            hit(x, ry, w, rowH - 2, () -> {
                hub.open("chat");
                Tool t = Tools.get("chat");
                if (t instanceof ChatTool ct) ct.openWith(n);
            }, () -> mc.keyboard.setClipboard(n));
        }
        label(c, "Klick: Chat öffnen   Rechtsklick: Namen kopieren", x, y + h - 10, Glass.MUTED);
    }

    @Override
    public boolean scroll(double mx, double my, double amt) {
        scroll = Math.max(0, scroll - (int) Math.signum(amt));
        return true;
    }
}
