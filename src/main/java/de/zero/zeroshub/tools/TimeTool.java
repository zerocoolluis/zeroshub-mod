package de.zero.zeroshub.tools;

import de.zero.zeroshub.Util;
import de.zero.zeroshub.ui.Glass;
import de.zero.zeroshub.ui.Tool;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class TimeTool extends Tool {
    private static long swAcc, swStart;
    private static boolean swRun;
    private static long tTotal = 300_000L, tRemain = 300_000L, tEnd;
    private static boolean tRun;
    private static final DateTimeFormatter HMS = DateTimeFormatter.ofPattern("HH:mm:ss");

    @Override public String id() { return "time"; }

    @Override public String title() { return "Uhrzeit"; }

    @Override protected Item icon() { return Items.CLOCK; }

    public static void tickGlobal(MinecraftClient mc) {
        if (tRun && System.currentTimeMillis() >= tEnd) {
            tRun = false;
            tRemain = 0;
            if (mc.player != null) {
                mc.player.sendMessage(Text.literal("\u00a7b[Zeros Hub] \u00a7fTimer abgelaufen!"), false);
                mc.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.ENTITY_PLAYER_LEVELUP, 1.0f));
            }
        }
    }

    private static long swElapsed() { return swAcc + (swRun ? System.currentTimeMillis() - swStart : 0); }

    private static long tLeft() { return tRun ? Math.max(0, tEnd - System.currentTimeMillis()) : tRemain; }

    private static String fmt(long ms) {
        long s = ms / 1000;
        if (s >= 3600) return String.format(Locale.ROOT, "%d:%02d:%02d", s / 3600, (s / 60) % 60, s % 60);
        return String.format(Locale.ROOT, "%02d:%02d", s / 60, s % 60);
    }

    @Override
    protected void render(DrawContext c, int mx, int my) {
        int lw = 160;
        Glass.card(c, x, y, lw, h, false);
        int rx = x + 8, ry = y + 6;
        if (mc.world != null) {
            label(c, "Minecraft-Zeit", rx, ry, Glass.MUTED);
            Glass.big(c, tr, Util.worldTime(mc.world), rx, ry + 12, 2f, Glass.TEXT);
            label(c, "Tag " + (Util.day(mc.world) + 1), rx, ry + 34, Glass.MUTED);
            String weather = mc.world.isThundering() ? "Gewitter" : mc.world.isRaining() ? "Regen" : "Klar";
            label(c, "Wetter", rx, ry + 54, Glass.MUTED);
            label(c, weather, rx, ry + 64, Glass.TEXT);
        }
        label(c, "Echtzeit", rx, ry + 86, Glass.MUTED);
        label(c, LocalTime.now().format(HMS), rx, ry + 96, Glass.TEXT);
        label(c, "Sitzung", rx, ry + 118, Glass.MUTED);
        label(c, Util.hms(System.currentTimeMillis() - Util.SESSION_START), rx, ry + 128, Glass.TEXT);

        int wx = x + lw + 6, ww = w - lw - 6;
        int half = (h - 6) / 2;

        Glass.card(c, wx, y, ww, half, false);
        label(c, "Stoppuhr", wx + 8, y + 6, Glass.accent());
        long el = swElapsed();
        String tenth = "." + (el / 100) % 10;
        Glass.big(c, tr, fmt(el) + tenth, wx + 8, y + 20, 2f, Glass.TEXT);
        btn(c, wx + 8, y + half - 22, 60, 16, swRun ? "Stopp" : "Start", swRun, mx, my, () -> {
            if (swRun) { swAcc = swElapsed(); swRun = false; }
            else { swStart = System.currentTimeMillis(); swRun = true; }
        });
        btn(c, wx + 74, y + half - 22, 60, 16, "Reset", false, mx, my, () -> { swAcc = 0; swRun = false; });

        int ty = y + half + 6;
        Glass.card(c, wx, ty, ww, h - half - 6, false);
        label(c, "Timer", wx + 8, ty + 6, Glass.accent());
        long left = tLeft();
        Glass.big(c, tr, fmt(left), wx + 8, ty + 20, 2f, left == 0 ? Glass.BAD : Glass.TEXT);
        int py = ty + 42;
        int[] mins = {1, 5, 10, 30};
        for (int i = 0; i < mins.length; i++) {
            final int m = mins[i];
            btn(c, wx + 8 + i * 38, py, 34, 14, m + "m", !tRun && tTotal == m * 60_000L, mx, my, () -> {
                if (!tRun) { tTotal = m * 60_000L; tRemain = tTotal; }
            });
        }
        btn(c, wx + 8, py + 18, 34, 14, "-1m", false, mx, my, () -> {
            if (!tRun) { tTotal = Math.max(60_000L, tTotal - 60_000L); tRemain = tTotal; }
        });
        btn(c, wx + 46, py + 18, 34, 14, "+1m", false, mx, my, () -> {
            if (!tRun) { tTotal += 60_000L; tRemain = tTotal; }
        });
        btn(c, wx + 90, py + 18, 50, 14, tRun ? "Pause" : "Start", tRun, mx, my, () -> {
            if (tRun) { tRemain = tLeft(); tRun = false; }
            else {
                if (tRemain <= 0) tRemain = tTotal;
                tEnd = System.currentTimeMillis() + tRemain;
                tRun = true;
            }
        });
        btn(c, wx + 144, py + 18, 50, 14, "Reset", false, mx, my, () -> { tRun = false; tRemain = tTotal; });
    }
}
