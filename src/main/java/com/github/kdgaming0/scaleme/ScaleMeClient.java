package com.github.kdgaming0.scaleme;

import com.github.kdgaming0.scaleme.compat.OptionalHooks;
import com.github.kdgaming0.scaleme.util.HandOverrides;
//? if >=1.21.9 {
import com.github.kdgaming0.scaleme.util.HypixelLocation;
import com.github.kdgaming0.scaleme.util.HypixelParty;
import com.github.kdgaming0.scaleme.util.SkyblockAreas;
//?}
import com.github.kdgaming0.scaleme.util.Screens;
import com.github.kdgaming0.scaleme.util.ThirdPersonCamera;
import com.github.kdgaming0.scaleme.util.WelcomeNotice;
import net.minecraft.client.Minecraft;

// The client's startup and events. Each loader's entrypoint in platform/ registers the keys and commands and calls these.
public final class ScaleMeClient {
    private static boolean screenWasOpen;

    private ScaleMeClient() {
    }

    public static void init() {
        OptionalHooks.checkFinished();
    }

    public static void onJoin(Minecraft client) {
    }

    public static void onDisconnect() {
        ThirdPersonCamera.resetZoom();
        WelcomeNotice.onDisconnect();
    }

    public static void onStartTick(Minecraft client) {
        boolean screenOpen = Screens.anyOpen();
        if (screenOpen || screenWasOpen) HandOverrides.mainChanged();
        screenWasOpen = screenOpen;
    }

    public static void onEndTick(Minecraft client) {
        ScaleMeKeys.tick(client);
        WelcomeNotice.tick(client);
        // Hypixel code only exists on 1.21.9 and newer.
        //? if >=1.21.9 {
        HypixelLocation.tick();
        HypixelParty.tick();
        SkyblockAreas.tick();
        //?}
    }
}
