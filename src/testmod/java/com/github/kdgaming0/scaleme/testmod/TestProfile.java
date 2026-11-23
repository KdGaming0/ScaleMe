package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.config.HandSettings;
import com.github.kdgaming0.scaleme.config.override.ItemOverride;
import com.github.kdgaming0.scaleme.config.override.ItemOverrides;
import com.github.kdgaming0.scaleme.config.override.MobOverride;
import com.github.kdgaming0.scaleme.config.override.MobOverrides;
import com.github.kdgaming0.scaleme.config.override.PlayerOverride;
import com.github.kdgaming0.scaleme.config.override.PlayerOverrides;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

//? if >=1.21.2
import net.minecraft.client.InactivityFpsLimit;

// Only in the Profile World run: holds a fixed list of setups for a fixed time each, so a profiler sees the same
// work every run, then quits. A marker is run before and after each phase; ProfileReport finds the phases in the
// profiler's snapshot by those markers.
final class TestProfile {
    static final boolean ENABLED = Boolean.getBoolean("scaleme.test.profile");

    private static final Logger LOGGER = LoggerFactory.getLogger("ScaleMe Profile");
    private static final int FIRST_PHASE_TICK = 100;
    // Carpet looks names up online, so the test players arrive a few seconds after the build.
    private static final int PLAYER_WAIT_TICKS = 600;
    // After a phase's setup, before it is measured: the teleport, the items and the FPS counter need a moment.
    private static final int SETTLE_TICKS = 40;
    private static final int FPS_SAMPLE_TICKS = 20;
    private static final long MARKER_NANOS = 300_000_000L;

    private static final List<Phase> PHASES = phases();

    private static int phase = -1;
    private static int phaseTicks;
    private static long fpsSum;
    private static int fpsSamples;
    private static final List<String> RESULTS = new ArrayList<>();

    private static int savedFramerateLimit;
    private static boolean savedVsync;
    //? if >=1.21.2
    private static InactivityFpsLimit savedInactivityLimit;

    private TestProfile() {}

    private record Phase(String name, int seconds, Scene scene) {}

    static List<Scene> scenes() {
        List<Scene> scenes = new ArrayList<>();
        for (Phase each : PHASES) scenes.add(each.scene);
        return scenes;
    }

    // Every phase stands at the crowd, so what is on screen only differs by the settings.
    private static List<Phase> phases() {
        List<Phase> p = new ArrayList<>();
        // Not reported: the first seconds run on code the JVM hasn't compiled yet.
        p.add(phase("Warm-up", 15, () -> {}).scene(s -> s.hands("iron_sword", "shield")));
        p.add(phase("Defaults", 40, () -> {}).scene(s -> s.hands("iron_sword", "shield")));
        p.add(phase("Hand", 40, TestProfile::handSettings).scene(s -> s.hands("iron_sword", "shield")
                .everyTick(TestProfile::swing)));
        p.add(phase("Scales and tags", 30, TestProfile::scaleSettings).scene(s -> s.hands("iron_sword", "shield")));
        p.add(phase("Overrides", 30, TestProfile::overrides).scene(s -> s.hands("iron_sword", "shield")));
        p.add(phase("Everything", 30, () -> {
            handSettings();
            scaleSettings();
            overrides();
        }).scene(s -> s.hands("iron_sword", "shield")));
        // The live menu only exists on 1.21.10 and newer.
        //? if >=1.21.10 {
        String[] tabs = {"Size", "Name Tags", "Hand", "View"};
        for (int tab = 0; tab < tabs.length; tab++) {
            int page = tab;
            p.add(phase("Menu: " + tabs[tab], 10, () -> {}).scene(s -> s.hands("iron_sword", "shield").menu(page)));
        }
        //?}
        return p;
    }

    private static void swing(Minecraft client) {
        if (TestRunner.sceneTicks() % 8 != 0) return;
        InteractionHand hand = InteractionHand.MAIN_HAND;
        // 26.3 gave each swing its animation.
        //? if >=26.3 {
        client.player.swing(hand, client.player.getItemInHand(hand).getAttackAnimation(), false);
        //?} else
        //client.player.swing(hand);
    }

    private static PhaseBuilder phase(String name, int seconds, Runnable settings) {
        return new PhaseBuilder(name, seconds, settings);
    }

    private record PhaseBuilder(String name, int seconds, Runnable settings) {
        Phase scene(java.util.function.Consumer<Scene> setup) {
            Scene scene = new Scene("Profile", name, TestStations.CROWD, "Profiling: " + name + ". Leave the window alone.", settings);
            setup.accept(scene);
            return new Phase(name, seconds, scene);
        }
    }

    private static void handSettings() {
        ScaleMeConfig.customHandEnabled = true;
        ScaleMeConfig.mainItemSize = 0.45F;
        ScaleMeConfig.mainItemX = 0.007F;
        ScaleMeConfig.mainItemY = 0.176F;
        ScaleMeConfig.mainItemZ = 0.065F;
        ScaleMeConfig.mainItemYaw = -1.4F;
        ScaleMeConfig.mainSwingSpeed = 50;
        ScaleMeConfig.mainIgnoreHaste = true;
        ScaleMeConfig.mainSwingFollowsSize = true;
        ScaleMeConfig.heldItemSize = 1.5F;
    }

    private static void scaleSettings() {
        ScaleMeConfig.othersScale = 1.5F;
        ScaleMeConfig.npcScale = 1.5F;
        ScaleMeConfig.hostileMobScale = 1.5F;
        ScaleMeConfig.neutralMobScale = 0.75F;
        ScaleMeConfig.passiveMobScale = 1.25F;
        ScaleMeConfig.droppedItemScale = 1.5F;
        ScaleMeConfig.otherEntityScale = 1.5F;
        ScaleMeConfig.nameTagScale = 1.5F;
        ScaleMeConfig.nameTagDistanceSize = 50;
    }

