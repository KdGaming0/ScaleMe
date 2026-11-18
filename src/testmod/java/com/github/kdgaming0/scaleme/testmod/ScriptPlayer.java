package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.util.ThirdPersonCamera;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

import java.util.List;

/**
 * Plays the current scene's script, one {@link Step} at a time, and loops it so you can watch again.
 * <p>
 * P switches between auto mode, where the test mod performs every step, and manual mode, where each step waits until
 * you have done it yourself. Pausing lets go of every key the script holds, so your own input takes over at once.
 * Steps without a check (waits, things only the world does) play by themselves in both modes.
 * <p>
 * Smoke runs always play in auto mode and move on once the script has played through once ({@link #playedOnce}).
 */
final class ScriptPlayer {
    // The pause between two plays of a looping script, so the end of one play can be seen.
    private static final int LOOP_PAUSE_TICKS = 30;

    private static List<Step> steps = List.of();
    private static int index;
    private static int stepTick;
    private static boolean started;
    private static boolean manual;
    private static int plays;
    private static int loopPause;
    private static Watch watch;

    private ScriptPlayer() {}

    /** Starts the scene's script from its first step, or stops any script when the scene has none. */
    static void start(Minecraft client, Scene scene) {
        stopStep(client);
        steps = scene.script;
        index = 0;
        stepTick = 0;
        started = false;
        plays = 0;
        loopPause = 0;
    }

    /** Runs at the start of every client tick, before Minecraft uses this tick's key presses. */
    static void beforeTick(Minecraft client) {
        if (client.player != null) ScriptKeys.sample(client);
    }

    /** Runs at the end of every client tick while a scene is shown. */
    static void tick(Minecraft client) {
        if (steps.isEmpty() || client.player == null) return;
        // A screen (chat, the menu, the pause screen) gets your input, so nothing is pressed behind it.
        if (screenOpen(client)) {
            ScriptKeys.releaseAll();
            return;
        }
        if (loopPause > 0) {
            loopPause--;
            return;
        }

        Step step = steps.get(index);
        boolean auto = !manual || step.check == null;
        if (!started) {
            started = true;
            stepTick = 0;
            watch = new Watch(client);
            if (auto) step.action.start(client);
        }

        if (auto) {
            ScriptKeys.keepHeld();
            step.action.tick(client, stepTick);
            if (++stepTick >= step.ticks) next(client);
        } else if (step.check.done(watch)) {
            next(client);
        }
    }

    // The open screen moved to Gui in 26.2.
    private static boolean screenOpen(Minecraft client) {
        //? if >=26.2 {
        return client.gui.screen() != null;
        //?} else
        //return client.screen != null;
    }

    private static void next(Minecraft client) {
        stopStep(client);
        started = false;
        index++;
        if (index >= steps.size()) {
            index = 0;
            plays++;
            loopPause = LOOP_PAUSE_TICKS;
        }
    }

    // Ends the playing step's action, so nothing stays held or half done.
    private static void stopStep(Minecraft client) {
        if (started && !steps.isEmpty() && (!manual || steps.get(index).check == null)) steps.get(index).action.stop(client);
        ScriptKeys.releaseAll();
    }

    /** P: auto mode, or manual mode where each step waits for you. The step starts again in the new mode. */
    static void togglePause(Minecraft client) {
        stopStep(client);
        started = false;
        manual = !manual;
    }

    static boolean manual() {
        return manual;
    }

    static boolean hasScript() {
        return !steps.isEmpty();
    }

    static boolean playedOnce() {
        return plays > 0;
    }

    /** The current step's text for the panel, or null when the scene has no script. */
    static String stepText() {
        if (steps.isEmpty()) return null;
        if (loopPause > 0) return "(starting again)";
        Step step = steps.get(index);
        String prefix = "Step " + (index + 1) + "/" + steps.size() + ": ";
        boolean waitsForYou = manual && step.check != null;
        return prefix + (waitsForYou ? "YOUR TURN: " : "") + step.text;
    }

    /**
     * What a manual check compares against: the camera, view direction, slot and third-person distance as they were
     * when the step began, plus what your keys did this tick.
     */
    static final class Watch {
        final Minecraft client;
        final float startYaw;
        final float startPitch;
        final int startSlot;
        final CameraType startCamera;
        final float startDistance;

        Watch(Minecraft client) {
            this.client = client;
            this.startYaw = client.player.getYRot();
            this.startPitch = client.player.getXRot();
            this.startSlot = ScriptKeys.selectedSlot(client.player.getInventory());
            this.startCamera = client.options.getCameraType();
            this.startDistance = ThirdPersonCamera.distance();
        }

        boolean pressed(KeyMapping key) {
            return ScriptKeys.pressed(key);
        }

        int downTicks(KeyMapping key) {
            return ScriptKeys.downTicks(key);
        }

        float turnedYaw() {
            return Math.abs(client.player.getYRot() - startYaw);
        }

        float turnedPitch() {
            return client.player.getXRot() - startPitch;
        }
    }
}
