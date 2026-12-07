package com.github.kdgaming0.scaleme.util;

//? if >=1.21.9 {
import com.github.kdgaming0.scaleme.config.override.PlayerOverride;
import com.github.kdgaming0.scaleme.config.override.PlayerOverrides;

import java.util.Collection;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

// Who is in your Hypixel party, for player overrides with a My Party entry. Hypixel only says when asked, so the
// party is asked for on each world change, shortly after a chat line about the party, and once a minute otherwise,
// and only while an enabled override has a My Party entry. Each loader sends the request and feeds the answer in from
// platform/.
public final class HypixelParty {
    private static final long REFRESH_MILLIS = 60_000L;
    private static final long AFTER_CHAT_MILLIS = 1_500L;
    private static final long CHAT_GAP_MILLIS = 10_000L;

    private static Set<UUID> members = Set.of();
    private static long nextRequestAt;
    private static long lastRequestAt;
    private static Runnable requester = () -> {
    };

    private HypixelParty() {
    }

    public static void setRequester(Runnable request) {
        requester = request;
    }

    public static boolean contains(UUID player) {
        return members.contains(player);
    }

    public static boolean inParty() {
        return !members.isEmpty();
    }

    public static void onPartyInfo(boolean inParty, Collection<UUID> uuids) {
        Set<UUID> now = inParty ? Set.copyOf(uuids) : Set.of();
        if (now.equals(members)) return;
        members = now;
        PlayerOverrides.changed();
    }

    static void onLocation() {
        nextRequestAt = 0L;
    }

    // Hypixel's party messages, such as "X joined the party." or "The party was disbanded". Lines with ": " are what
    // someone typed ("Party > X: ...", "X: ..."), and chat brings a request forward at most once per CHAT_GAP_MILLIS.
    public static void onChat(String message) {
        String text = message.toLowerCase(Locale.ROOT);
        if (!text.contains("party") || text.contains(": ")) return;
        if (text.contains("joined") || text.contains("left") || text.contains("removed") || text.contains("kicked")
                || text.contains("disband") || text.contains("transferred")) {
            long at = Math.max(System.currentTimeMillis() + AFTER_CHAT_MILLIS, lastRequestAt + CHAT_GAP_MILLIS);
            nextRequestAt = Math.min(nextRequestAt, at);
        }
    }

    public static void tick() {
        long now = System.currentTimeMillis();
        if (now < nextRequestAt || HypixelLocation.zone() == HypixelLocation.Zone.OFF_HYPIXEL || !wanted()) return;
        nextRequestAt = now + REFRESH_MILLIS;
        lastRequestAt = now;
        requester.run();
    }

    // Not PlayerOverrides.anyEnabled(), which counts My Party only once a party is known.
    private static boolean wanted() {
        for (PlayerOverride override : PlayerOverrides.all()) {
            if (!override.enabled) continue;
            for (PlayerOverride.Entry entry : override.entries) {
                if (entry.type == PlayerOverride.Type.PARTY) return true;
            }
        }
        return false;
    }

    static void reset() {
        nextRequestAt = 0L;
        lastRequestAt = 0L;
        if (!members.isEmpty()) {
            members = Set.of();
            PlayerOverrides.changed();
        }
    }
}
//?}
