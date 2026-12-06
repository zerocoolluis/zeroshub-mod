package de.zero.zeroshub.tools;

import de.zero.zeroshub.ui.Glass;
import de.zero.zeroshub.ui.TextField;
import de.zero.zeroshub.ui.Tool;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

public class StacksTool extends Tool {
    private final TextField input = new TextField("Zahl eingeben");
    private int stackSize = 64;
    private boolean fromStacks;

    public StacksTool() {
        input.digits = true;
        input.max = 9;
    }

    @Override public String id() { return "stacks"; }

    @Override public String title() { return "Stack-Rechner"; }

    @Override protected Item icon() { return Items.CHEST; }

    @Override
    protected void render(DrawContext c, int mx, int my) {
        label(c, "Eingabe ist", x, y + 3, Glass.MUTED);
        btn(c, x + 70, y, 60, 16, "Items", !fromStacks, mx, my, () -> fromStacks = false);
        btn(c, x + 134, y, 60, 16, "Stacks", fromStacks, mx, my, () -> fromStacks = true);
        label(c, "Stackgröße", x + 210, y + 3, Glass.MUTED);
        int[] sizes = {64, 16, 1};
        for (int i = 0; i < 3; i++) {
            final int s = sizes[i];
            btn(c, x + 272 + i * 30, y, 28, 16, String.valueOf(s), stackSize == s, mx, my, () -> stackSize = s);
        }
        field(c, input, x, y + 24, 200, 18);

        long n = input.get().isEmpty() ? 0 : Long.parseLong(input.get());
        long items = fromStacks ? n * stackSize : n;
        long slots = (items + stackSize - 1) / stackSize;
        long full = items / stackSize, rest = items % stackSize;

        Glass.card(c, x, y + 50, w, h - 50, false);
        int ry = y + 58;
        line(c, "Items gesamt", String.valueOf(items), ry);
        line(c, "Aufgeteilt", full + " Stacks + " + rest + " Items", ry + 14);
        line(c, "Slots", String.valueOf(slots), ry + 28);
        line(c, "Shulkerboxen", String.valueOf((slots + 26) / 27), ry + 42);
        line(c, "Einzelkisten", String.valueOf((slots + 26) / 27), ry + 56);
        line(c, "Doppelkisten", String.valueOf((slots + 53) / 54), ry + 70);
        line(c, "Ofenzeit (10s pro Item)", Util2.dur(items * 10), ry + 88);
        line(c, "Hochofen/Räucherofen (5s)", Util2.dur(items * 5), ry + 102);
        line(c, "Kohle zum Schmelzen", String.valueOf((items + 7) / 8), ry + 116);
    }

    private void line(DrawContext c, String k, String v, int yy) {
        label(c, k, x + 8, yy, Glass.MUTED);
        label(c, v, x + w - 8 - tr.getWidth(v), yy, Glass.TEXT);
    }

    private static final class Util2 {
        static String dur(long s) {
            return String.format(java.util.Locale.ROOT, "%dh %02dm %02ds", s / 3600, (s / 60) % 60, s % 60);
        }
    }
}
