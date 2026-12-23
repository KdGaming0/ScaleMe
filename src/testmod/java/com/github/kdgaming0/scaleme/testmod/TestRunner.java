package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.util.HandOverrides;
import com.github.kdgaming0.scaleme.util.HypixelLocation;
import com.github.kdgaming0.scaleme.util.Screens;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.level.GameType;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BiPredicate;

/**
 * Drives a session: opens the world, builds it once chunks are loaded, then shows one scene at a time.
 * <p>
 * Which scenes: {@code -Pgroup=Hand,View} keeps whole groups, {@code -Pscene=...} keeps single scenes by number or by
 * part of their name ({@code -Pscene="hide off-hand,12,totem"}). Given both, a scene must match both. A name that
 * matches nothing logs a warning and keeps everything, so a typo never gives an empty run.
 * <p>
 * Keys: arrows move between scenes and groups, Home rebuilds the world, P switches the script between auto and
 * manual, Y and N write a verdict to results.md, H hides the panel.
 */
final class TestRunner {
    private static final int BUILD_DELAY_TICKS = 40;

    private static final Logger LOGGER = LoggerFactory.getLogger("ScaleMe Test");
    private static final List<Scene> SCENES = selectedScenes();

    private static boolean titleScreenReached;
    private static boolean worldOpened;
    private static int ticksInWorld;
    private static int sceneIndex;
    private static int sceneTicks;
    private static Station currentStation;
    private static boolean showing;

    private TestRunner() {}

    private static List<Scene> selectedScenes() {
        if (TestProfile.ENABLED) return TestProfile.scenes();
        if (ReadmeScenes.ENABLED) return ReadmeScenes.all();
        List<Scene> scenes = filter(TestScenes.all(), "scaleme.test.group", (scene, group) -> scene.group.equalsIgnoreCase(group));
        return filter(scenes, "scaleme.test.scene", TestRunner::matchesScene);
    }

    // Keeps the scenes matching any comma-separated token of the property. No property, or no match, keeps them all.
    private static List<Scene> filter(List<Scene> scenes, String property, BiPredicate<Scene, String> matches) {
        String option = System.getProperty(property, "").trim();
        if (option.isEmpty()) return scenes;

        List<String> tokens = new ArrayList<>();
        for (String token : option.split(",")) {
            if (!token.isBlank()) tokens.add(token.trim().toLowerCase(Locale.ROOT));
        }
        List<Scene> selected = new ArrayList<>();
        for (Scene scene : scenes) {
            if (tokens.stream().anyMatch(token -> matches.test(scene, token))) selected.add(scene);
        }
        if (selected.isEmpty()) {
            LOGGER.warn("No test scenes match {}='{}', keeping all {} scenes", property, option, scenes.size());
            return scenes;
        }
        LOGGER.info("{}='{}' keeps {} scenes", property, option, selected.size());
        return selected;
    }

    // A number is a scene's place in the full list; anything else is part of "group: name", ignoring case.
    private static boolean matchesScene(Scene scene, String token) {
        if (token.chars().allMatch(Character::isDigit)) return scene.number == Integer.parseInt(token);
        return (scene.group + ": " + scene.name).toLowerCase(Locale.ROOT).contains(token);
    }

    // For the results.md header: what this launch was asked to show.
    static String selection() {
        String group = System.getProperty("scaleme.test.group", "");
        String scene = System.getProperty("scaleme.test.scene", "");
        if (group.isEmpty() && scene.isEmpty()) return "all scenes";
        return (group.isEmpty() ? "" : "group=" + group + " ") + (scene.isEmpty() ? "" : "scene=" + scene);
    }

    static void onTitleScreen() {
        titleScreenReached = true;
    }

