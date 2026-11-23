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
        showNotice();
    }

    // A location update that couldn't be read
    public static void onUnreadableLocation() {
        lastLevel = Minecraft.getInstance().level;
        switchEndsAt = 0L;
        zone = Zone.MINIGAME;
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
    }
    //?}
}
