package de.zero.zeroshub;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Config {
    public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static Config I = new Config();

    public Set<String> disabled = new HashSet<>();
    public int glassAlpha = 150;
    public int accent = 0x6EC6FF;

    public boolean hudCoords = true, hudDirection = true, hudBiome = false, hudFps = true,
            hudPing = false, hudTime = true, hudTotems = true;
    public int hudCorner = 0;

    public boolean skyTime = false, skyWeather = false;
    public int skyTimeValue = 6000, skyWeatherMode = 0;
    public int tint = 0, tintStrength = 35;

    public boolean nightVision = false, autoSprint = false;
    public int zoomFov = 30;

    public List<Waypoint> waypoints = new ArrayList<>();
    public List<Macro> macros = new ArrayList<>();
    public List<String> notes = new ArrayList<>(List.of("", "", ""));
    public int[] totem = null;

    public static class Waypoint {
        public String name = "";
        public int x, y, z;
        public String dim = "overworld";
    }

    public static class Macro {
        public String name = "";
        public String cmd = "";
    }

    public static boolean enabled(String id) {
        return !I.disabled.contains(id);
    }

    public static void toggle(String id) {
        if (!I.disabled.remove(id)) I.disabled.add(id);
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("zeroshub.json");
    }

    public static void load() {
        try {
            Path p = path();
            if (Files.exists(p)) {
                Config c = GSON.fromJson(Files.readString(p), Config.class);
                if (c != null) I = c;
            }
        } catch (Exception e) {
            ZerosHubClient.LOG.warn("Config konnte nicht geladen werden", e);
        }
        if (I.notes == null) I.notes = new ArrayList<>();
        while (I.notes.size() < 3) I.notes.add("");
        if (I.disabled == null) I.disabled = new HashSet<>();
        if (I.waypoints == null) I.waypoints = new ArrayList<>();
        if (I.macros == null) I.macros = new ArrayList<>();
    }

    public static void save() {
        try {
            Files.writeString(path(), GSON.toJson(I));
        } catch (Exception e) {
            ZerosHubClient.LOG.warn("Config konnte nicht gespeichert werden", e);
        }
    }
}
