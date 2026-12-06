package de.zero.zeroshub;

import de.zero.zeroshub.ui.Glass;
import de.zero.zeroshub.ui.HubScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ZerosHubClient implements ClientModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("zeroshub");
    public static KeyBinding OPEN;
    public static KeyBinding ZOOM;

    @Override
    public void onInitializeClient() {
        Config.load();
        ChatStore.load();

        OPEN = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.zeroshub.open",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_J,
                "key.categories.zeroshub"
        ));
        ZOOM = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.zeroshub.zoom",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_Z,
                "key.categories.zeroshub"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN.wasPressed()) {
                if (client.player != null) {
                    if (client.currentScreen == null) {
                        client.setScreen(new HubScreen(null, null));
                    } else if (client.currentScreen instanceof HubScreen hub) {
                        hub.close();
                    }
                }
            }
            Features.tick(client);
        });

        HudRenderCallback.EVENT.register((ctx, tickCounter) -> HudOverlay.render(ctx));

        ClientReceiveMessageEvents.CHAT.register(Messages::onChat);
        ClientReceiveMessageEvents.GAME.register(Messages::onGame);

        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof InventoryScreen)) return;
            final int bx = (w - 176) / 2 + 176 - 56;
            final int by = (h - 166) / 2 - 20;
            ScreenEvents.afterRender(screen).register((s, ctx, mx, my, delta) -> {
                if (!Config.enabled("calc")) return;
                Glass.button(ctx, client.textRenderer, bx, by, 56, 16, "Rechner", Glass.in(mx, my, bx, by, 56, 16), false);
            });
            ScreenMouseEvents.allowMouseClick(screen).register((s, mx, my, btn) -> {
                if (btn == 0 && Config.enabled("calc") && Glass.in(mx, my, bx, by, 56, 16)) {
                    client.setScreen(new HubScreen(screen, "calc"));
                    return false;
                }
                return true;
            });
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(c -> {
            Config.save();
            ChatStore.save();
        });
    }
}
