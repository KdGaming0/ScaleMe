package com.github.kdgaming0.scaleme.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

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

    public static void chat(Component message) {
        if (Minecraft.getInstance().player == null) return;
        //? if >=26.1 {
        Minecraft.getInstance().player.sendSystemMessage(message);
        //?} else
        //Minecraft.getInstance().player.displayClientMessage(message, false);
    }

    public static void overlay(Component message) {
        if (Minecraft.getInstance().player == null) return;
        //? if >=26.1 {
        Minecraft.getInstance().player.sendOverlayMessage(message);
        //?} else
        //Minecraft.getInstance().player.displayClientMessage(message, true);
    }

    public static Style runCommand(Style style, String command) {
        //? if >=1.21.5 {
        return style.withClickEvent(new ClickEvent.RunCommand(command));
        //?} else
        //return style.withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command));
    }
}
