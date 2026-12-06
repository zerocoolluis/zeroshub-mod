package de.zero.zeroshub;

import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class ChatStore {
    public static ChatStore I = new ChatStore();
    public static final String GLOBAL = "# Global";

    public static class Msg {
        public boolean mine;
        public String from = "";
        public String text = "";
        public long time;
        public transient boolean pending;
    }

    public Map<String, List<Msg>> chats = new LinkedHashMap<>();
    public Map<String, Integer> unread = new HashMap<>();
    public transient String open;
    public transient boolean dirty;

    public void add(String chat, boolean mine, String from, String text) {
        List<Msg> l = chats.computeIfAbsent(chat, k -> new ArrayList<>());
        if (mine && !l.isEmpty()) {
            Msg last = l.get(l.size() - 1);
            if (last.pending && last.text.equals(text)) {
                last.pending = false;
                return;
            }
        }
        push(l, chat, mine, from, text, false);
    }

    public void addPending(String chat, String text) {
        List<Msg> l = chats.computeIfAbsent(chat, k -> new ArrayList<>());
        push(l, chat, true, "", text, true);
    }

    private void push(List<Msg> l, String chat, boolean mine, String from, String text, boolean pending) {
        Msg m = new Msg();
        m.mine = mine;
        m.from = from;
        m.text = text;
        m.time = System.currentTimeMillis();
        m.pending = pending;
        l.add(m);
        while (l.size() > 300) l.remove(0);
        if (!mine && !GLOBAL.equals(chat) && !chat.equals(open)) unread.merge(chat, 1, Integer::sum);
        dirty = true;
    }

    public int totalUnread() {
        int n = 0;
        for (int v : unread.values()) n += v;
        return n;
    }

    public List<String> sorted() {
        chats.computeIfAbsent(GLOBAL, k -> new ArrayList<>());
        List<String> r = new ArrayList<>(chats.keySet());
        r.remove(GLOBAL);
        r.sort(Comparator.comparingLong((String k) -> {
            List<Msg> l = chats.get(k);
            return l == null || l.isEmpty() ? 0L : l.get(l.size() - 1).time;
        }).reversed());
        r.add(0, GLOBAL);
        return r;
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("zeroshub_chats.json");
    }

    public static void load() {
        try {
            Path p = path();
            if (Files.exists(p)) {
                ChatStore s = Config.GSON.fromJson(Files.readString(p), ChatStore.class);
                if (s != null) I = s;
            }
        } catch (Exception e) {
            ZerosHubClient.LOG.warn("Chats konnten nicht geladen werden", e);
        }
        if (I.chats == null) I.chats = new LinkedHashMap<>();
        if (I.unread == null) I.unread = new HashMap<>();
    }

    public static void save() {
        try {
            Files.writeString(path(), Config.GSON.toJson(I));
            I.dirty = false;
        } catch (Exception e) {
            ZerosHubClient.LOG.warn("Chats konnten nicht gespeichert werden", e);
        }
    }
}
