package com.github.kdgaming0.scaleme;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig.HideOtherPlayers;
import com.github.kdgaming0.scaleme.util.Screens;
import com.github.kdgaming0.scaleme.util.WelcomeNotice;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.List;

//? if >=1.21.9
import net.minecraft.resources.Identifier;
//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.gui.ScaleMeScreen;
//?} else
//import eu.midnightdust.lib.config.MidnightConfig;

// Optional keys, all unbound by default.
public final class ScaleMeKeys {
    // NeoForge registers key categories through its event instead.
    //? if >=1.21.9 {
    //? if neoforge {
    /*public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Identifier.fromNamespaceAndPath(ScaleMe.MOD_ID, "main"));
    *///?} else
    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(ScaleMe.MOD_ID, "main"));
    //?} else
    //private static final String CATEGORY = "key.category.scaleme.main";

    private static KeyMapping openMenu;
    private static KeyMapping toggleCustomHand;
    private static KeyMapping toggleHidePlayers;
    private static HideOtherPlayers lastHideMode = HideOtherPlayers.EVERYWHERE;

    private ScaleMeKeys() {
    }

    /**
     * Creates the keys, for the loader to register.
     */
    public static List<KeyMapping> create() {
        openMenu = create("open_menu");
        toggleCustomHand = create("toggle_custom_hand");
        toggleHidePlayers = create("toggle_hide_players");
        return List.of(openMenu, toggleCustomHand, toggleHidePlayers);
    }

    private static KeyMapping create(String name) {
        return new KeyMapping("key.scaleme." + name, InputConstants.UNKNOWN.getValue(), CATEGORY);
    }

    public static void tick(Minecraft client) {
        if (client.player == null) return;
        while (openMenu.consumeClick()) openMenu();
        while (toggleCustomHand.consumeClick()) toggleCustomHand(client);
        while (toggleHidePlayers.consumeClick()) toggleHidePlayers(client);
    }

    public static Component openMenuShortcut() {
        return openMenu == null || openMenu.isUnbound() ? null : openMenu.getTranslatedKeyMessage();
    }

    private static void openMenu() {
        WelcomeNotice.menuOpened();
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
            case WITHIN ->
                    Component.translatable("scaleme.keys.hide_players.within", ScaleMeConfig.hideOtherPlayersDistance);
        });
    }

    private static void show(Minecraft client, Component message) {
        Screens.overlay(message);
    }
}
