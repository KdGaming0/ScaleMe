package com.github.kdgaming0.scaleme;

import com.github.kdgaming0.scaleme.compat.OptionalHooks;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.util.HandOverrides;
//? if >=1.21.9 {
import com.github.kdgaming0.scaleme.util.HypixelLocation;
import com.github.kdgaming0.scaleme.util.HypixelParty;
import com.github.kdgaming0.scaleme.util.SkyblockAreas;
//?}
import com.github.kdgaming0.scaleme.util.Screens;
import com.github.kdgaming0.scaleme.util.ThirdPersonCamera;
import eu.midnightdust.lib.config.MidnightConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;

// The client's startup and events. Each loader's entrypoint in platform/ registers the keys and commands and calls these.
public final class ScaleMeClient {
    private static boolean screenWasOpen;

    private ScaleMeClient() {
    }

    public static void init() {
        OptionalHooks.checkFinished();
    }

    public static void onJoin(Minecraft client) {
        showFirstJoinNotice(client);
    }

    public static void onDisconnect() {
        ThirdPersonCamera.resetZoom();
    }

    public static void onStartTick(Minecraft client) {
        boolean screenOpen = Screens.anyOpen();
        if (screenOpen || screenWasOpen) HandOverrides.mainChanged();
        screenWasOpen = screenOpen;
    }

    public static void onEndTick(Minecraft client) {
        ScaleMeKeys.tick(client);
        // Hypixel code only exists on 1.21.9 and newer.
        //? if >=1.21.9 {
        HypixelLocation.tick();
        HypixelParty.tick();
        SkyblockAreas.tick();
        //?}
    }

    private static void showFirstJoinNotice(Minecraft client) {
        if (client.player == null) return;
        String key = ScaleMeConfig.showUpdateNotice ? "scaleme.update"
                : ScaleMeConfig.showWelcomeNotice ? "scaleme.welcome" : null;
        if (key == null) return;
        ScaleMeConfig.showUpdateNotice = false;
        ScaleMeConfig.showWelcomeNotice = false;
        MidnightConfig.write(ScaleMe.MOD_ID);
        String text = key + ".text";
        //? if <1.21.10
        //if (key.equals("scaleme.update")) text += ".classic";

        Component hover = Component.translatable("scaleme.notice.open");
        Component link = Component.literal("/scaleme").withStyle(style -> style
                .withColor(ChatFormatting.AQUA)
                .withUnderlined(true)
                // ClickEvent and HoverEvent became sets of records in 1.21.5.
                //? if >=1.21.5 {
                .withClickEvent(new ClickEvent.RunCommand("/scaleme"))
                .withHoverEvent(new HoverEvent.ShowText(hover)));
        //?} else {
                /*.withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/scaleme"))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, hover)));
                *///?}
        Component message = Component.empty()
                .append(Component.translatable(key + ".title").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD))
                .append("\n")
                .append(Component.translatable(text, link).withStyle(ChatFormatting.GRAY));
        Screens.chat(message);
    }
}
