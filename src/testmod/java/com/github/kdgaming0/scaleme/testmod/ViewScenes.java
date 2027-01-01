package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.config.override.ItemOverride.Type;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.util.HiddenParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;

import java.util.List;

import static com.github.kdgaming0.scaleme.testmod.Steps.*;
import static com.github.kdgaming0.scaleme.testmod.TestStations.*;
import static com.github.kdgaming0.scaleme.testmod.SceneHelpers.*;

// Camera views, third-person distance, crosshair, Hide Other Players, screen overlays and the totem animation.
final class ViewScenes {
    private ViewScenes() {}

    // Keeps Notch's Speed going and sends flames at him and hearts beside him, then checks the rule on the first tick.
    private static void hiddenPlayerParticles(Minecraft client, boolean nearby) {
        MinecraftServer server = client.getSingleplayerServer();
        if (server == null || TestRunner.sceneTicks() % 10 != 1) return;
        if (TestRunner.sceneTicks() % 40 == 1) TestWorld.command(server, "effect give Notch minecraft:speed 3 0");
        TestWorld.command(server, "execute at Notch run particle minecraft:flame ~ ~1 ~ 0.2 0.5 0.2 0 8 force");
        TestWorld.command(server, "execute at Notch run particle minecraft:heart ~3 ~1 ~ 0.2 0.3 0.2 0 2 force");
        if (TestRunner.sceneTicks() != 21 || client.level == null) return;
        for (Player player : client.level.players()) {
            if (!player.getName().getString().equals("Notch")) continue;
            if (!HiddenParticles.fromHidden(player)) TestSmoke.problem("particles: Notch's own particles aren't hidden");
            if (HiddenParticles.nearHidden(player.getX(), player.getY() + 1.0D, player.getZ()) != nearby)
                TestSmoke.problem("particles: a server particle at Notch is {}", nearby ? "shown" : "hidden");
            if (HiddenParticles.nearHidden(player.getX() + 3.0D, player.getY() + 1.0D, player.getZ()))
                TestSmoke.problem("particles: a server particle 3 blocks from Notch is hidden");
        }
    }

