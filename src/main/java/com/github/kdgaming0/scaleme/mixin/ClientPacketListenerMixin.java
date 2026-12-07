package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.compat.CompatHook;
import com.github.kdgaming0.scaleme.compat.HookFeatures;
import com.github.kdgaming0.scaleme.util.HiddenParticles;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    // The thread check took a PacketProcessor instead of the game's event loop by 1.21.10.
    //? if >=1.21.10 {
    @Unique
    private static final String SCALEME$THREAD_CHECK = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/network/PacketProcessor;)V";
    //?} else {
    /*@Unique
    private static final String SCALEME$THREAD_CHECK = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/util/thread/BlockableEventLoop;)V";
    *///?}

    // Server particles say nothing about who they belong to, so those that appear at a hidden player are dropped.
    // After the thread check, which sends the packet over to the game thread first.
    @CompatHook(HookFeatures.HIDDEN_PLAYER_PARTICLES)
    @Inject(require = 0, method = "handleParticleEvent", cancellable = true,
            at = @At(value = "INVOKE", target = SCALEME$THREAD_CHECK, shift = At.Shift.AFTER))
    private void scaleme$hideNearHiddenPlayers(ClientboundLevelParticlesPacket packet, CallbackInfo ci) {
        // 26.3 made the packet a record.
        //? if >=26.3 {
        if (HiddenParticles.nearHidden(packet.x(), packet.y(), packet.z())) ci.cancel();
        //?} else
        //if (HiddenParticles.nearHidden(packet.getX(), packet.getY(), packet.getZ())) ci.cancel();
    }
}
