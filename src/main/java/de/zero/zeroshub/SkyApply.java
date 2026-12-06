package de.zero.zeroshub;

import net.minecraft.client.world.ClientWorld;

/** Alle Aufrufe, die sich zwischen Minecraft-Versionen aendern koennen, liegen hier an einer Stelle. */
public final class SkyApply {
    private SkyApply() {}

    public static void apply(ClientWorld w) {
        Config c = Config.I;
        if (c.skyTime) {
            w.setTime(w.getTime(), c.skyTimeValue, false);
        }
        if (c.skyWeather) {
            w.setRainGradient(c.skyWeatherMode >= 1 ? 1f : 0f);
            w.setThunderGradient(c.skyWeatherMode >= 2 ? 1f : 0f);
        }
    }
}