    static void tick(Minecraft client) {
        if (client.level == null || client.player == null) {
            showing = false;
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
        while (TestKeys.PAUSE_SCRIPT.consumeClick()) ScriptPlayer.togglePause(client);
        while (TestKeys.TOGGLE_PANEL.consumeClick()) TestPanel.toggle();
        while (TestKeys.PASS.consumeClick()) verdict(client, true, "");
        while (TestKeys.FAIL.consumeClick()) openFailNote(client);

        keepBurningOrFrozen(client, server);
        sceneTicks++;
        SCENES.get(sceneIndex).everyTick.accept(client);
        ScriptPlayer.tick(client);
        TestSmoke.tick(client, ticksInWorld);
        TestProfile.tick(client, ticksInWorld);
    }

    // Whether a scene is shown, so the panel has something to show.
    static boolean showing() {
        return showing;
    }

    /**
     * Y, N or /scenetest: writes the verdict for the shown scene to results.md and moves on to the next scene.
     */
    static void verdict(Minecraft client, boolean pass, String note) {
        if (!showing) return;
        Scene scene = scene();
        if (pass) TestResults.pass(client, scene);
        else TestResults.fail(client, scene, note);
        send(client, Component.literal((pass ? "Passed: " : "Failed: ") + label() + " (written to "
                + TestResults.file(client).getFileName() + ")").withStyle(pass ? ChatFormatting.GREEN : ChatFormatting.RED), false);
        showScene(client, sceneIndex + 1);
    }

    // N: opens chat with the fail command typed, so the note is all that's left to write.
    private static void openFailNote(Minecraft client) {
        // ChatScreen takes a second argument from 1.21.10.
        //? if >=1.21.10 {
        ChatScreen screen = new ChatScreen("/scenetest fail ", false);
        //?} else
        //ChatScreen screen = new ChatScreen("/scenetest fail ");
        Screens.open(screen);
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
        showing = true;
        // Closed first, so it restores the camera and HUD before the next scene sets them.
        //? if >=1.21.10
        TestMenu.close(client);
        if (Screens.current() instanceof InventoryScreen) Screens.open(null);
        client.gameMode.setLocalMode(GameType.CREATIVE);
        TestConfig.reset();
        scene.settings.run();
        // Scenes set config fields directly, so the hand settings copy is read again before this frame draws.
        HandOverrides.mainChanged();
        TestZone.set(scene.zone, scene.skyblockArea);
        TestHooks.set(scene.hookOff);
        client.options.setCameraType(scene.camera);
        if (scene.station != currentStation) teleport(client, scene.station);
        equip(client, scene);
        ScriptKeys.selectSlot(client.player.getInventory(), 0);
        ScriptPlayer.start(client, scene);

        // The panel shows the scene, so chat only keeps what the mod and the scene itself say from now on.
        // The chat moved to Gui.hud in 26.2.
        //? if >=26.2 {
        client.gui.hud.getChat().clearMessages(false);
        //?} else
        //client.gui.getChat().clearMessages(false);
        LOGGER.info("Scene {}", label());
        //? if >=1.21.10 {
        if (scene.menuPage >= 0) {
            TestMenu.open(client, scene.menuPage);
            scene.menuOpened.run();
        }
        //?}
        //? if >=1.21.10
        if (scene.classicMenuTab >= 0) TestMenu.openClassic(client, scene.classicMenuTab);

        if (scene.inventory) {
            // In creative, the inventory opens the creative one instead. Only the client is told, so the world stays creative.
            client.gameMode.setLocalMode(GameType.SURVIVAL);
            Screens.open(new InventoryScreen(client.player));
        }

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

    static void rebuild(Minecraft client) {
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
            // Slot 0 holds the main hand; the rest of the hotbar is what the scene's script can switch to.
            for (int slot = 1; slot < 9; slot++) {
                String item = slot <= scene.hotbar.length ? scene.hotbar[slot - 1] : "air";
                TestWorld.command(server, "item replace entity " + name + " hotbar." + slot + " with " + item);
            }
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

    // "#12 Hand: Swing off (3/40)": the number is the scene's place in the full list, as -Pscene takes it.
    static String label() {
        Scene scene = SCENES.get(sceneIndex);
        String number = scene.number > 0 ? "#" + scene.number + " " : "";
        return number + scene.group + ": " + scene.name + " (" + (sceneIndex + 1) + "/" + SCENES.size() + ")";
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
