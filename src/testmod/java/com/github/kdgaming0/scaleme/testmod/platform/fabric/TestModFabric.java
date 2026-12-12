package com.github.kdgaming0.scaleme.testmod.platform.fabric;

import com.github.kdgaming0.scaleme.testmod.ScaleMeTestMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.KeyMapping;
//? if >=26.1 {
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//?} else
//import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;

// The HUD element registry replaced the HUD render callback in Fabric API for 1.21.6.
//? if >=1.21.10 {
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;
//?} else
//import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

// The test mod's Fabric entrypoint.
public final class TestModFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ScaleMeTestMod.init();
        for (KeyMapping key : ScaleMeTestMod.createKeys()) {
            // Fabric renamed KeyBindingHelper to KeyMappingHelper in 26.1.
            //? if >=26.1 {
            KeyMappingHelper.registerKeyMapping(key);
            //?} else
            //KeyBindingHelper.registerKeyBinding(key);
        }
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> ScaleMeTestMod.registerCommands(dispatcher));

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            ScaleMeTestMod.afterScreenInit(screen);
            // Registered on each init, because Fabric drops a screen's render hooks whenever the window re-initialises it.
            // 26.4 moved mouse coordinates and partial ticks onto GuiGraphicsExtractor.
            //? if >=26.4 {
            ScreenEvents.afterExtract(screen).register((current, graphics) ->
            //?} elif >=26.1 {
            /*ScreenEvents.afterExtract(screen).register((current, graphics, mouseX, mouseY, partialTick) ->
            *///?} else
            //ScreenEvents.afterRender(screen).register((current, graphics, mouseX, mouseY, partialTick) ->
                    ScaleMeTestMod.afterScreenDrawn(client, current, graphics));
        });
        ClientTickEvents.START_CLIENT_TICK.register(ScaleMeTestMod::beforeTick);
        ClientTickEvents.END_CLIENT_TICK.register(ScaleMeTestMod::afterTick);
        //? if >=26.4 {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("scaleme-testmod", "panel"), ScaleMeTestMod::drawHud);
        //?} elif >=1.21.10 {
        /*HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("scaleme-testmod", "panel"), (graphics, delta) -> ScaleMeTestMod.drawHud(graphics));
        *///?} else
        //HudRenderCallback.EVENT.register((graphics, delta) -> ScaleMeTestMod.drawHud(graphics));
    }
}
