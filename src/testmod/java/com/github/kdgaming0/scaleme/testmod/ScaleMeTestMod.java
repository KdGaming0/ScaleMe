package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;

import java.util.List;

// Dev-only: runs through ./gradlew :<version>:runTestWorld and never ships in the mod jar. Each loader's entrypoint in
// testmod/platform/ calls these.
public final class ScaleMeTestMod {
    private ScaleMeTestMod() {
    }

    public static void init() {
        // Every launch starts without a config, so the welcome message would show each time.
        ScaleMeConfig.showWelcomeNotice = false;
        TestConfig.captureDefaults();
    }

    public static List<KeyMapping> createKeys() {
        return TestKeys.create();
    }

    //? if >=1.21.9 {
    public static KeyMapping.Category keyCategory() {
        return TestKeys.CATEGORY;
    }
    //?}

    public static void registerCommands(CommandDispatcher<?> dispatcher) {
        TestCommands.register(dispatcher);
    }

    public static void afterScreenInit(Screen screen) {
        if (screen instanceof TitleScreen) TestRunner.onTitleScreen();
        //? if >=1.21.10
        TestMenu.onInit(screen);
    }

    // The scene label over the settings menu, which hides the HUD.
    public static void afterScreenDrawn(Minecraft client, Screen screen, GuiGraphicsExtractor graphics) {
        //? if >=1.21.10
        if (TestMenu.hasLabel(screen)) TestMenu.drawLabel(client, screen, graphics);
    }

    // Before Minecraft handles this tick's key presses, so the script sees your own clicks too.
    public static void beforeTick(Minecraft client) {
        ScriptPlayer.beforeTick(client);
    }

    public static void afterTick(Minecraft client) {
        TestRunner.tick(client);
    }

    public static void drawHud(GuiGraphicsExtractor graphics) {
        TestPanel.draw(graphics);
    }
}
