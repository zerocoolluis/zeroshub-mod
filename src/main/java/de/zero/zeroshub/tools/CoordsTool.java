package de.zero.zeroshub.tools;

import de.zero.zeroshub.Config;
import de.zero.zeroshub.Util;
import de.zero.zeroshub.ui.Glass;
import de.zero.zeroshub.ui.TextField;
import de.zero.zeroshub.ui.Tool;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;

import java.util.List;

public class CoordsTool extends Tool {
    private final TextField name = new TextField("Name des Punkts");
    private int scroll;
    private String note = "";
    private long noteUntil;

    @Override public String id() { return "coords"; }

    @Override public String title() { return "Koordinaten"; }

    @Override protected Item icon() { return Items.COMPASS; }

    private void say(String s) {
        note = s;
        noteUntil = System.currentTimeMillis() + 2500;
    }

    @Override
    protected void render(DrawContext c, int mx, int my) {
        if (mc.player == null || mc.world == null) {
            label(c, "Nur in einer Welt verfügbar.", x, y, Glass.MUTED);
            return;
        }
        BlockPos bp = mc.player.getBlockPos();
        float yaw = mc.player.getYaw();
        String dim = Util.dimPath(mc.world);
        int lw = 176;
        Glass.card(c, x, y, lw, h, false);
        int rx = x + 8, ry = y + 6;
        row(c, "Position", bp.getX() + "   " + bp.getY() + "   " + bp.getZ(), rx, ry);
        row(c, "Biom", Util.biome(mc), rx, ry + 22);
        row(c, "Dimension", Util.dimLabel(dim), rx, ry + 44);
        row(c, "Blickrichtung", Util.compassLong(yaw) + " (" + Util.compass(yaw) + ")", rx, ry + 66);
        String conv = "-";
        String convKey = "Umrechnung";
        if (dim.equals("overworld")) { convKey = "Nether-Position"; conv = Math.floorDiv(bp.getX(), 8) + "   " + Math.floorDiv(bp.getZ(), 8); }
        else if (dim.equals("the_nether")) { convKey = "Overworld-Position"; conv = (bp.getX() * 8) + "   " + (bp.getZ() * 8); }
        row(c, convKey, conv, rx, ry + 88);
        row(c, "Chunk", (bp.getX() >> 4) + "   " + (bp.getZ() >> 4) + "   (im Chunk " + (bp.getX() & 15) + "/" + (bp.getZ() & 15) + ")", rx, ry + 110);

        btn(c, x + 6, y + h - 40, lw - 12, 16, "XYZ kopieren", false, mx, my, () -> {
            mc.keyboard.setClipboard(bp.getX() + " " + bp.getY() + " " + bp.getZ());
            say("Koordinaten kopiert");
        });
        final String convCopy = conv;
        btn(c, x + 6, y + h - 20, lw - 12, 16, "Umrechnung kopieren", false, mx, my, () -> {
            mc.keyboard.setClipboard(convCopy.replaceAll("\\s+", " "));
            say("Umrechnung kopiert");
        });

        int wx = x + lw + 6, ww = w - lw - 6;
        Glass.card(c, wx, y, ww, h, false);
        label(c, "Wegpunkte", wx + 8, y + 6, Glass.accent());
        field(c, name, wx + 6, y + 18, ww - 62, 16);
        btn(c, wx + ww - 52, y + 18, 46, 16, "Hier", false, mx, my, () -> {
            Config.Waypoint wp = new Config.Waypoint();
            String n = name.get().trim();
            wp.name = n.isEmpty() ? "Punkt " + (Config.I.waypoints.size() + 1) : n;
            wp.x = bp.getX();
            wp.y = bp.getY();
            wp.z = bp.getZ();
            wp.dim = dim;
            Config.I.waypoints.add(wp);
            name.set("");
            say("Gespeichert");
        });

        List<Config.Waypoint> wps = Config.I.waypoints;
        int top = y + 40, bot = y + h - 16, rowH = 22, vis = (bot - top) / rowH;
        scroll = Math.max(0, Math.min(scroll, Math.max(0, wps.size() - vis)));
        if (wps.isEmpty()) {
            label(c, "Noch keine Wegpunkte.", wx + 8, top + 4, Glass.MUTED);
            label(c, "Speichere deine Basis, Portale", wx + 8, top + 16, Glass.MUTED);
            label(c, "und Farmen mit \"Hier\".", wx + 8, top + 26, Glass.MUTED);
        }
        for (int i = 0; i < vis && i + scroll < wps.size(); i++) {
            final Config.Waypoint wp = wps.get(i + scroll);
            int ly = top + i * rowH;
            boolean hv = Glass.in(mx, my, wx + 4, ly, ww - 8, rowH - 2);
            Glass.card(c, wx + 4, ly, ww - 8, rowH - 2, hv);
            label(c, tr.trimToWidth(wp.name, ww - 20), wx + 9, ly + 2, Glass.TEXT);
            String info;
            if (wp.dim.equals(dim)) {
                double dx = wp.x - bp.getX(), dz = wp.z - bp.getZ();
                info = wp.x + " " + wp.y + " " + wp.z + "  " + (int) Math.sqrt(dx * dx + dz * dz) + "m " + Util.bearing(dx, dz);
            } else {
                info = wp.x + " " + wp.y + " " + wp.z + "  (" + Util.dimLabel(wp.dim) + ")";
            }
            label(c, tr.trimToWidth(info, ww - 20), wx + 9, ly + 11, Glass.MUTED);
            hit(wx + 4, ly, ww - 8, rowH - 2, () -> {
                mc.keyboard.setClipboard(wp.x + " " + wp.y + " " + wp.z);
                say("Kopiert: " + wp.name);
            }, () -> wps.remove(wp));
        }
        if (System.currentTimeMillis() < noteUntil) label(c, note, wx + 8, y + h - 12, Glass.OK);
        else label(c, "Klick: kopieren   Rechtsklick: löschen", wx + 8, y + h - 12, Glass.MUTED);
    }

    private void row(DrawContext c, String k, String v, int rx, int ry) {
        label(c, k, rx, ry, Glass.MUTED);
        label(c, tr.trimToWidth(v, 160), rx, ry + 10, Glass.TEXT);
    }

    @Override
    public boolean scroll(double mx, double my, double amt) {
        scroll = Math.max(0, scroll - (int) Math.signum(amt));
        return true;
    }
}
