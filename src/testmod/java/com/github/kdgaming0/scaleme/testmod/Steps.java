package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.util.ThirdPersonCamera;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.util.Mth;

import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * The building blocks of a scene's script. Each method returns one {@link Step}: what auto mode does, what manual mode
 * waits for you to do, and the text the panel shows meanwhile. Use them with {@link Scene#script}:
 * <pre>{@code
 * new Scene("Hand", "Hide off-hand item", PLAYERS, "Only the sword shows.", () -> { ... })
 *         .hands("iron_sword", "shield")
 *         .script(Steps.holdUse(40, "Hold right-click: the shield appears while you block"),
 *                 Steps.pause(20, "Let go: the shield goes away again"));
 * }</pre>
 * Write each text as what you see during the step. In manual mode the same text tells you what to do, so start it
 * with the action ("Click", "Hold right-click", "Turn left").
 */
final class Steps {
    // How long a single click step lasts in auto mode: one swing takes 6 ticks, plus time to watch it settle.
    private static final int CLICK_TICKS = 20;
    // How long manual mode wants a key held before a hold step counts as done.
    private static final int MANUAL_HOLD_TICKS = 20;

    private Steps() {}

    // ---- waiting -------------------------------------------------------------------------------------------------

    /** Does nothing for a while, so a result can be seen. Plays by itself in both modes. */
    static Step pause(int ticks, String text) {
        return new Step(text, ticks, Step.Action.NONE, null);
    }

    /**
     * Runs something on the client when the step starts, such as changing a setting mid-scene or showing the block
     * pose preview, then waits {@code ticks}. Plays by itself in both modes.
     */
    static Step run(int ticks, String text, Consumer<Minecraft> run) {
        return new Step(text, ticks, new Step.Action() {
            @Override
            public void start(Minecraft client) {
                run.accept(client);
            }
        }, null);
    }

    // ---- mouse buttons -------------------------------------------------------------------------------------------

    /** One left click: a swing, or a hit when an entity is in reach. */
    static Step click(String text) {
        return clicks(1, CLICK_TICKS, text);
    }

    /** {@code count} left clicks, {@code gap} ticks apart, such as clicking again mid-swing for Repeated Swings. */
    static Step clicks(int count, int gap, String text) {
        return new Step(text, count * gap, new Step.Action() {
            @Override
            public void tick(Minecraft client, int tick) {
                if (tick % gap == 0) ScriptKeys.press(client.options.keyAttack);
            }
        }, watch -> watch.pressed(watch.client.options.keyAttack));
    }

    /** Holds left click, as when mining. */
    static Step holdAttack(int ticks, String text) {
        return hold(options -> options.keyAttack, ticks, text);
    }

    /** One right click: places the held block, throws, or starts eating or blocking for a moment. */
    static Step use(String text) {
        return new Step(text, CLICK_TICKS, new Step.Action() {
            @Override
            public void start(Minecraft client) {
                ScriptKeys.press(client.options.keyUse);
            }
        }, watch -> watch.pressed(watch.client.options.keyUse));
    }

    /** Holds right click: blocking with a shield or sword, eating, drawing a bow, looking through a spyglass. */
    static Step holdUse(int ticks, String text) {
        return hold(options -> options.keyUse, ticks, text);
    }

    /**
     * Holds right click and, just before letting go in auto mode, checks {@code holds}: a smoke run reports a
     * problem when it is false, so a hold that should show the block pose is checked while it is held.
     */
    static Step holdUse(int ticks, String text, BooleanSupplier holds, String problem) {
        Step hold = holdUse(ticks, text);
        return new Step(text, ticks, new Step.Action() {
            @Override
            public void start(Minecraft client) {
                hold.action.start(client);
            }

            @Override
            public void tick(Minecraft client, int tick) {
                if (tick == ticks - 1 && !holds.getAsBoolean()) TestSmoke.problem("[{}] {}", TestRunner.scene().name, problem);
            }

            @Override
            public void stop(Minecraft client) {
                hold.action.stop(client);
            }
        }, hold.check);
    }

    // ---- movement ------------------------------------------------------------------------------------------------

    /** Walks forward, for hand and view bobbing. */
    static Step walk(int ticks, String text) {
        return hold(options -> options.keyUp, ticks, text);
    }

    /** Walks backwards, to come back after {@link #walk}. */
    static Step walkBack(int ticks, String text) {
        return hold(options -> options.keyDown, ticks, text);
    }

    static Step sneak(int ticks, String text) {
        return hold(options -> options.keyShift, ticks, text);
    }

    static Step jump(String text) {
        return new Step(text, CLICK_TICKS, new Step.Action() {
            @Override
            public void tick(Minecraft client, int tick) {
                // Held for a few ticks, because a jump is only taken while standing on the ground.
                ScriptKeys.hold(client.options.keyJump, tick < 3);
            }
        }, watch -> watch.pressed(watch.client.options.keyJump));
    }

    /**
     * Turns the view sideways by {@code degrees} (positive is right) over {@code ticks}, at an even speed. Manual
     * mode waits until you have turned most of that way.
     */
    static Step turn(float degrees, int ticks, String text) {
        return new Step(text, ticks, new Step.Action() {
            @Override
            public void tick(Minecraft client, int tick) {
                // Set after the player's own tick, so the frames in between still turn smoothly.
                client.player.setYRot(client.player.getYRot() + degrees / ticks);
            }
        }, watch -> watch.turnedYaw() >= Math.abs(degrees) * 0.6F);
    }

    /**
     * Turns the view to an absolute direction over {@code ticks}: {@code yaw} 0 faces south (the stations), pitch
     * -90 is straight up. Manual mode waits until you have looked far enough up or down.
     */
    static Step look(float yaw, float pitch, int ticks, String text) {
        float[] from = new float[2];
        return new Step(text, ticks, new Step.Action() {
            @Override
            public void start(Minecraft client) {
                from[0] = client.player.getYRot();
                from[1] = client.player.getXRot();
            }

            @Override
            public void tick(Minecraft client, int tick) {
                float progress = (tick + 1) / (float) ticks;
                client.player.setYRot(Mth.lerp(progress, from[0], yaw));
                client.player.setXRot(Mth.lerp(progress, from[1], pitch));
            }
        }, watch -> Math.abs(watch.turnedPitch()) >= Math.abs(pitch - watch.startPitch) * 0.6F
                && watch.turnedYaw() >= Math.abs(Mth.wrapDegrees(yaw - watch.startYaw)) * 0.6F);
    }

    // ---- hotbar and camera ---------------------------------------------------------------------------------------

    /** Selects a hotbar slot (0 to 8), like scrolling or a number key. Give the slots items with {@link Scene#hotbar}. */
    static Step slot(int slot, String text) {
        return new Step(text, CLICK_TICKS, new Step.Action() {
            @Override
            public void start(Minecraft client) {
                ScriptKeys.selectSlot(client.player.getInventory(), slot);
            }
        }, watch -> ScriptKeys.selectedSlot(watch.client.player.getInventory()) != watch.startSlot);
    }

    /** Presses F5 (Toggle Perspective), so Camera Views and its skips are used as in the game. */
    static Step perspective(String text) {
        return new Step(text, 40, new Step.Action() {
            @Override
            public void start(Minecraft client) {
                ScriptKeys.press(client.options.keyTogglePerspective);
            }
        }, watch -> watch.client.options.getCameraType() != watch.startCamera);
    }

    /** Switches straight to a camera view, without F5's cycle. Plays by itself in both modes. */
    static Step camera(CameraType camera, String text) {
        return new Step(text, 10, new Step.Action() {
            @Override
            public void start(Minecraft client) {
                client.options.setCameraType(camera);
            }
        }, null);
    }

    /**
     * Alt + scroll in third person: {@code notches} positive moves the camera further away, one notch every few ticks.
     * Manual mode waits until the camera distance changed.
     */
    static Step zoom(int notches, String text) {
        int gap = 4;
        return new Step(text, Math.abs(notches) * gap + 10, new Step.Action() {
            @Override
            public void tick(Minecraft client, int tick) {
                // The mouse handler hook calls this for Alt + scroll; scrolling down (negative) moves further away.
                if (tick % gap == 0 && tick / gap < Math.abs(notches)) ThirdPersonCamera.scroll(-Math.signum(notches));
            }
        }, watch -> ThirdPersonCamera.distance() != watch.startDistance);
    }

    // ---- the world -----------------------------------------------------------------------------------------------

    /**
     * Runs server commands once when the step starts, such as summoning, mounting or naming something, then waits
     * {@code ticks}. Write {me} for your own player: commands run from the world spawn, where @p could pick one of the
     * test's fake players. Plays by itself in both modes.
     */
    static Step world(int ticks, String text, String... commands) {
        return new Step(text, ticks, new Step.Action() {
            @Override
            public void start(Minecraft client) {
                IntegratedServer server = client.getSingleplayerServer();
                if (server == null) return;
                String me = client.player.getScoreboardName();
                server.execute(() -> {
                    for (String command : commands) TestWorld.command(server, command.replace("{me}", me));
                });
            }
        }, null);
    }

    /** Puts you on the nearest entity of a type, such as "horse". Plays by itself in both modes. */
    static Step ride(String type, String text) {
        return world(40, text, "execute as {me} at @s run ride @s mount @e[type=minecraft:" + type + ",limit=1,sort=nearest]");
    }

    static Step dismount(String text) {
        return world(20, text, "ride {me} dismount");
    }

    /** Removes blocks of this type that a script placed around you, such as stone placed with right-click. */
    static Step clearPlaced(String block) {
        return world(5, "Clearing the placed blocks", "execute at {me} run fill ~-4 ~ ~-4 ~4 ~3 ~4 minecraft:air replace minecraft:" + block);
    }

    /** Fills holes a script mined in the platform around you. */
    static Step repairFloor() {
        return world(5, "Repairing the floor", "execute at {me} run fill ~-4 ~-1 ~-4 ~4 ~-1 ~4 minecraft:smooth_stone replace minecraft:air");
    }

    /** Rebuilds the whole test world, as Home does, so falling or spawning can be seen again. */
    static Step rebuild(int ticks, String text) {
        return new Step(text, ticks, new Step.Action() {
            @Override
            public void start(Minecraft client) {
                TestRunner.rebuild(client);
            }
        }, null);
    }

    /**
     * Moves the entity named {@code name} (a custom name, or a fake player's name) by dx and dz blocks over
     * {@code ticks}, a little each tick, so it walks without AI. Plays by itself in both modes.
     */
    static Step move(String name, double dx, double dz, int ticks, String text) {
        return new Step(text, ticks, new Step.Action() {
            @Override
            public void tick(Minecraft client, int tick) {
                IntegratedServer server = client.getSingleplayerServer();
                if (server == null) return;
                String step = String.format(Locale.ROOT, "execute as @e[name=\"%s\",limit=1] at @s run tp @s ~%.4f ~ ~%.4f",
                        name, dx / ticks, dz / ticks);
                server.execute(() -> TestWorld.command(server, step));
            }
        }, null);
    }

    // ---- shared --------------------------------------------------------------------------------------------------

    // Holds a binding for the step. Manual mode waits until you have held it for a second.
    private static Step hold(Function<net.minecraft.client.Options, KeyMapping> key, int ticks, String text) {
        return new Step(text, ticks, new Step.Action() {
            @Override
            public void start(Minecraft client) {
                ScriptKeys.hold(key.apply(client.options), true);
            }

            @Override
            public void stop(Minecraft client) {
                ScriptKeys.hold(key.apply(client.options), false);
            }
        }, watch -> watch.downTicks(key.apply(watch.client.options)) >= Math.min(ticks, MANUAL_HOLD_TICKS));
    }
}
