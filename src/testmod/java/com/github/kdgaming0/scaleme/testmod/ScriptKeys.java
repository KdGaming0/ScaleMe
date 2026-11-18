package com.github.kdgaming0.scaleme.testmod;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Presses and holds the game's key bindings for scripts, and reads what your own keys did.
 * <p>
 * A press adds to the binding's private click count, exactly what a real key press does, so Minecraft handles it in
 * its next tick through the same code (attack, use, F5) and Scale Me's hooks see a normal press. A hold keeps the
 * binding down until the script lets go; it is set again every tick, so a real key event can't release it early.
 */
final class ScriptKeys {
    private static final Field CLICK_COUNT = clickCountField();

    // Bindings a script holds down right now, so they can all be let go at once.
    private static final Set<KeyMapping> HELD = new HashSet<>();
    // What your own keys did since the last tick, sampled before Minecraft uses the clicks (see sample).
    private static final Map<KeyMapping, Boolean> PRESSED = new HashMap<>();
    private static final Map<KeyMapping, Integer> DOWN_TICKS = new HashMap<>();

    private ScriptKeys() {}

    private static Field clickCountField() {
        try {
            Field field = KeyMapping.class.getDeclaredField("clickCount");
            field.setAccessible(true);
            return field;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("KeyMapping changed, update ScriptKeys", e);
        }
    }

    /** One press, like a click: Minecraft acts on it in its next tick. */
    static void press(KeyMapping key) {
        try {
            CLICK_COUNT.setInt(key, CLICK_COUNT.getInt(key) + 1);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Holds the binding down, or lets it go. */
    static void hold(KeyMapping key, boolean down) {
        key.setDown(down);
        if (down) HELD.add(key);
        else HELD.remove(key);
    }

    /** Lets go of every binding a script holds, for a pause, a scene change or the end of a step. */
    static void releaseAll() {
        for (KeyMapping key : HELD) key.setDown(false);
        HELD.clear();
    }

    /** Keeps held bindings down, run every tick. */
    static void keepHeld() {
        for (KeyMapping key : HELD) key.setDown(true);
    }

    /**
     * Runs at the start of each client tick, before Minecraft consumes clicks, and records what your keys did: a click
     * since the last tick, or a key still down. A quick click can be pressed and released between two ticks, so the
     * click count is the only trace of it.
     */
    static void sample(Minecraft client) {
        for (KeyMapping key : watched(client)) {
            boolean down = key.isDown();
            boolean clicked;
            try {
                clicked = CLICK_COUNT.getInt(key) > 0;
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
            // A binding the script holds isn't you pressing it.
            boolean yours = !HELD.contains(key);
            PRESSED.put(key, yours && (down || clicked));
            DOWN_TICKS.put(key, yours && down ? DOWN_TICKS.getOrDefault(key, 0) + 1 : 0);
        }
    }

    /** Whether you pressed the key since the last tick, or are holding it. */
    static boolean pressed(KeyMapping key) {
        return PRESSED.getOrDefault(key, false);
    }

    /** For how many ticks in a row you have held the key down. */
    static int downTicks(KeyMapping key) {
        return DOWN_TICKS.getOrDefault(key, 0);
    }

    private static KeyMapping[] watched(Minecraft client) {
        return new KeyMapping[]{client.options.keyAttack, client.options.keyUse, client.options.keyUp,
                client.options.keyShift, client.options.keyJump, client.options.keyTogglePerspective};
    }

    // The selected hotbar slot became private in 1.21.5.
    static int selectedSlot(Inventory inventory) {
        //? if >=1.21.10 {
        return inventory.getSelectedSlot();
        //?} else
        //return inventory.selected;
    }

    static void selectSlot(Inventory inventory, int slot) {
        //? if >=1.21.10 {
        inventory.setSelectedSlot(slot);
        //?} else
        //inventory.selected = slot;
    }
}
