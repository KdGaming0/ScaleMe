package com.github.kdgaming0.scaleme.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class Screens {
    private Screens() {
    }

    public static Screen current() {
        //? if >=26.2 {
        return Minecraft.getInstance().gui.screen();
        //?} else
        //return Minecraft.getInstance().screen;
    }

    public static boolean anyOpen() {
        return current() != null;
    }

    public static void open(Screen screen) {
        //? if >=26.2 {
        Minecraft.getInstance().gui.setScreen(screen);
        //?} else
        //Minecraft.getInstance().setScreen(screen);
    }

    public static boolean hudHidden() {
        //? if >=26.2 {
        return Minecraft.getInstance().gui.hud.isHidden();
        //?} else
        //return Minecraft.getInstance().options.hideGui;
    }

    public static void setHudHidden(boolean hidden) {
        //? if >=26.2 {
        if (hudHidden() != hidden) Minecraft.getInstance().gui.hud.toggle();
        //?} else
        //Minecraft.getInstance().options.hideGui = hidden;
    }
}
