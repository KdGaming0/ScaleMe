/*!stonecutter-disabled
package com.github.kdgaming0.scaleme.testmod.platform.neoforge;

import com.github.kdgaming0.scaleme.testmod.ScaleMeTestMod;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
// NeoForge 26.4 renamed RegisterGuiLayersEvent to RegisterHudLayersEvent and dropped DeltaTracker.
//? if >=26.4 {
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
//?} else {
/^import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
^///?}
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

// The test mod's NeoForge entrypoint.
@Mod(value = "scaleme_testmod", dist = Dist.CLIENT)
public final class TestModNeoForge {
    public TestModNeoForge(IEventBus modBus) {
        ScaleMeTestMod.init();
        modBus.addListener(RegisterKeyMappingsEvent.class, event -> {
            event.registerCategory(ScaleMeTestMod.keyCategory());
            for (KeyMapping key : ScaleMeTestMod.createKeys()) event.register(key);
        });
        //? if >=26.4 {
        modBus.addListener(RegisterHudLayersEvent.class, event -> event.registerAboveAll(
                Identifier.fromNamespaceAndPath("scaleme_testmod", "panel"), ScaleMeTestMod::drawHud));
        //?} else {
        /^modBus.addListener(RegisterGuiLayersEvent.class, event -> event.registerAboveAll(
                Identifier.fromNamespaceAndPath("scaleme_testmod", "panel"), (graphics, delta) -> ScaleMeTestMod.drawHud(graphics)));
        ^///?}

        IEventBus game = NeoForge.EVENT_BUS;
        game.addListener(RegisterClientCommandsEvent.class, event -> ScaleMeTestMod.registerCommands(event.getDispatcher()));
        game.addListener(ScreenEvent.Init.Post.class, event -> ScaleMeTestMod.afterScreenInit(event.getScreen()));
        game.addListener(ScreenEvent.Render.Post.class, event ->
                ScaleMeTestMod.afterScreenDrawn(Minecraft.getInstance(), event.getScreen(), event.getGuiGraphics()));
        game.addListener(ClientTickEvent.Pre.class, event -> ScaleMeTestMod.beforeTick(Minecraft.getInstance()));
        game.addListener(ClientTickEvent.Post.class, event -> ScaleMeTestMod.afterTick(Minecraft.getInstance()));
    }
}
*/