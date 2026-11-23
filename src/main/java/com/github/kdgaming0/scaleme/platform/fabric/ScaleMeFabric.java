package com.github.kdgaming0.scaleme.platform.fabric;

import com.github.kdgaming0.scaleme.ScaleMe;
import com.github.kdgaming0.scaleme.ScaleMeClient;
import com.github.kdgaming0.scaleme.ScaleMeKeys;
import com.github.kdgaming0.scaleme.command.ScaleMeCommands;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.KeyMapping;
//? if >=26.1 {
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//?} else
//import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.gui.ClassicMenuLink;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
//?}

// Fabric's entrypoints: they hook the shared startup and events in ScaleMe and ScaleMeClient into Fabric API.
public final class ScaleMeFabric implements ModInitializer, ClientModInitializer {
    @Override
    public void onInitialize() {
        ScaleMe.init();
    }

    @Override
    public void onInitializeClient() {
        ScaleMeClient.init();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ScaleMeCommands.build()));
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> ScaleMeClient.onJoin(client));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ScaleMeClient.onDisconnect());
        ClientTickEvents.START_CLIENT_TICK.register(ScaleMeClient::onStartTick);
        for (KeyMapping key : ScaleMeKeys.create()) {
            // Fabric renamed KeyBindingHelper to KeyMappingHelper in 26.1.
            //? if >=26.1 {
            KeyMappingHelper.registerKeyMapping(key);
            //?} else
            //KeyBindingHelper.registerKeyBinding(key);
        }
        ClientTickEvents.END_CLIENT_TICK.register(ScaleMeClient::onEndTick);
        //? if >=1.21.9
        FabricHypixel.register();
        //? if >=1.21.10 {
        // Fabric API renamed getButtons to getWidgets in 26.1.
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            //? if >=26.1 {
            var widgets = Screens.getWidgets(screen);
            //?} else
            //var widgets = Screens.getButtons(screen);
            ClassicMenuLink.afterInit(client, screen, widgets, widgets::add);
        });
        //?}
    }
}
