package com.github.kdgaming0.scaleme.testmod;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
//? if >=26.1 {
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//?} else
//import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
//? if >=1.21.9
import net.minecraft.resources.Identifier;

// The test world's keys: moving between scenes, the script, verdicts and the panel. TestRunner reads them every tick.
final class TestKeys {
    // Categories became objects in 1.21.9.
    //? if >=1.21.9 {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("scaleme-testmod", "test"));
    //?} else
    //private static final String CATEGORY = "key.category.scaleme-testmod.test";

    static final KeyMapping NEXT_SCENE = register("next_scene", InputConstants.KEY_RIGHT);
    static final KeyMapping PREVIOUS_SCENE = register("previous_scene", InputConstants.KEY_LEFT);
    static final KeyMapping NEXT_GROUP = register("next_group", InputConstants.KEY_UP);
    static final KeyMapping PREVIOUS_GROUP = register("previous_group", InputConstants.KEY_DOWN);
    static final KeyMapping REBUILD = register("rebuild", InputConstants.KEY_HOME);
    // Auto mode (the script plays) or manual mode (each step waits for you), see ScriptPlayer.
    static final KeyMapping PAUSE_SCRIPT = register("pause_script", InputConstants.KEY_P);
    // Verdicts for results.md, see TestResults.
    static final KeyMapping PASS = register("pass", InputConstants.KEY_Y);
    static final KeyMapping FAIL = register("fail", InputConstants.KEY_N);
    static final KeyMapping TOGGLE_PANEL = register("toggle_panel", InputConstants.KEY_H);

    private TestKeys() {}

    // Forces the keys above to register during client init.
    static void init() {}

    private static KeyMapping register(String name, int key) {
        KeyMapping mapping = new KeyMapping("key.scaleme-testmod." + name, key, CATEGORY);
        // Fabric renamed KeyBindingHelper to KeyMappingHelper in 26.1.
        //? if >=26.1 {
        return KeyMappingHelper.registerKeyMapping(mapping);
        //?} else
        //return KeyBindingHelper.registerKeyBinding(mapping);
    }
}
