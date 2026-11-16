package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.util.HandOverrides;
import com.github.kdgaming0.scaleme.util.HypixelLocation;
import com.github.kdgaming0.scaleme.util.ScreenOverlays;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Drives a session: opens the world, builds it once chunks are loaded, then moves between scenes.
final class TestRunner {
    private static final int BUILD_DELAY_TICKS = 40;
    private static final int LABEL_REFRESH_TICKS = 40;

    private static final Logger LOGGER = LoggerFactory.getLogger("ScaleMe Test");
    private static final List<Scene> SCENES = selectedScenes();

    private static boolean titleScreenReached;
    private static boolean worldOpened;
    private static int ticksInWorld;
    private static int sceneIndex;
    private static int sceneTicks;
    private static Station currentStation;

    private TestRunner() {}

    // -Pgroup=Hand (or a comma-separated list) keeps only those groups. Unknown names keep every scene.
    private static List<Scene> selectedScenes() {
        if (TestProfile.ENABLED) return TestProfile.scenes();
        List<Scene> all = TestScenes.all();
        String option = System.getProperty("scaleme.test.group", "").trim();
        if (option.isEmpty()) return all;

        List<String> groups = new ArrayList<>();
        for (String group : option.split(",")) groups.add(group.trim().toLowerCase(Locale.ROOT));

        List<Scene> selected = new ArrayList<>();
        for (Scene scene : all) {
            if (groups.contains(scene.group.toLowerCase(Locale.ROOT))) selected.add(scene);
        }
        if (selected.isEmpty()) {
            LOGGER.warn("No test scenes in group(s) '{}', showing all scenes", option);
            return all;
        }
        return selected;
    }

    static void onTitleScreen() {
        titleScreenReached = true;
    }

    static void tick(Minecraft client) {
        if (client.level == null || client.player == null) {
            ticksInWorld = 0;
            if (titleScreenReached && !worldOpened && overlayGone(client)) {
                worldOpened = true;
                TestWorld.open(client);
            }
            return;
        }

        IntegratedServer server = client.getSingleplayerServer();
        if (server == null) return;

        ticksInWorld++;
        if (ticksInWorld == 1) {
            server.execute(() -> TestWorld.prepare(server));
        }
        if (ticksInWorld == BUILD_DELAY_TICKS) {
            rebuild(client);
            currentStation = null;
            showScene(client, sceneIndex);
        }
        if (ticksInWorld <= BUILD_DELAY_TICKS) return;

        while (TestKeys.NEXT_SCENE.consumeClick()) showScene(client, sceneIndex + 1);
        while (TestKeys.PREVIOUS_SCENE.consumeClick()) showScene(client, sceneIndex - 1);
        while (TestKeys.NEXT_GROUP.consumeClick()) showScene(client, groupStart(1));
        while (TestKeys.PREVIOUS_GROUP.consumeClick()) showScene(client, groupStart(-1));
        while (TestKeys.REBUILD.consumeClick()) rebuild(client);

        if (ticksInWorld % LABEL_REFRESH_TICKS == 0) showLabel(client);
        keepBurningOrFrozen(client, server);
        sceneTicks++;
        SCENES.get(sceneIndex).everyTick.accept(client);
        TestSmoke.tick(client, ticksInWorld);
        TestProfile.tick(client, ticksInWorld);
    }

    static int sceneCount() {
        return SCENES.size();
    }

    // Ticks since the current scene was shown.
    static int sceneTicks() {
        return sceneTicks;
    }

    static Scene scene() {
        return SCENES.get(sceneIndex);
    }

    static void showScene(Minecraft client, int index) {
        sceneIndex = Math.floorMod(index, SCENES.size());
        Scene scene = SCENES.get(sceneIndex);
        sceneTicks = 0;
        ScreenOverlays.setPreview(ScreenOverlays.Preview.NONE);

        // Closed first, so it restores the camera and HUD before the next scene sets them.
        //? if >=1.21.10
        TestMenu.close(client);
        TestConfig.reset();
        scene.settings.run();
        // Scenes set config fields directly, so the hand settings copy is read again before this frame draws.
        HandOverrides.mainChanged();
        TestZone.set(scene.zone);
        client.options.setCameraType(scene.camera);
        if (scene.station != currentStation) teleport(client, scene.station);
        equip(client, scene);

        // Only the current scene's text stays in chat, so it doesn't cover the view.
        // The chat moved to Gui.hud in 26.2.
        //? if >=26.2 {
        client.gui.hud.getChat().clearMessages(false);
        //?} else
        //client.gui.getChat().clearMessages(false);
        send(client, Component.literal(scene.expected).withStyle(ChatFormatting.WHITE), false);
        showLabel(client);
        //? if >=1.21.10 {
        if (scene.menuPage >= 0) {
            TestMenu.open(client, scene.menuPage);
            scene.menuOpened.run();
        }
        //?}
        //? if >=1.21.10
        if (scene.classicMenuTab >= 0) TestMenu.openClassic(client, scene.classicMenuTab);

        // Hypixel code only exists on 1.21.9 and newer.
        //? if >=1.21.9 {
        if (scene.zone != HypixelLocation.Zone.OFF_HYPIXEL) TestZone.showNotice();
        //?}
    }

