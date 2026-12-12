/*!stonecutter-disabled
package com.github.kdgaming0.scaleme.platform.neoforge;

import com.github.kdgaming0.scaleme.ScaleMe;
import com.github.kdgaming0.scaleme.ScaleMeClient;
import com.github.kdgaming0.scaleme.ScaleMeKeys;
import com.github.kdgaming0.scaleme.command.ScaleMeCommands;
import com.github.kdgaming0.scaleme.gui.ClassicMenuLink;
import com.github.kdgaming0.scaleme.util.HypixelParty;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
//? if >=26.4 {
import eu.midnightdust.core.MidnightLib;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
//?}
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

// NeoForge's entrypoint: it hooks the shared startup and events in ScaleMe and ScaleMeClient into NeoForge's events.
// MidnightLib adds the config button in the mods list itself.
@Mod(value = ScaleMe.MOD_ID, dist = Dist.CLIENT)
public final class ScaleMeNeoForge {
    public ScaleMeNeoForge(IEventBus modBus) {
        ScaleMe.init();
        NeoForgeHypixel.init();

        modBus.addListener(FMLClientSetupEvent.class, event -> ScaleMeClient.init());
        //? if >=26.4 {
        // MidnightLib 1.10.0+26.4-neoforge registers /midnightconfig auto-commands with a plain lambda predicate and
        // raw Brigadier argument types, which 26.4's CommandBox rejects on singleplayer world load. Drop them.
        modBus.addListener(FMLLoadCompleteEvent.class, event ->
                MidnightLib.commands.removeIf(cmd -> "midnightconfig".equals(cmd.getLiteral())));
        //?}
        modBus.addListener(RegisterKeyMappingsEvent.class, event -> {
            event.registerCategory(ScaleMeKeys.CATEGORY);
            for (KeyMapping key : ScaleMeKeys.create()) event.register(key);
        });
        modBus.addListener(RegisterPayloadHandlersEvent.class, NeoForgeHypixel::registerPayloads);

        IEventBus game = NeoForge.EVENT_BUS;
        game.addListener(RegisterClientCommandsEvent.class, event -> event.getDispatcher().register(ScaleMeCommands.build()));
        game.addListener(ClientPlayerNetworkEvent.LoggingIn.class, event -> ScaleMeClient.onJoin(Minecraft.getInstance()));
        game.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> {
            ScaleMeClient.onDisconnect();
            NeoForgeHypixel.onDisconnect();
        });
        game.addListener(ClientChatReceivedEvent.System.class, event -> {
            if (!event.isOverlay()) HypixelParty.onChat(event.getMessage().getString());
        });
        game.addListener(ClientTickEvent.Pre.class, event -> ScaleMeClient.onStartTick(Minecraft.getInstance()));
        game.addListener(ClientTickEvent.Post.class, event -> ScaleMeClient.onEndTick(Minecraft.getInstance()));
        game.addListener(ScreenEvent.Init.Post.class, event -> ClassicMenuLink.afterInit(
                Minecraft.getInstance(), event.getScreen(), event.getListenersList(), event::addListener));
    }
}
*/