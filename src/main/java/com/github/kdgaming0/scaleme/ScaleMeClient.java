package com.github.kdgaming0.scaleme;

import com.github.kdgaming0.scaleme.command.ScaleMeCommands;
import com.github.kdgaming0.scaleme.compat.OptionalHooks;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.util.HandOverrides;
import com.github.kdgaming0.scaleme.util.ThirdPersonCamera;
import eu.midnightdust.lib.config.MidnightConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;

//? if >=1.21.9
import com.github.kdgaming0.scaleme.util.HypixelLocation;
//? if >=1.21.10
import com.github.kdgaming0.scaleme.gui.ClassicMenuLink;

public class ScaleMeClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        OptionalHooks.checkFinished();
        ScaleMeCommands.register();
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> showFirstJoinNotice(client));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ThirdPersonCamera.resetZoom());
        ClientTickEvents.START_CLIENT_TICK.register(client -> HandOverrides.mainChanged());
        ScaleMeKeys.register();
        ClientTickEvents.END_CLIENT_TICK.register(ScaleMeKeys::tick);
        //? if >=1.21.9
        HypixelLocation.register();
        //? if >=1.21.10
        ClassicMenuLink.register();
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
        //? if >=26.1 {
        client.player.sendSystemMessage(message);
        //?} else
        //client.player.displayClientMessage(message, false);
    }
}
