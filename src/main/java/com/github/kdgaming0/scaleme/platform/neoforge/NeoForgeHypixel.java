/*!stonecutter-disabled
package com.github.kdgaming0.scaleme.platform.neoforge;

import com.github.kdgaming0.scaleme.ScaleMe;
import com.github.kdgaming0.scaleme.util.HypixelLocation;
import com.github.kdgaming0.scaleme.util.HypixelParty;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.hypixel.data.type.ServerType;
import net.hypixel.modapi.HypixelModAPI;
import net.hypixel.modapi.HypixelModAPIImplementation;
import net.hypixel.modapi.packet.HypixelPacket;
import net.hypixel.modapi.packet.impl.clientbound.ClientboundHelloPacket;
import net.hypixel.modapi.packet.impl.clientbound.ClientboundPartyInfoPacket;
import net.hypixel.modapi.packet.impl.clientbound.event.ClientboundLocationPacket;
import net.hypixel.modapi.packet.impl.serverbound.ServerboundPartyInfoPacket;
import net.hypixel.modapi.serializer.PacketSerializer;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/^*
 * Feeds Hypixel's packets into HypixelLocation through Hypixel's own Mod API library, which Fabric gets from hm-api.
 * The library reads and writes the packets and sends the event registration after Hypixel's hello; this class only
 * carries their bytes over NeoForge's networking, on optional channels so other servers are unaffected.
 ^/
public final class NeoForgeHypixel implements HypixelModAPIImplementation {
    private static final Map<String, CustomPacketPayload.Type<Payload>> TYPES = new HashMap<>();
    private static boolean onHypixel;

    private NeoForgeHypixel() {
    }

    static void init() {
        HypixelModAPI api = HypixelModAPI.getInstance();
        api.setModImplementation(new NeoForgeHypixel());
        api.createHandler(ClientboundHelloPacket.class, packet -> {
            onHypixel = true;
            HypixelLocation.onHello();
        });
        api.createHandler(ClientboundLocationPacket.class, packet -> HypixelLocation.onLocation(
                packet.getServerType().map(ServerType::name), packet.getMap(), packet.getLobbyName()));
        api.subscribeToEventPacket(ClientboundLocationPacket.class);
        api.createHandler(ClientboundPartyInfoPacket.class, packet ->
                HypixelParty.onPartyInfo(packet.isInParty(), packet.getMembers()));
        HypixelParty.setRequester(() -> api.sendPacket(new ServerboundPartyInfoPacket()));
    }

    static void registerPayloads(RegisterPayloadHandlersEvent event) {
        HypixelModAPI api = HypixelModAPI.getInstance();
        PayloadRegistrar registrar = event.registrar("1").optional();
        Set<String> clientbound = api.getRegistry().getClientboundIdentifiers();
        Set<String> serverbound = api.getRegistry().getServerboundIdentifiers();
        // Some channels go both ways (ping, player and party info), and a channel can only be registered once.
        for (String id : api.getRegistry().getIdentifiers()) {
            IPayloadHandler<Payload> handler = (payload, context) ->
                    api.handle(id, new PacketSerializer(Unpooled.wrappedBuffer(payload.data())));
            if (clientbound.contains(id) && serverbound.contains(id)) {
                registrar.playBidirectional(type(id), codec(id), (payload, context) -> {
                }, handler);
            } else if (clientbound.contains(id)) {
                registrar.playToClient(type(id), codec(id), handler);
            } else {
                registrar.playToServer(type(id), codec(id), (payload, context) -> {
                });
            }
        }
    }

    static void onDisconnect() {
        onHypixel = false;
        HypixelLocation.reset();
    }

    private static CustomPacketPayload.Type<Payload> type(String id) {
        return TYPES.computeIfAbsent(id, key -> new CustomPacketPayload.Type<>(Identifier.parse(key)));
    }

    private static StreamCodec<FriendlyByteBuf, Payload> codec(String id) {
        CustomPacketPayload.Type<Payload> type = type(id);
        return StreamCodec.of((buf, payload) -> buf.writeBytes(payload.data()), buf -> {
            byte[] data = new byte[buf.readableBytes()];
            buf.readBytes(data);
            return new Payload(type, data);
        });
    }

    @Override
    public void onInit() {
    }

    @Override
    public boolean sendPacket(HypixelPacket packet) {
        if (Minecraft.getInstance().getConnection() == null) return false;
        ByteBuf buf = Unpooled.buffer();
        packet.write(new PacketSerializer(buf));
        byte[] data = new byte[buf.readableBytes()];
        buf.readBytes(data);
        try {
            ClientPacketDistributor.sendToServer(new Payload(type(packet.getIdentifier()), data));
            return true;
        } catch (RuntimeException e) {
            ScaleMe.LOGGER.warn("Couldn't send {} to Hypixel", packet.getIdentifier(), e);
            return false;
        }
    }

    @Override
    public boolean isConnectedToHypixel() {
        return onHypixel && Minecraft.getInstance().getConnection() != null;
    }

    private record Payload(CustomPacketPayload.Type<Payload> type, byte[] data) implements CustomPacketPayload {
    }
}
*/