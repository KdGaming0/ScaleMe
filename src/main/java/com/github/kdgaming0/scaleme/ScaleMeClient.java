package com.github.kdgaming0.scaleme;

import com.github.kdgaming0.scaleme.command.ScaleMeCommands;
import com.github.kdgaming0.scaleme.compat.OptionalHooks;
import com.github.kdgaming0.scaleme.util.HandOverrides;
import com.github.kdgaming0.scaleme.util.ThirdPersonCamera;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

//? if >=1.21.9
import com.github.kdgaming0.scaleme.util.HypixelLocation;

public class ScaleMeClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        OptionalHooks.checkFinished();
        ScaleMeCommands.register();
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ThirdPersonCamera.resetZoom());
        ClientTickEvents.START_CLIENT_TICK.register(client -> HandOverrides.mainChanged());
        //? if >=1.21.9
        HypixelLocation.register();
    }
}
