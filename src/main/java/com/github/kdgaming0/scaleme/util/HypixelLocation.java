package com.github.kdgaming0.scaleme.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

//? if >=1.21.9 {
import com.github.kdgaming0.scaleme.command.ScaleMeCommands;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.azureaaron.hmapi.events.HypixelPacketEvents;
import net.azureaaron.hmapi.network.HypixelNetworking;
import net.azureaaron.hmapi.network.packet.s2c.HypixelS2CPacket;
import net.azureaaron.hmapi.network.packet.v1.s2c.LocationUpdateS2CPacket;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?}

// Tracks where the player is on Hypixel. An unknown location counts as a minigame, the strictest zone for most settings.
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
    @SuppressWarnings("unused")
    public static void register() {
        Object2IntOpenHashMap<CustomPacketPayload.Type<HypixelS2CPacket>> events = new Object2IntOpenHashMap<>();
        events.put(LocationUpdateS2CPacket.ID, 1);
        HypixelNetworking.registerToEvents(events);

        HypixelPacketEvents.HELLO.register(packet -> {
            if (zone == Zone.OFF_HYPIXEL) zone = Zone.MINIGAME;
        });
        HypixelPacketEvents.LOCATION_UPDATE.register(HypixelLocation::onLocationUpdate);

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> reset());
        ClientConfigurationConnectionEvents.DISCONNECT.register((handler, client) -> reset());
    }

    private static void onLocationUpdate(HypixelS2CPacket packet) {
        lastLevel = Minecraft.getInstance().level;
        switchEndsAt = 0L;

        if (!(packet instanceof LocationUpdateS2CPacket location)) {
            zone = Zone.MINIGAME;
            return;
        }

        zone = zoneOf(location);
        showNotice();
    }

    private static Zone zoneOf(LocationUpdateS2CPacket location) {
        if (location.serverType().filter("SKYBLOCK"::equals).isPresent()) {
            return location.map().filter("Dungeon"::equals).isPresent() ? Zone.DUNGEON : Zone.OPEN;
        }
        return location.lobbyName().isPresent() ? Zone.OPEN : Zone.MINIGAME;
    }

    // Only for players whose own settings are affected, once per connection.
    private static void showNotice() {
        Minecraft client = Minecraft.getInstance();
        if (!ScaleMeConfig.showHypixelNotice || noticeShown || client.player == null || !EntityScales.hasLimitedSettings())
            return;

        noticeShown = true;
        Component hideLink = Component.translatable("scaleme.hypixel.hide").withStyle(style -> style
                .withColor(ChatFormatting.AQUA)
                .withClickEvent(new ClickEvent.RunCommand(ScaleMeCommands.HIDE_HYPIXEL_NOTICE)));
        Component message = Component.translatable("scaleme.hypixel.limited").withStyle(ChatFormatting.GRAY)
                .append(" ").append(hideLink);
        //? if >=26.1 {
        client.player.sendSystemMessage(message);
        //?} else
        //client.player.displayClientMessage(message, false);
    }

    private static void reset() {
        zone = Zone.OFF_HYPIXEL;
        lastLevel = null;
        switchEndsAt = 0L;
        noticeShown = false;
    }
    //?}
}
