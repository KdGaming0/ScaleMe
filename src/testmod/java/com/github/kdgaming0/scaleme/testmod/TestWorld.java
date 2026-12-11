package com.github.kdgaming0.scaleme.testmod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
//? if >=26.1 {
//?} elif >=1.21.11 {
/*import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.gamerules.GameRules;
*///?} elif >=1.21.9 {
/*import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.GameRules;
*///?} else {
/*import net.minecraft.world.level.GameRules;
*///?}

import java.util.ArrayList;
import java.util.List;

// Creates or opens the test world and builds the platform. A normal world with a platform in the sky is
// the only world type all versions can create the same way, and the sky keeps the background clean.
final class TestWorld {
    static final int FLOOR_Y = 151;

    private static final String NAME = "scaleme-test";
    private static final int PLATFORM_Y = FLOOR_Y - 1;
    private static final int PLATFORM_HALF_WIDTH = 82;
    private static final int PLATFORM_HALF_DEPTH = 15;

    private TestWorld() {}

    static void open(Minecraft client) {
        // 1.20.1 opens worlds through loadLevel, and its createFreshLevel takes no parent screen.
        WorldOpenFlows flows = client.createWorldOpenFlows();
        if (client.getLevelSource().levelExists(NAME)) {
            //? if >=1.21 {
            flows.openWorld(NAME, () -> {});
            //?} else
            //flows.loadLevel(new TitleScreen(), NAME);
        } else {
            WorldOptions options = new WorldOptions(20261106L, false, false);
            //? if >=1.21 {
            flows.createFreshLevel(NAME, settings(), options, WorldPresets::createNormalWorldDimensions, new TitleScreen());
            //?} else
            //flows.createFreshLevel(NAME, settings(), options, WorldPresets::createNormalWorldDimensions);
        }
    }

    private static LevelSettings settings() {
        // 26.1 groups the difficulty options and drops GameRules. GameRules needs feature flags by 1.21.9.
        //? if >=26.1 {
        return new LevelSettings(NAME, GameType.CREATIVE, new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false), true, WorldDataConfiguration.DEFAULT);
        //?} elif >=1.21.9 {
        /*return new LevelSettings(NAME, GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(FeatureFlags.DEFAULT_FLAGS), WorldDataConfiguration.DEFAULT);
        *///?} else
        //return new LevelSettings(NAME, GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
    }

    // Chunks need a moment to load after this, so build() runs later.
    static void prepare(MinecraftServer server) {
        command(server, "forceload add -80 -16 80 16");
    }

    // Clears and rebuilds everything, so a session always starts from the same state.
    static void build(MinecraftServer server) {
        // Peaceful removes hostile mobs and the Wither, which the mob stations need, so no mob may spawn on its own.
        command(server, "gamerule doMobSpawning false");
        command(server, "gamerule spawn_mobs false");
        command(server, "difficulty easy");

        // Discarded rather than killed, because a killed mob leaves drops behind.
        List<Entity> entities = new ArrayList<>();
        server.overworld().getAllEntities().forEach(entities::add);
        entities.stream().filter(entity -> !(entity instanceof Player)).forEach(Entity::discard);

        String floor = ReadmeScenes.ENABLED ? "minecraft:grass_block" : "minecraft:smooth_stone";
        command(server, "fill " + -PLATFORM_HALF_WIDTH + " " + PLATFORM_Y + " " + -PLATFORM_HALF_DEPTH + " "
                + (PLATFORM_HALF_WIDTH - 1) + " " + PLATFORM_Y + " " + PLATFORM_HALF_DEPTH + " " + floor);
        command(server, "time set noon");
        command(server, "weather clear");
        // The game rule was renamed in 1.21.11. The name a version doesn't know just fails quietly.
        command(server, "gamerule doDaylightCycle false");
        command(server, "gamerule advance_time false");
        command(server, "gamerule doWeatherCycle false");
        command(server, "gamerule advance_weather false");

        for (Station station : TestStations.ALL) {
            station.build().accept(new StationBuilder(server, station.x()));
        }
    }

    static void command(MinecraftServer server, String command) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
    }
}
