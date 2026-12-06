package de.zero.zeroshub;

import de.zero.zeroshub.tools.TimeTool;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public final class Features {
    private static boolean zooming, sprintByUs, nvByUs;
    private static int prevFov = 70, saveTick;

    private Features() {}

    public static void tick(MinecraftClient mc) {
        TimeTool.tickGlobal(mc);
        if (++saveTick > 1200) {
            saveTick = 0;
            if (ChatStore.I.dirty) ChatStore.save();
        }
        if (mc.player == null || mc.world == null) return;

        if (Config.enabled("sky")) SkyApply.apply(mc.world);

        boolean comfort = Config.enabled("comfort");

        if (comfort && Config.I.nightVision) {
            StatusEffectInstance e = mc.player.getStatusEffect(StatusEffects.NIGHT_VISION);
            if (e == null || (!e.isInfinite() && e.getDuration() < 400)) {
                mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 100000, 0, true, false, false));
            }
            nvByUs = true;
        } else if (nvByUs) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            nvByUs = false;
        }

        if (comfort && Config.I.autoSprint && mc.currentScreen == null) {
            if (mc.options.forwardKey.isPressed() && !mc.options.sneakKey.isPressed()) {
                mc.options.sprintKey.setPressed(true);
                sprintByUs = true;
            } else if (sprintByUs) {
                mc.options.sprintKey.setPressed(false);
                sprintByUs = false;
            }
        } else if (sprintByUs) {
            mc.options.sprintKey.setPressed(false);
            sprintByUs = false;
        }

        SimpleOption<Integer> fov = mc.options.getFov();
        boolean want = comfort && ZerosHubClient.ZOOM != null && ZerosHubClient.ZOOM.isPressed() && mc.currentScreen == null;
        if (want) {
            if (!zooming) {
                prevFov = fov.getValue();
                zooming = true;
            }
            int target = Math.max(30, Math.min(110, Config.I.zoomFov));
            if (fov.getValue() != target) fov.setValue(target);
        } else if (zooming) {
            fov.setValue(Math.max(30, Math.min(110, prevFov)));
            zooming = false;
        }
    }
}
