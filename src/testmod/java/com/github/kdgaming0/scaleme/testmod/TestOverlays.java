package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.util.ScreenOverlays;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

// Keeps the overlays that wear off on their own showing for a scene. Used through Scene.everyTick.
final class TestOverlays {
    // The smoke screenshot is taken 30 ticks into a scene, so the totem pops 6 ticks before it.
    private static final int TOTEM_PERIOD = 100;
    private static final int TOTEM_START = 24;

    private TestOverlays() {}

    // Also pops the menu's totem preview again just before the smoke screenshot; its own loop carries on.
    static void totem(Minecraft client) {
        if (TestRunner.sceneTicks() % TOTEM_PERIOD != TOTEM_START) return;
        // 26.3 moved the animation to the local player.
        //? if >=26.3 {
        client.player.displayItemActivation(new ItemStack(Items.TOTEM_OF_UNDYING));
        //?} else
        //client.gameRenderer.displayItemActivation(new ItemStack(Items.TOTEM_OF_UNDYING));
    }

    // Portal intensity was named spinning intensity before 1.21.2.
    static void portal(Minecraft client) {
        //? if >=1.21.2 {
        client.player.portalEffectIntensity = 1.0F;
        client.player.oPortalEffectIntensity = 1.0F;
        //?} else {
        /*client.player.spinningEffectIntensity = 1.0F;
        client.player.oSpinningEffectIntensity = 1.0F;
        *///?}
    }

    // Needs a spyglass in the main hand. Using it starts a 1200-tick look, renewed when it ends.
    static void spyglass(Minecraft client) {
        if (!client.player.isScoping()) client.gameMode.useItem(client.player, InteractionHand.MAIN_HAND);
    }

    // Faked through the menu's preview (26.1 and newer), so the station stays dry.
    static void underwater(Minecraft client) {
        ScreenOverlays.setPreview(ScreenOverlays.Preview.UNDERWATER);
    }
}
