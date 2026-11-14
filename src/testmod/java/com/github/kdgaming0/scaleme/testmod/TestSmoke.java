package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.util.EntityScales;
import com.github.kdgaming0.scaleme.util.MobScales;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Only with -Psmoke: walks through every scene unattended, logs what the mod decided, saves a screenshot of
// each scene, and quits. Proves a version launches and runs, but a person still has to judge how it looks.
final class TestSmoke {
    private static final Logger LOGGER = LoggerFactory.getLogger("ScaleMe Smoke");
    private static final boolean ENABLED = Boolean.getBoolean("scaleme.test.smoke");
    private static final int TICKS_PER_SCENE = 30;
    private static final int FIRST_SCENE_TICK = 100;

    private static int scenesDone;
    private static int problems;

    private TestSmoke() {}

    static void tick(Minecraft client, int ticksInWorld) {
        if (!ENABLED || ticksInWorld < FIRST_SCENE_TICK || ticksInWorld % TICKS_PER_SCENE != 0) return;

        report(client);
        scenesDone++;

        if (scenesDone < TestRunner.sceneCount()) {
            TestRunner.showScene(client, scenesDone);
        } else {
            // Last, because Carpet looks names up online and the players arrive a few seconds after the build.
            checkPlayers(client);
            LOGGER.info("SMOKE DONE scenes={} problems={}", scenesDone, problems);
            client.stop();
        }
    }

    private static void checkPlayers(Minecraft client) {
        int found = 0;
        for (Player player : client.level.players()) {
            if (player == client.player) continue;
            found++;
            boolean real = StationBuilder.REAL_PLAYERS.contains(player.getScoreboardName());
            if (real == EntityScales.isNpc(player)) {
                problems++;
                LOGGER.error("SMOKE PROBLEM {} has UUID version {}", player.getScoreboardName(), player.getUUID().version());
            }
        }
        int expected = StationBuilder.REAL_PLAYERS.size() + StationBuilder.NPCS.size();
        if (found != expected) {
            problems++;
            LOGGER.error("SMOKE PROBLEM expected {} test players, found {}", expected, found);
        }
    }

    private static void report(Minecraft client) {
        StringBuilder scales = new StringBuilder();
        for (Player player : client.level.players()) {
            scales.append(' ').append(player.getScoreboardName()).append('=').append(EntityScales.modelScale(player))
                    .append('/').append(EntityScales.nameTagScale(player));
        }
        for (Entity entity : client.level.entitiesForRendering()) {
            if (entity instanceof Mob mob) {
                scales.append(' ').append(MobScales.typeId(mob)).append('=').append(EntityScales.modelScale(mob));
            }
        }
        Scene scene = TestRunner.scene();
        LOGGER.info("SMOKE scene={} [{}: {}] item={} models/tags:{}",
                scenesDone + 1, scene.group, scene.name, EntityScales.droppedItemScale(), scales);

        String file = String.format("scene-%02d.png", scenesDone + 1);
        // The render target moved to GameRenderer in 26.2. Before 1.21.9, grab has no int argument.
        //? if >=26.2 {
        Screenshot.grab(client.gameDirectory, file, client.gameRenderer.mainRenderTarget(), 1, message -> {});
        //?} elif >=1.21.9 {
        /*Screenshot.grab(client.gameDirectory, file, client.getMainRenderTarget(), 1, message -> {});
        *///?} else
        //Screenshot.grab(client.gameDirectory, file, client.getMainRenderTarget(), message -> {});
    }
}
