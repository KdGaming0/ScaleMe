package com.github.kdgaming0.scaleme.testmod;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

import java.util.List;
//? if >=1.21.9
import net.minecraft.resources.Identifier;

// The test world's keys: moving between scenes, the script, verdicts and the panel. TestRunner reads them every tick.
final class TestKeys {
    // Categories became objects in 1.21.9. NeoForge registers them through its event instead.
    //? if >=1.21.9 {
    //? if neoforge {
    /*static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Identifier.fromNamespaceAndPath("scaleme-testmod", "test"));
    *///?} else
    static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("scaleme-testmod", "test"));
    //?} else
    //private static final String CATEGORY = "key.category.scaleme-testmod.test";

    static KeyMapping NEXT_SCENE;
    static KeyMapping PREVIOUS_SCENE;
    static KeyMapping NEXT_GROUP;
    static KeyMapping PREVIOUS_GROUP;
    static KeyMapping REBUILD;
    // Auto mode (the script plays) or manual mode (each step waits for you), see ScriptPlayer.
    static KeyMapping PAUSE_SCRIPT;
    // Verdicts for results.md, see TestResults.
    static KeyMapping PASS;
    static KeyMapping FAIL;
    static KeyMapping TOGGLE_PANEL;

    private TestKeys() {}

    // Creates the keys, for the loader to register.
    static List<KeyMapping> create() {
        NEXT_SCENE = create("next_scene", InputConstants.KEY_RIGHT);
        PREVIOUS_SCENE = create("previous_scene", InputConstants.KEY_LEFT);
        NEXT_GROUP = create("next_group", InputConstants.KEY_UP);
        PREVIOUS_GROUP = create("previous_group", InputConstants.KEY_DOWN);
        REBUILD = create("rebuild", InputConstants.KEY_HOME);
        PAUSE_SCRIPT = create("pause_script", InputConstants.KEY_P);
        PASS = create("pass", InputConstants.KEY_Y);
        FAIL = create("fail", InputConstants.KEY_N);
        TOGGLE_PANEL = create("toggle_panel", InputConstants.KEY_H);
        return List.of(NEXT_SCENE, PREVIOUS_SCENE, NEXT_GROUP, PREVIOUS_GROUP, REBUILD, PAUSE_SCRIPT, PASS, FAIL, TOGGLE_PANEL);
    }

    private static KeyMapping create(String name, int key) {
        return new KeyMapping("key.scaleme-testmod." + name, key, CATEGORY);
    }
}
