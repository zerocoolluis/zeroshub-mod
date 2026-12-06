package de.zero.zeroshub;

import de.zero.zeroshub.tools.SkyTool;
import de.zero.zeroshub.ui.Glass;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public final class HudOverlay {
    private static ItemStack totem;
    private static final DateTimeFormatter HM = DateTimeFormatter.ofPattern("HH:mm");
    private static final List<String> LINES = new ArrayList<>(8);

    private HudOverlay() {}

    public static void render(DrawContext c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;
        Config cfg = Config.I;
        int sw = mc.getWindow().getScaledWidth(), sh = mc.getWindow().getScaledHeight();

        if (Config.enabled("sky") && cfg.tint > 0 && cfg.tint < SkyTool.TINT_RGB.length) {
            int a = (int) (cfg.tintStrength * 0.9);
            c.fill(0, 0, sw, sh, (a << 24) | SkyTool.TINT_RGB[cfg.tint]);
        }

        if (!Config.enabled("hud") || mc.options.debugEnabled || mc.currentScreen != null) return;

        TextRenderer tr = mc.textRenderer;
        var p = mc.player;
        BlockPos bp = p.getBlockPos();
        LINES.clear();
        if (cfg.hudCoords) LINES.add("XYZ  " + bp.getX() + " " + bp.getY() + " " + bp.getZ());
        if (cfg.hudDirection) LINES.add("Richtung  " + Util.compass(p.getYaw()));
        if (cfg.hudBiome) LINES.add("Biom  " + Util.biome(mc));
        if (cfg.hudFps) LINES.add("FPS  " + mc.getCurrentFps());
        if (cfg.hudPing && mc.getNetworkHandler() != null) {
            PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(p.getUuid());
            if (e != null) LINES.add("Ping  " + e.getLatency() + " ms");
        }
        if (cfg.hudTime) LINES.add("Zeit  " + Util.worldTime(mc.world) + "  |  " + LocalTime.now().format(HM));
        int totems = cfg.hudTotems ? Util.count(p, Items.TOTEM_OF_UNDYING) : -1;
        if (LINES.isEmpty() && totems < 0) return;

        int tw = 0;
        for (String s : LINES) tw = Math.max(tw, tr.getWidth(s));
        if (totems >= 0) tw = Math.max(tw, 34);
        int bw = tw + 12;
        int bh = LINES.size() * 10 + 6 + (totems >= 0 ? 18 : 0);
        int bx = (cfg.hudCorner % 2 == 0) ? 4 : sw - bw - 4;
        int by = (cfg.hudCorner < 2) ? 4 : sh - bh - 4;

        Glass.panel(c, bx, by, bw, bh);
        int ty = by + 5;
        for (String s : LINES) {
            c.drawText(tr, s, bx + 6, ty, Glass.TEXT, false);
            ty += 10;
        }
        if (totems >= 0) {
            if (totem == null) totem = new ItemStack(Items.TOTEM_OF_UNDYING);
            c.drawItem(totem, bx + 4, ty);
            c.drawText(tr, "x" + totems, bx + 24, ty + 5, totems == 0 ? Glass.BAD : Glass.OK, false);
        }
    }
}
