package com.github.kdgaming0.scaleme;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig.HideOtherPlayers;
import com.github.kdgaming0.scaleme.util.Screens;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

//? if >=26.1 {
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//?} else
//import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
//? if >=1.21.9
import net.minecraft.resources.Identifier;
//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.gui.ScaleMeScreen;
//?} else
//import eu.midnightdust.lib.config.MidnightConfig;

// Optional keys, all unbound by default. Read at the start of each client tick.
public final class ScaleMeKeys {
    // Categories became objects in 1.21.9.
    //? if >=1.21.9 {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(ScaleMe.MOD_ID, "main"));
    //?} else
    //private static final String CATEGORY = "key.category.scaleme.main";

    private static KeyMapping openMenu;
    private static KeyMapping toggleCustomHand;
    private static KeyMapping toggleHidePlayers;
    // The mode the Hide Other Players key turns back on, for this session.
    private static HideOtherPlayers lastHideMode = HideOtherPlayers.EVERYWHERE;

    private ScaleMeKeys() {
    }

    public static void register() {
        openMenu = register("open_menu");
        toggleCustomHand = register("toggle_custom_hand");
        toggleHidePlayers = register("toggle_hide_players");
    }

    private static KeyMapping register(String name) {
        KeyMapping mapping = new KeyMapping("key.scaleme." + name, InputConstants.UNKNOWN.getValue(), CATEGORY);
        // Fabric renamed KeyBindingHelper to KeyMappingHelper in 26.1.
        //? if >=26.1 {
        return KeyMappingHelper.registerKeyMapping(mapping);
        //?} else
        //return KeyBindingHelper.registerKeyBinding(mapping);
    }

    public static void tick(Minecraft client) {
        if (client.player == null) return;
        while (openMenu.consumeClick()) openMenu();
        while (toggleCustomHand.consumeClick()) toggleCustomHand(client);
        while (toggleHidePlayers.consumeClick()) toggleHidePlayers(client);
    }

    private static void openMenu() {
        //? if >=1.21.10 {
        Screens.open(new ScaleMeScreen());
        //?} else
        //Screens.open(MidnightConfig.getScreen(null, ScaleMe.MOD_ID));
    }

    private static void toggleCustomHand(Minecraft client) {
        ScaleMeConfig.customHandEnabled = !ScaleMeConfig.customHandEnabled;
        ScaleMeConfig.write(ScaleMe.MOD_ID);
        show(client, Component.translatable("scaleme.keys.custom_hand",
                ScaleMeConfig.customHandEnabled ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF));
    }

    private static void toggleHidePlayers(Minecraft client) {
        HideOtherPlayers mode = ScaleMeConfig.hideOtherPlayersMode;
        if (mode == HideOtherPlayers.OFF) {
            ScaleMeConfig.hideOtherPlayersMode = lastHideMode;
        } else {
            lastHideMode = mode;
            ScaleMeConfig.hideOtherPlayersMode = HideOtherPlayers.OFF;
        }
        ScaleMeConfig.write(ScaleMe.MOD_ID);
        show(client, switch (ScaleMeConfig.hideOtherPlayersMode) {
            case OFF -> Component.translatable("scaleme.keys.hide_players.off");
            case EVERYWHERE -> Component.translatable("scaleme.keys.hide_players.everywhere");
            case WITHIN -> Component.translatable("scaleme.keys.hide_players.within", ScaleMeConfig.hideOtherPlayersDistance);
        });
    }

    private static void show(Minecraft client, Component message) {
        //? if >=26.1 {
        client.player.sendOverlayMessage(message);
        //?} else
        //client.player.displayClientMessage(message, true);
    }
}
