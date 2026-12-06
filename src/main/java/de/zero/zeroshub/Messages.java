package de.zero.zeroshub;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.network.message.MessageType;
import net.minecraft.network.message.SignedMessage;
import net.minecraft.text.Text;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Messages {
    private static final Pattern IN1 = Pattern.compile("^(\\w{3,16}) whispers to you: (.*)$");
    private static final Pattern IN2 = Pattern.compile("^\\[(\\w{3,16}) -> (?:me|you)\\] (.*)$");
    private static final Pattern OUT1 = Pattern.compile("^You whisper to (\\w{3,16}): (.*)$");
    private static final Pattern OUT2 = Pattern.compile("^\\[(?:me|you) -> (\\w{3,16})\\] (.*)$");

    private Messages() {}

    private static String me() {
        return MinecraftClient.getInstance().getSession().getUsername();
    }

    public static void onChat(Text msg, SignedMessage signed, GameProfile sender, MessageType.Parameters params, Instant ts) {
        String text = msg.getString();
        if (params.type().matchesKey(MessageType.MSG_COMMAND_INCOMING)) {
            String from = params.name().getString();
            ChatStore.I.add(from, false, from, text);
        } else if (params.type().matchesKey(MessageType.MSG_COMMAND_OUTGOING)) {
            Text t = params.targetName();
            ChatStore.I.add(t != null ? t.getString() : "?", true, me(), text);
        } else if (params.type().matchesKey(MessageType.CHAT)) {
            String from = sender != null ? sender.getName() : params.name().getString();
            ChatStore.I.add(ChatStore.GLOBAL, from.equalsIgnoreCase(me()), from, text);
        }
    }

    public static void onGame(Text msg, boolean overlay) {
        if (overlay) return;
        String s = msg.getString();
        Matcher m;
        if ((m = IN1.matcher(s)).matches() || (m = IN2.matcher(s)).matches()) {
            ChatStore.I.add(m.group(1), false, m.group(1), m.group(2));
        } else if ((m = OUT1.matcher(s)).matches() || (m = OUT2.matcher(s)).matches()) {
            ChatStore.I.add(m.group(1), true, me(), m.group(2));
        }
    }

    public static void sendWhisper(String to, String text) {
        ClientPlayNetworkHandler nh = MinecraftClient.getInstance().getNetworkHandler();
        if (nh == null) return;
        for (int i = 0; i < text.length(); i += 200) {
            nh.sendChatCommand("msg " + to + " " + text.substring(i, Math.min(text.length(), i + 200)));
        }
        ChatStore.I.addPending(to, text);
    }

    public static void sendPublic(String text) {
        ClientPlayNetworkHandler nh = MinecraftClient.getInstance().getNetworkHandler();
        if (nh == null) return;
        if (text.startsWith("/")) nh.sendChatCommand(text.substring(1));
        else nh.sendChatMessage(text);
    }

    public static void runCommand(String cmd) {
        sendPublic(cmd);
    }

    public static List<PlayerListEntry> entries() {
        ClientPlayNetworkHandler nh = MinecraftClient.getInstance().getNetworkHandler();
        if (nh == null) return List.of();
        String me = me();
        List<PlayerListEntry> r = new ArrayList<>();
        for (PlayerListEntry e : nh.getPlayerList()) {
            if (!e.getProfile().getName().equalsIgnoreCase(me)) r.add(e);
        }
        r.sort(Comparator.comparing((PlayerListEntry e) -> e.getProfile().getName().toLowerCase()));
        return r;
    }
}
