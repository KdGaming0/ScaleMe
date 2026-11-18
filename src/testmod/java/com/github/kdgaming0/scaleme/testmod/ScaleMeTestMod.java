package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.TitleScreen;
// The HUD element registry replaced the HUD render callback in Fabric API for 1.21.6.
//? if >=1.21.10 {
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;
//?} else
//import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

// Dev-only: runs through ./gradlew :<version>:runTestWorld and never ships in the mod jar.
public class ScaleMeTestMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Every launch starts without a config, so the welcome message would show each time.
        ScaleMeConfig.showWelcomeNotice = false;
        TestConfig.captureDefaults();
        TestKeys.init();
        TestCommands.register();

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof TitleScreen) TestRunner.onTitleScreen();
            //? if >=1.21.10
            TestMenu.onInit(client, screen);
        });
        // Before Minecraft handles this tick's key presses, so the script sees your own clicks too.
        ClientTickEvents.START_CLIENT_TICK.register(ScriptPlayer::beforeTick);
        ClientTickEvents.END_CLIENT_TICK.register(TestRunner::tick);
        //? if >=1.21.10 {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("scaleme-testmod", "panel"), (graphics, delta) -> TestPanel.draw(graphics));
        //?} else
        //HudRenderCallback.EVENT.register((graphics, delta) -> TestPanel.draw(graphics));
    }
}
