package com.github.kdgaming0.scaleme.platform.fabric;

//? if >=1.21.9 {
import com.github.kdgaming0.scaleme.ScaleMe;
import com.github.kdgaming0.scaleme.util.HypixelLocation;
import com.github.kdgaming0.scaleme.util.HypixelParty;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.azureaaron.hmapi.events.HypixelPacketEvents;
import net.azureaaron.hmapi.network.HypixelNetworking;
import net.azureaaron.hmapi.network.packet.s2c.HypixelS2CPacket;
import net.azureaaron.hmapi.network.packet.v1.s2c.LocationUpdateS2CPacket;
import net.azureaaron.hmapi.network.packet.v2.s2c.PartyInfoS2CPacket;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.Set;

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

        HypixelParty.setRequester(FabricHypixel::requestParty);
        HypixelPacketEvents.PARTY_INFO.register(packet -> {
            if (packet instanceof PartyInfoS2CPacket party)
                HypixelParty.onPartyInfo(party.inParty(), party.members() != null ? party.members().keySet() : Set.of());
        });
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay) HypixelParty.onChat(message.getString());
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> HypixelLocation.reset());
        ClientConfigurationConnectionEvents.DISCONNECT.register((handler, client) -> HypixelLocation.reset());
    }

    // hm-api refuses the request when it doesn't think you are on Hypixel.
    private static void requestParty() {
        try {
            HypixelNetworking.sendPartyInfoC2SPacket(2);
        } catch (UnsupportedOperationException e) {
            ScaleMe.LOGGER.debug("Couldn't ask Hypixel for the party", e);
        }
    }
}
//?}