    static void add(List<Scene> s) {
        s.add(new Scene("View", "Skip front view", PLAYERS,
                "Press F5 a few times: first person, then back view, with no front view.",
                () -> ScaleMeConfig.perspectiveCycle = ScaleMeConfig.PerspectiveCycle.SKIP_FRONT)
                .script(perspective("F5: back view"), perspective("F5: first person again, with no front view in between")));
        s.add(new Scene("View", "Skip back view", PLAYERS,
                "Press F5 a few times: first person, then front view, with no back view.",
                () -> ScaleMeConfig.perspectiveCycle = ScaleMeConfig.PerspectiveCycle.SKIP_BACK)
                .script(perspective("F5: front view, with no back view"), perspective("F5: first person again")));
        s.add(new Scene("View", "Crosshair: off", PLAYERS,
                "No crosshair in either third-person view.", () -> {}).camera(BACK));
        s.add(new Scene("View", "Crosshair: back view", PLAYERS,
                "Press F5: crosshair in back view, none in front view.",
                () -> ScaleMeConfig.thirdPersonCrosshair = ScaleMeConfig.ThirdPersonCrosshair.BACK).camera(BACK)
                .script(pause(30, "Back view: the crosshair shows"), perspective("F5: front view, no crosshair"), perspective("F5: first person"), camera(BACK, "Back view again")));
        s.add(new Scene("View", "Crosshair: front view", PLAYERS,
                "Press F5: crosshair in front view, none in back view.",
                () -> ScaleMeConfig.thirdPersonCrosshair = ScaleMeConfig.ThirdPersonCrosshair.FRONT).camera(FRONT)
                .script(pause(30, "Front view: the crosshair shows"), perspective("F5: first person"), perspective("F5: back view, no crosshair"), camera(FRONT, "Front view again")));
        s.add(new Scene("View", "Crosshair: both", PLAYERS,
                "Press F5: crosshair in both third-person views.",
                () -> ScaleMeConfig.thirdPersonCrosshair = ScaleMeConfig.ThirdPersonCrosshair.BOTH).camera(BACK)
                .script(pause(30, "Back view: the crosshair shows"), perspective("F5: front view, the crosshair shows too"), camera(BACK, "Back view again")));
        s.add(new Scene("View", "Camera far", PLAYERS,
                "The back-view camera is 10 blocks behind you.",
                () -> ScaleMeConfig.thirdPersonDistance = 10.0F).camera(BACK));
        s.add(new Scene("View", "Camera close", PLAYERS,
                "The back-view camera is 2 blocks behind you, closer than vanilla.",
                () -> ScaleMeConfig.thirdPersonDistance = 2.0F).camera(BACK));
        s.add(new Scene("View", "Camera far, wall behind", CAMERA_WALLS,
                "The camera is set to 10 blocks back but stops in front of the wall behind you. No inside of blocks shows.",
                () -> ScaleMeConfig.thirdPersonDistance = 10.0F).camera(BACK));
        s.add(new Scene("View", "Scroll zoom", PLAYERS,
                "The camera starts 10 blocks back: a zoom of 12 steps out from the vanilla 4. Hold Alt and scroll: the "
                        + "camera moves closer or further and the hotbar slot stays. Press F5 twice to come back: 4 blocks again.",
                () -> zoom(-12)).camera(BACK)
                .script(pause(30, "The camera is 10 blocks back"), zoom(-3, "Alt + scroll in: the camera moves closer, the hotbar slot stays"), zoom(3, "Alt + scroll out: further again"), perspective("F5: front view, still zoomed"), perspective("F5: first person ends the zoom"), perspective("F5: back view at the vanilla 4 blocks"), run(20, "Zooming out to 10 blocks again for the next play", client -> zoom(-12))));
        s.add(new Scene("View", "Scroll zoom limits", PLAYERS,
                "The camera is 1 block behind you, the closest Third-Person Camera Distance allows, after scrolling in far past it.",
                () -> zoom(20)).camera(BACK)
                .script(pause(30, "The camera is 1 block back"), zoom(-2, "Alt + scroll in further: it stays at 1 block"), run(10, "Back to 1 block", client -> zoom(20))));
        s.add(new Scene("View", "Scroll zoom off", PLAYERS,
                "Alt + Scroll Camera Distance is off: holding Alt and scrolling changes the hotbar slot, and the camera stays 4 blocks back.",
                () -> ScaleMeConfig.scrollZoom = false).camera(BACK));
        s.add(new Scene("View", "Own name tag", PLAYERS,
                "Your name tag shows above you in third person, and is gone in first person.",
                () -> ScaleMeConfig.showOwnNameTag = ScaleMeConfig.OwnNameTag.THIRD_PERSON).camera(BACK));
        s.add(new Scene("View", "Hide other players", PLAYERS,
                "Notch is gone, while the NPC and you are still visible.",
                () -> ScaleMeConfig.hideOtherPlayersMode = ScaleMeConfig.HideOtherPlayers.EVERYWHERE).camera(BACK));
        s.add(new Scene("View", "Hide players close by", PLAYERS,
                "Hide Other Players is Only Close By, within 10 blocks: Notch, about 7 blocks away, is gone. The NPC is visible.", () -> {
                    ScaleMeConfig.hideOtherPlayersMode = ScaleMeConfig.HideOtherPlayers.WITHIN;
                    ScaleMeConfig.hideOtherPlayersDistance = 10;
                }).camera(BACK));
        s.add(new Scene("View", "Hide players close by, far", PLAYERS,
                "Hide Other Players is Only Close By, within 5 blocks: Notch, about 7 blocks away, is visible.", () -> {
                    ScaleMeConfig.hideOtherPlayersMode = ScaleMeConfig.HideOtherPlayers.WITHIN;
                    ScaleMeConfig.hideOtherPlayersDistance = 5;
                }).camera(BACK));
        s.add(new Scene("View", "Hidden players' particles: theirs", PLAYERS,
                "Hide Other Players is on and Hidden Players' Particles is Hide Theirs. Notch has Speed and the server sends "
                        + "flames at his spot and hearts 3 blocks to his right: Notch and his potion swirls are gone, the "
                        + "flames and hearts still show.", () -> {
                    ScaleMeConfig.hideOtherPlayersMode = ScaleMeConfig.HideOtherPlayers.EVERYWHERE;
                    ScaleMeConfig.hiddenPlayerParticles = ScaleMeConfig.HiddenPlayerParticles.THEIRS;
                }).camera(BACK).everyTick(client -> hiddenPlayerParticles(client, false)));
        s.add(new Scene("View", "Hidden players' particles: nearby too", PLAYERS,
                "As the scene before, but Hide Nearby Too: the flames at Notch's spot are gone as well, the hearts 3 "
                        + "blocks to his right still show.", () -> {
                    ScaleMeConfig.hideOtherPlayersMode = ScaleMeConfig.HideOtherPlayers.EVERYWHERE;
                    ScaleMeConfig.hiddenPlayerParticles = ScaleMeConfig.HiddenPlayerParticles.NEARBY;
                }).camera(BACK).everyTick(client -> hiddenPlayerParticles(client, true)));
        s.add(new Scene("View", "Overlays: baseline", PLAYERS,
                "You are burning, frozen and wearing a pumpkin: vanilla fire, frost and pumpkin view.",
                () -> {}).onFire().frozen().head("carved_pumpkin"));
        s.add(new Scene("View", "Fire lowered", PLAYERS,
                "You are burning: the fire is much lower, only its tips show along the bottom of the screen.",
                () -> ScaleMeConfig.fireOverlayLower = 50).onFire());
        s.add(new Scene("View", "Fire out of view", PLAYERS,
                "You are burning but no fire shows on screen.",
                () -> ScaleMeConfig.fireOverlayLower = 100).onFire());
        s.add(new Scene("View", "Fire faded", PLAYERS,
                "You are burning: the fire is at its vanilla height but faint.",
                () -> ScaleMeConfig.fireOverlayOpacity = 30).onFire());
        s.add(new Scene("View", "Pumpkin faded", PLAYERS,
                "You wear a pumpkin: its view is faint, so the stations are easy to see.",
                () -> ScaleMeConfig.pumpkinOverlayOpacity = 30).head("carved_pumpkin"));
        s.add(new Scene("View", "Powder snow faded", PLAYERS,
                "You are frozen: the frost around the screen is faint.",
                () -> ScaleMeConfig.powderSnowOverlayOpacity = 30).frozen());
        s.add(new Scene("View", "Portal: baseline", PLAYERS,
                "The purple nether portal swirl covers the screen at vanilla strength.",
                () -> {}).everyTick(TestOverlays::portal));
        s.add(new Scene("View", "Portal faded", PLAYERS,
                "The purple nether portal swirl is faint.",
                () -> ScaleMeConfig.portalOverlayOpacity = 30).everyTick(TestOverlays::portal));
        // The underwater overlay is faked through the menu preview, which exists from 26.1.
        //? if >=26.1 {
        s.add(new Scene("View", "Underwater: baseline", PLAYERS,
                "The underwater texture (faked, you stay dry) faintly darkens the screen, as in vanilla.",
                () -> {}).everyTick(TestOverlays::underwater));
        s.add(new Scene("View", "Underwater hidden", PLAYERS,
                "No underwater texture: the view looks the same as with no overlay at all.",
                () -> ScaleMeConfig.underwaterOverlayOpacity = 0).everyTick(TestOverlays::underwater));
        //?}
        s.add(new Scene("View", "Spyglass: baseline", PLAYERS,
                "You look through a spyglass: the vanilla black scope ring with solid black edges.",
                () -> {}).hands("spyglass", "air").everyTick(TestOverlays::spyglass));
        s.add(new Scene("View", "Spyglass faded", PLAYERS,
                "You look through a spyglass: the scope ring and the edges around it are faint, the stations show through.",
                () -> ScaleMeConfig.spyglassOverlayOpacity = 30).hands("spyglass", "air").everyTick(TestOverlays::spyglass));
        s.add(new Scene("View", "Totem: baseline", PLAYERS,
                "Every 5 seconds a Totem of Undying pops up and flies around the middle of the screen for 2 seconds, as in vanilla.",
                () -> {}).everyTick(TestOverlays::totem));
        s.add(new Scene("View", "Totem small and lowered", PLAYERS,
                "Every 5 seconds the totem pops up at about half its vanilla size, in the lower half of the screen.",
                () -> {
                    ScaleMeConfig.totemAnimationSize = 50;
                    ScaleMeConfig.totemAnimationHeight = -50;
                }).everyTick(TestOverlays::totem));
        s.add(new Scene("View", "Totem short", PLAYERS,
                "Every 5 seconds the totem pops up at its vanilla size and path but plays faster, gone after about half a second.",
                () -> ScaleMeConfig.totemAnimationDuration = 30).everyTick(TestOverlays::totem));
        s.add(new Scene("View", "Totem big and slow", PLAYERS,
                "Every 5 seconds the totem pops up at twice its vanilla size and plays at half speed, for about 4 seconds.",
                () -> {
                    ScaleMeConfig.totemAnimationSize = 200;
                    ScaleMeConfig.totemAnimationDuration = 200;
                }).everyTick(TestOverlays::totem));
        s.add(new Scene("View", "Totem raised", PLAYERS,
                "Every 5 seconds the totem pops up in the upper half of the screen, at its vanilla size.",
                () -> ScaleMeConfig.totemAnimationHeight = 50).everyTick(TestOverlays::totem));
        s.add(new Scene("View", "Totem pushed off screen", PLAYERS,
                "No totem shows: it plays below the bottom edge of the screen.",
                () -> ScaleMeConfig.totemAnimationHeight = -100).everyTick(TestOverlays::totem));
        s.add(new Scene("View", "Totem hidden", PLAYERS,
                "No totem pops up.",
                () -> ScaleMeConfig.totemAnimationSize = 0).everyTick(TestOverlays::totem));
        s.add(new Scene("View", "Config menu", PLAYERS,
                "Type /scaleme config: the config menu opens with its Size & Name Tags, Hand, View and Hypixel tabs (Hypixel only from 1.21.9). Also check the Mod Menu config button.", () -> {}));
    }
}