    // The first scene of the next or previous group. From inside a group, going back lands on its own start.
    private static int groupStart(int direction) {
        int index = sceneIndex;
        String group = SCENES.get(index).group;
        if (direction > 0) {
            while (index < SCENES.size() && SCENES.get(index).group.equals(group)) index++;
            return index;
        }
        if (index > 0 && !SCENES.get(index - 1).group.equals(group)) {
            index--;
            group = SCENES.get(index).group;
        }
        while (index > 0 && SCENES.get(index - 1).group.equals(group)) index--;
        return index;
    }

    private static void rebuild(Minecraft client) {
        IntegratedServer server = client.getSingleplayerServer();
        if (server != null) server.execute(() -> TestWorld.build(server));
    }

    private static void teleport(Minecraft client, Station station) {
        currentStation = station;
        IntegratedServer server = client.getSingleplayerServer();
        if (server == null) return;

        String command = String.format(Locale.ROOT, "tp %s %.1f %d -6.5 0 0",
                client.player.getScoreboardName(), station.x() + 0.5D, TestWorld.FLOOR_Y);
        server.execute(() -> TestWorld.command(server, command));
    }

    private static void equip(Minecraft client, Scene scene) {
        IntegratedServer server = client.getSingleplayerServer();
        if (server == null) return;

        String name = client.player.getScoreboardName();
        server.execute(() -> {
            TestWorld.command(server, "item replace entity " + name + " weapon.mainhand with " + scene.mainHand);
            TestWorld.command(server, "item replace entity " + name + " weapon.offhand with " + scene.offHand);
            TestWorld.command(server, "item replace entity " + name + " armor.head with " + scene.head);
            StationBuilder.FAKE_PLAYER_ITEMS.forEach(command -> TestWorld.command(server, command));
            ServerPlayer player = server.getPlayerList().getPlayerByName(name);
            if (player != null) {
                // Creative players can't burn, so a burning scene drops invulnerability and blocks the damage.
                player.getAbilities().invulnerable = !scene.onFire;
                player.clearFire();
                player.setTicksFrozen(0);
            }
            TestWorld.command(server, "effect clear " + name);
            for (String effect : scene.effects) {
                TestWorld.command(server, "effect give " + name + " " + effect + " infinite 1 true");
            }
            if (scene.onFire) TestWorld.command(server, "effect give " + name + " fire_resistance infinite 0 true");
        });
    }

    // Fire burns out and freezing thaws outside powder snow, so both are topped up every tick.
    private static void keepBurningOrFrozen(Minecraft client, IntegratedServer server) {
        Scene scene = SCENES.get(sceneIndex);
        if (!scene.onFire && !scene.frozen) return;

        String name = client.player.getScoreboardName();
        server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayerByName(name);
            if (player == null) return;
            if (scene.onFire) player.setRemainingFireTicks(100);
            if (scene.frozen) player.setTicksFrozen(player.getTicksRequiredToFreeze());
        });
    }

    static String label() {
        Scene scene = SCENES.get(sceneIndex);
        return "[" + (sceneIndex + 1) + "/" + SCENES.size() + "] " + scene.group + ": " + scene.name;
    }

    private static void showLabel(Minecraft client) {
        send(client, Component.literal(label()).withStyle(ChatFormatting.YELLOW), true);
    }

    private static void send(Minecraft client, Component message, boolean actionBar) {
        IntegratedServer server = client.getSingleplayerServer();
        if (server == null) return;

        String name = client.player.getScoreboardName();
        server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayerByName(name);
            if (player != null) player.sendSystemMessage(message, actionBar);
        });
    }

    private static boolean overlayGone(Minecraft client) {
        // The overlay moved to Gui in 26.2.
        //? if >=26.2 {
        return client.gui.overlay() == null;
        //?} else
        //return client.getOverlay() == null;
    }
}
