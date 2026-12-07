package com.github.kdgaming0.scaleme.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

//? if >=1.21.9 {
import com.github.kdgaming0.scaleme.command.ScaleMeCommands;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.Optional;
//?}

// Tracks where the player is on Hypixel. An unknown location counts as a minigame, the strictest zone for most settings.
// Each loader feeds Hypixel's packets in from platform/: hm-api on Fabric, Hypixel's Mod API library on NeoForge.
public final class HypixelLocation {
    public enum Zone {OFF_HYPIXEL, OPEN, MINIGAME, DUNGEON}

    private static final long SWITCH_GRACE_MILLIS = 3000L;

    private static Zone zone = Zone.OFF_HYPIXEL;
    private static ClientLevel lastLevel;
    private static long switchEndsAt;
    private static boolean noticeShown;
    //? if >=1.21.9 {
    private static boolean onSkyblock;
    private static String skyblockArea;
    private static ClientLevel areaLevel;
    private static long areaArrivedAt;
    //?}

    private HypixelLocation() {
    }

    public static Zone zone() {
        if (zone == Zone.OFF_HYPIXEL) return zone;

        ClientLevel level = Minecraft.getInstance().level;
        if (level != lastLevel) {
            lastLevel = level;
            switchEndsAt = System.currentTimeMillis() + SWITCH_GRACE_MILLIS;
        }

        if (switchEndsAt != 0L) {
            if (System.currentTimeMillis() < switchEndsAt) return Zone.MINIGAME;
            switchEndsAt = 0L;
        }

        return zone;
    }

    //? if >=1.21.9 {
    // Hypixel greets every client that connects.
    public static void onHello() {
        if (zone == Zone.OFF_HYPIXEL) zone = Zone.MINIGAME;
    }

    public static void onLocation(Optional<String> serverType, Optional<String> map, Optional<String> lobbyName) {
        lastLevel = Minecraft.getInstance().level;
        switchEndsAt = 0L;
        zone = zoneOf(serverType, map, lobbyName);
        onSkyblock = serverType.filter("SKYBLOCK"::equals).isPresent();
        skyblockArea = onSkyblock ? map.orElse(null) : null;
        areaLevel = lastLevel;
        areaArrivedAt = System.currentTimeMillis();
        if (skyblockArea != null) SkyblockAreas.visited(skyblockArea);
        HypixelParty.onLocation();
        showNotice();
    }

    // Stays true while switching between SkyBlock islands, so only the area is unknown then.
    public static boolean onSkyblock() {
        return zone() != Zone.OFF_HYPIXEL && onSkyblock;
    }

    // The SkyBlock island you are on, such as Hub or Dungeon Hub; null off SkyBlock or until the new world's location arrives.
    public static String skyblockArea() {
        return onSkyblock() && Minecraft.getInstance().level == areaLevel ? skyblockArea : null;
    }

    // Each tick. The location can arrive just before the new world: the first world change soon after it takes the
    // area along.
    public static void tick() {
        ClientLevel level = Minecraft.getInstance().level;
        if (areaArrivedAt == 0L || level == areaLevel) return;
        if (System.currentTimeMillis() - areaArrivedAt < SWITCH_GRACE_MILLIS) areaLevel = level;
        areaArrivedAt = 0L;
    }

    // A location update that couldn't be read
    public static void onUnreadableLocation() {
        lastLevel = Minecraft.getInstance().level;
        switchEndsAt = 0L;
        zone = Zone.MINIGAME;
        onSkyblock = false;
        skyblockArea = null;
    }

    private static Zone zoneOf(Optional<String> serverType, Optional<String> map, Optional<String> lobbyName) {
        if (serverType.filter("SKYBLOCK"::equals).isPresent()) {
            return map.filter("Dungeon"::equals).isPresent() ? Zone.DUNGEON : Zone.OPEN;
        }
        return lobbyName.isPresent() ? Zone.OPEN : Zone.MINIGAME;
    }

    // Only for players whose own settings are affected, once per connection.
    private static void showNotice() {
        Minecraft client = Minecraft.getInstance();
        if (!ScaleMeConfig.showHypixelNotice || noticeShown || client.player == null || !EntityScales.hasLimitedSettings())
            return;

        noticeShown = true;
        Component hideLink = Component.translatable("scaleme.hypixel.hide").withStyle(style ->
                Screens.runCommand(style.withColor(ChatFormatting.AQUA), ScaleMeCommands.HIDE_HYPIXEL_NOTICE));
        Component message = Component.translatable("scaleme.hypixel.limited").withStyle(ChatFormatting.GRAY)
                .append(" ").append(hideLink);
        Screens.chat(message);
    }

    public static void reset() {
        zone = Zone.OFF_HYPIXEL;
        lastLevel = null;
        switchEndsAt = 0L;
        noticeShown = false;
        onSkyblock = false;
        skyblockArea = null;
        areaLevel = null;
        areaArrivedAt = 0L;
        HypixelParty.reset();
    }
    //?}
}
