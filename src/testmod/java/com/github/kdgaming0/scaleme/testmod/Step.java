package com.github.kdgaming0.scaleme.testmod;

import net.minecraft.client.Minecraft;

/**
 * One step of a scene's script: something the player or the world does, and what to look for while it happens.
 * Build steps with {@link Steps}, not with this constructor.
 * <p>
 * A step plays one of two ways, chosen by the P key (see {@link ScriptPlayer}):
 * <ul>
 *     <li><b>Auto</b>: the test mod performs {@link #action} for {@link #ticks} ticks, pressing the real key bindings,
 *     so the game takes the same code path as when you press them.</li>
 *     <li><b>Manual</b> (paused): the panel tells you what to do, and the step waits until {@link #check} sees that
 *     you did it. A step without a check (a wait, or something only the world does) plays by itself in both modes.</li>
 * </ul>
 */
final class Step {
    /** Shown on the panel while the step plays, such as "Hold right-click: the shield blocks from its vanilla spot". */
    final String text;
    /** How long the step lasts in auto mode. In manual mode a step with a check lasts until the check passes. */
    final int ticks;
    final Action action;
    /** Null for a step that plays by itself in both modes. */
    final Check check;

    Step(String text, int ticks, Action action, Check check) {
        this.text = text;
        this.ticks = ticks;
        this.action = action;
        this.check = check;
    }

    /**
     * What auto mode does. Every callback runs on the client thread at the end of a client tick.
     */
    interface Action {
        Action NONE = new Action() {
        };

        /** Runs once when the step begins. */
        default void start(Minecraft client) {
        }

        /** Runs every tick of the step, {@code tick} counting from 0, so the action can hold keys or move smoothly. */
        default void tick(Minecraft client, int tick) {
        }

        /** Runs once when the step ends, also when the scene changes or the script is paused: release what was held. */
        default void stop(Minecraft client) {
        }
    }

    /**
     * What manual mode waits for. {@link ScriptPlayer.Watch} holds what was true when the step began (camera, slot,
     * view direction) and what your keys did this tick.
     */
    interface Check {
        boolean done(ScriptPlayer.Watch watch);
    }
}
