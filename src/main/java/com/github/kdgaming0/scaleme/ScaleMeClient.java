package com.github.kdgaming0.scaleme;

import com.github.kdgaming0.scaleme.command.ScaleMeCommands;
import com.github.kdgaming0.scaleme.util.ThirdPersonCamera;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

//? if >=1.21.9
import com.github.kdgaming0.scaleme.util.HypixelLocation;

public class ScaleMeClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ScaleMeCommands.register();
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ThirdPersonCamera.resetZoom());
        //? if >=1.21.9
        HypixelLocation.register();
    }
}
