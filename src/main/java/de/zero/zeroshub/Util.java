package de.zero.zeroshub;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;

import java.util.Locale;

public final class Util {
    private static final String[] DIRS = {"N", "NO", "O", "SO", "S", "SW", "W", "NW"};
    private static final String[] DIRS_LONG = {"Norden", "Nordosten", "Osten", "Südosten", "Süden", "Südwesten", "Westen", "Nordwesten"};
    public static final long SESSION_START = System.currentTimeMillis();

    private Util() {}

    private static int idx(float yaw) {
        return (int) Math.floor((MathHelper.wrapDegrees(yaw) + 180f + 22.5f) / 45f) % 8;
    }

    public static String compass(float yaw) { return DIRS[idx(yaw)]; }

    public static String compassLong(float yaw) { return DIRS_LONG[idx(yaw)]; }

    public static String bearing(double dx, double dz) {
        double deg = Math.toDegrees(Math.atan2(dx, -dz));
        if (deg < 0) deg += 360;
        return DIRS[(int) Math.round(deg / 45.0) % 8];
    }

    public static String biome(MinecraftClient mc) {
        if (mc.world == null || mc.player == null) return "?";
        return mc.world.getBiome(mc.player.getBlockPos()).getKey()
                .map(k -> k.getValue().getPath().replace('_', ' ')).orElse("?");
    }

    public static String dimPath(ClientWorld w) {
        return w.getRegistryKey().getValue().getPath();
    }

    public static String dimLabel(String path) {
        return switch (path) {
            case "overworld" -> "Overworld";
            case "the_nether" -> "Nether";
            case "the_end" -> "End";
            default -> path;
        };
    }

    public static String worldTime(ClientWorld w) {
        long t = w.getTimeOfDay() % 24000L;
        if (t < 0) t += 24000L;
        int h = (int) ((t / 1000 + 6) % 24);
        int m = (int) ((t % 1000) * 60 / 1000);
        return String.format(Locale.ROOT, "%02d:%02d", h, m);
    }

    public static long day(ClientWorld w) { return w.getTimeOfDay() / 24000L; }

    public static int count(ClientPlayerEntity p, Item item) {
        int n = 0;
        PlayerInventory inv = p.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack s = inv.getStack(i);
            if (s.isOf(item)) n += s.getCount();
        }
        return n;
    }

    public static String hms(long ms) {
        long s = Math.max(0, ms) / 1000;
        return String.format(Locale.ROOT, "%02d:%02d:%02d", s / 3600, (s / 60) % 60, s % 60);
    }
}
