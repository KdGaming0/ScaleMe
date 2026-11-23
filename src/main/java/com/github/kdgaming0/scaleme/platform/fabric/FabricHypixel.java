package com.github.kdgaming0.scaleme.platform.fabric;

//? if >=1.21.9 {
import com.github.kdgaming0.scaleme.util.HypixelLocation;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.azureaaron.hmapi.events.HypixelPacketEvents;
import net.azureaaron.hmapi.network.HypixelNetworking;
import net.azureaaron.hmapi.network.packet.s2c.HypixelS2CPacket;
import net.azureaaron.hmapi.network.packet.v1.s2c.LocationUpdateS2CPacket;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

// Feeds Hypixel's packets from hm-api into HypixelLocation. hm-api exists from 1.21.9.
public final class FabricHypixel {
    private FabricHypixel() {
    }

    static void register() {
        Object2IntOpenHashMap<CustomPacketPayload.Type<HypixelS2CPacket>> events = new Object2IntOpenHashMap<>();
        events.put(LocationUpdateS2CPacket.ID, 1);
        HypixelNetworking.registerToEvents(events);

        HypixelPacketEvents.HELLO.register(packet -> HypixelLocation.onHello());
        HypixelPacketEvents.LOCATION_UPDATE.register(packet -> {
            if (packet instanceof LocationUpdateS2CPacket location) {
                HypixelLocation.onLocation(location.serverType(), location.map(), location.lobbyName());
            } else {
                HypixelLocation.onUnreadableLocation();
            }
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> HypixelLocation.reset());
        ClientConfigurationConnectionEvents.DISCONNECT.register((handler, client) -> HypixelLocation.reset());
    }
}
//?}
