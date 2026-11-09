package com.github.kdgaming0.scaleme.testmod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.TitleScreen;

// Dev-only: runs through ./gradlew :<version>:runTestWorld and never ships in the mod jar.
public class ScaleMeTestMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        TestConfig.captureDefaults();
        TestKeys.init();
        // The only test command sets the Hypixel zone, and Hypixel code only exists on 1.21.9 and newer.
        //? if >=1.21.9
        TestCommands.register();

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof TitleScreen) TestRunner.onTitleScreen();
            //? if >=1.21.10
            TestMenu.onInit(client, screen);
        });
        ClientTickEvents.END_CLIENT_TICK.register(TestRunner::tick);
    }
}
