package de.zero.zeroshub.tools;

import de.zero.zeroshub.ChatStore;
import de.zero.zeroshub.Messages;
import de.zero.zeroshub.ui.Glass;
import de.zero.zeroshub.ui.TextField;
import de.zero.zeroshub.ui.Tool;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class ChatTool extends Tool {
    private String cur = ChatStore.GLOBAL;
    private final TextField input = new TextField("Nachricht schreiben");
    private final TextField search = new TextField("Spieler suchen");
    private boolean picker;
    private int scroll, maxScroll = Integer.MAX_VALUE, listScroll, pickScroll;
    private int lastLx, lastListW;

    @Override public String id() { return "chat"; }

    @Override public String title() { return "Nachrichten"; }

    @Override protected Item icon() { return Items.WRITABLE_BOOK; }

    public void openWith(String name) {
        cur = name;
        picker = false;
        scroll = 0;
        maxScroll = Integer.MAX_VALUE;
        ChatStore.I.chats.computeIfAbsent(name, k -> new ArrayList<>());
        input.focus = true;
    }

    @Override
    public void onOpen() {
        scroll = 0;
        maxScroll = Integer.MAX_VALUE;
    }

    @Override
    protected void render(DrawContext c, int mx, int my) {
        int listW = 108, chatW = w - listW - 6, lx = x + chatW + 6;
        lastLx = lx;
        lastListW = listW;
        ChatStore st = ChatStore.I;
        st.open = cur;
        st.unread.remove(cur);

        Glass.card(c, lx, y, listW, h, false);
        btn(c, lx + 4, y + 4, listW - 8, 14, picker ? "Zurück" : "+ Neuer Chat", picker, mx, my, () -> {
            picker = !picker;
            pickScroll = 0;
        });
        List<String> names = st.sorted();
        int top = y + 22, bot = y + h - 3, rowH = 15, visible = (bot - top) / rowH;
        listScroll = Math.max(0, Math.min(listScroll, Math.max(0, names.size() - visible)));
        c.enableScissor(lx, top, lx + listW, bot);
        for (int i = 0; i < visible && i + listScroll < names.size(); i++) {
            final String n = names.get(i + listScroll);
            int ry = top + i * rowH;
            boolean sel = n.equals(cur) && !picker;
            boolean hv = Glass.in(mx, my, lx + 3, ry, listW - 6, rowH - 1);
            if (sel) c.fill(lx + 3, ry, lx + listW - 3, ry + rowH - 1, Glass.accentA(0x50));
            else if (hv) c.fill(lx + 3, ry, lx + listW - 3, ry + rowH - 1, 0x25FFFFFF);
            String shown = n.equals(ChatStore.GLOBAL) ? "Öffentlich" : n;
            label(c, tr.trimToWidth(shown, listW - 30), lx + 7, ry + 3, Glass.TEXT);
            int u = st.unread.getOrDefault(n, 0);
            if (u > 0) {
                String s = String.valueOf(Math.min(u, 99));
                int bw = tr.getWidth(s) + 6;
                c.fill(lx + listW - bw - 5, ry + 2, lx + listW - 5, ry + rowH - 3, 0xFFE24B4A);
                c.drawText(tr, s, lx + listW - bw - 2, ry + 3, 0xFFFFFFFF, false);
            }
            hit(lx + 3, ry, listW - 6, rowH - 1, () -> {
                cur = n;
                picker = false;
                scroll = 0;
                maxScroll = Integer.MAX_VALUE;
                input.focus = true;
            }, () -> {
                if (!n.equals(ChatStore.GLOBAL)) {
                    st.chats.remove(n);
                    st.unread.remove(n);
                    st.dirty = true;
                    if (cur.equals(n)) cur = ChatStore.GLOBAL;
                }
            });
        }
        c.disableScissor();

        boolean pub = ChatStore.GLOBAL.equals(cur);
        String title = picker ? "Neuer Chat" : pub ? "Öffentlicher Chat" : "Chat mit " + cur;
        label(c, title, x + 2, y + 3, Glass.accent());
        String hint = picker ? "" : pub ? "sendet öffentlich" : "sendet per /msg";
        label(c, hint, x + chatW - tr.getWidth(hint) - 2, y + 3, Glass.MUTED);
        c.fill(x, y + 14, x + chatW, y + 15, 0x25FFFFFF);

        if (picker) renderPicker(c, x, y + 18, chatW, h - 18, mx, my);
        else renderChat(c, x, y + 18, chatW, h - 18, mx, my);
    }

    private void renderChat(DrawContext c, int cx, int ty, int cw, int th, int mx, int my) {
        List<ChatStore.Msg> list = ChatStore.I.chats.getOrDefault(cur, List.of());
        int top = ty, bot = ty + th - 26;
        boolean pub = ChatStore.GLOBAL.equals(cur);
        if (list.isEmpty()) {
            centered(c, pub ? "Der öffentliche Chat wird hier mitgeschrieben." : "Noch keine Nachrichten.", cx + cw / 2, top + 30, Glass.MUTED);
            if (!pub) centered(c, "Schreib unten los, es geht per /msg raus.", cx + cw / 2, top + 42, Glass.MUTED);
        }
        scroll = Math.max(0, Math.min(scroll, maxScroll));
        int maxBw = (int) (cw * 0.74);
        int yb = bot - 2;
        boolean reached = true;
        c.enableScissor(cx, top, cx + cw, bot);
        for (int i = list.size() - 1; i >= 0; i--) {
            ChatStore.Msg m = list.get(i);
            String s = (pub && !m.mine ? m.from + ": " : "") + m.text;
            List<OrderedText> ls = tr.wrapLines(Text.literal(s), maxBw - 8);
            int iw = 0;
            for (OrderedText o : ls) iw = Math.max(iw, tr.getWidth(o));
            int bw = iw + 8, bh = ls.size() * 10 + 4;
            yb -= bh + 3;
            int dy = yb + scroll;
            if (dy + bh >= top && dy <= bot) {
                int bx = m.mine ? cx + cw - bw - 2 : cx + 2;
                Glass.bubble(c, bx, dy, bw, bh, m.mine);
                for (int k = 0; k < ls.size(); k++) c.drawText(tr, ls.get(k), bx + 4, dy + 3 + k * 10, Glass.TEXT, false);
            }
            if (dy + bh < top) {
                if (i > 0) reached = false;
                break;
            }
        }
        c.disableScissor();
        maxScroll = reached ? Math.max(0, top + 2 - yb) : Integer.MAX_VALUE;

        field(c, input, cx, ty + th - 20, cw - 50, 18);
        btn(c, cx + cw - 46, ty + th - 20, 46, 18, "Senden", false, mx, my, this::send);
    }

    private void renderPicker(DrawContext c, int cx, int ty, int cw, int th, int mx, int my) {
        field(c, search, cx, ty, cw, 16);
        String q = search.get().toLowerCase();
        List<PlayerListEntry> es = new ArrayList<>();
        for (PlayerListEntry e : Messages.entries()) {
            if (q.isEmpty() || e.getProfile().getName().toLowerCase().contains(q)) es.add(e);
        }
        int top = ty + 20, bot = ty + th, rowH = 16, vis = (bot - top) / rowH;
        pickScroll = Math.max(0, Math.min(pickScroll, Math.max(0, es.size() - vis)));
        if (es.isEmpty()) centered(c, "Keine Spieler gefunden.", cx + cw / 2, top + 20, Glass.MUTED);
        for (int i = 0; i < vis && i + pickScroll < es.size(); i++) {
            PlayerListEntry e = es.get(i + pickScroll);
            final String n = e.getProfile().getName();
            int ry = top + i * rowH;
            Glass.card(c, cx, ry, cw, rowH - 2, Glass.in(mx, my, cx, ry, cw, rowH - 2));
            label(c, n, cx + 6, ry + 3, Glass.TEXT);
            String ping = e.getLatency() + " ms";
            label(c, ping, cx + cw - tr.getWidth(ping) - 6, ry + 3, Glass.MUTED);
            hit(cx, ry, cw, rowH - 2, () -> openWith(n));
        }
    }

    private void send() {
        String t = input.get().trim();
        input.focus = true;
        if (t.isEmpty()) return;
        if (ChatStore.GLOBAL.equals(cur)) Messages.sendPublic(t);
        else Messages.sendWhisper(cur, t);
        input.set("");
        scroll = 0;
    }

    @Override
    protected void onEnter(TextField f) {
        if (f == input) send();
    }

    @Override
    public boolean scroll(double mx, double my, double amt) {
        if (mx >= lastLx && mx < lastLx + lastListW) {
            listScroll = Math.max(0, listScroll - (int) Math.signum(amt));
        } else if (picker) {
            pickScroll = Math.max(0, pickScroll - (int) Math.signum(amt));
        } else {
            scroll = (int) Math.max(0, Math.min(maxScroll, scroll + amt * 24));
        }
        return true;
    }
}