    private static void overrides() {
        PlayerOverrides.all().add(new PlayerOverride("Banker", 1.5F, 1.5F, new PlayerOverride.Entry("Banker")));
        PlayerOverrides.all().add(new PlayerOverride("Regex", 0.75F, 1.0F, PlayerOverride.Entry.regex("^gri")));
        PlayerOverrides.changed();
        MobOverrides.all().add(new MobOverride("Pigs", 1.5F, new MobOverride.Entry(MobOverride.Type.TYPE, "pig")));
        MobOverrides.all().add(new MobOverride("Named", 0.75F, new MobOverride.Entry(MobOverride.Type.NAME, "crowd 1")));
        MobOverrides.changed();
        HandSettings swords = new HandSettings();
        swords.mainItemSize = 0.6F;
        ItemOverrides.all().add(new ItemOverride("Swords", true, swords, new ItemOverride.Entry(ItemOverride.Type.GROUP, "swords")));
        ItemOverrides.changed();
        ScaleMeConfig.customHandEnabled = true;
    }

    static void tick(Minecraft client, int ticksInWorld) {
        if (!ENABLED || phase >= PHASES.size()) return;

        if (phase < 0) {
            if (ticksInWorld < FIRST_PHASE_TICK) return;
            if (!playersArrived(client) && ticksInWorld < FIRST_PHASE_TICK + PLAYER_WAIT_TICKS) return;
            if (!playersArrived(client)) LOGGER.error("PROFILE PROBLEM the test players never arrived, so phases draw fewer entities");
            unlimitedFrames(client);
            start(client, 0);
            return;
        }

        phaseTicks++;
        int measured = phaseTicks - SETTLE_TICKS;
        if (measured == 0) phaseMarker();
        if (measured <= 0) return;

        // The game's FPS counter covers the last second, so the first sample waits for a whole measured one.
        if (measured % FPS_SAMPLE_TICKS == 0 && measured >= 2 * FPS_SAMPLE_TICKS) {
            fpsSum += client.getFps();
            fpsSamples++;
        }
        if (measured < PHASES.get(phase).seconds * 20) return;

        phaseMarker();
        record(client);
        if (phase + 1 < PHASES.size()) {
            start(client, phase + 1);
        } else {
            phase = PHASES.size();
            finish(client);
        }
    }

    private static void start(Minecraft client, int index) {
        phase = index;
        phaseTicks = 0;
        fpsSum = 0L;
        fpsSamples = 0;
        TestRunner.showScene(client, index);
        LOGGER.info("PROFILE PHASE {} [{}]", index + 1, PHASES.get(index).name);
    }

    private static void record(Minecraft client) {
        int entities = 0;
        for (Entity ignored : client.level.entitiesForRendering()) entities++;
        Phase done = PHASES.get(phase);
        double fps = fpsSamples == 0 ? 0.0D : (double) fpsSum / fpsSamples;
        RESULTS.add(String.format(Locale.ROOT, "%s\t%d\t%.1f\t%d", done.name, done.seconds, fps, entities));
    }

    private static void finish(Minecraft client) {
        restoreFrames(client);
        Path file = client.gameDirectory.toPath().resolve("profiles").resolve("phases.tsv");
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, RESULTS);
        } catch (IOException e) {
            LOGGER.error("PROFILE PROBLEM couldn't write {}", file, e);
        }
        LOGGER.info("PROFILE DONE phases={} file={}", RESULTS.size(), file);
        client.stop();
    }

    private static boolean playersArrived(Minecraft client) {
        int found = 0;
        for (Player player : client.level.players()) {
            if (player != client.player) found++;
        }
        return found >= StationBuilder.REAL_PLAYERS.size() + StationBuilder.NPCS.size();
    }

    // Only for this run: the options are put back before the game saves them on exit. Without input the game would
    // otherwise drop to 30 FPS after a minute.
    private static void unlimitedFrames(Minecraft client) {
        savedFramerateLimit = client.options.framerateLimit().get();
        savedVsync = client.options.enableVsync().get();
        client.options.framerateLimit().set(260);
        client.options.enableVsync().set(false);
        //? if >=1.21.2 {
        savedInactivityLimit = client.options.inactivityFpsLimit().get();
        client.options.inactivityFpsLimit().set(InactivityFpsLimit.MINIMIZED);
        //?}
    }

    private static void restoreFrames(Minecraft client) {
        client.options.framerateLimit().set(savedFramerateLimit);
        client.options.enableVsync().set(savedVsync);
        //? if >=1.21.2
        client.options.inactivityFpsLimit().set(savedInactivityLimit);
    }

    // ProfileReport finds this method by name in the snapshot, in both the CPU and the allocation samples, so it must
    // keep its name. It burns time in plain Java, where every profiler samples, and allocates throughout: the
    // allocation sampler is rate limited, so a short burst can be missed entirely.
    private static long phaseMarker() {
        long end = System.nanoTime() + MARKER_NANOS;
        long sum = 0L;
        while (System.nanoTime() < end) {
            for (int i = 0; i < 100_000; i++) sum = sum * 31L + (sum >>> 7) + i;
            for (int i = 0; i < 64; i++) {
                byte[] block = new byte[16 * 1024];
                block[(int) (sum & 0xFFF)] = 1;
                sum += block.length + block[0];
            }
        }
        return sum;
    }
}
