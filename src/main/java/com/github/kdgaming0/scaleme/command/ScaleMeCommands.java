package com.github.kdgaming0.scaleme.command;

import com.github.kdgaming0.scaleme.ScaleMe;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.mojang.brigadier.context.CommandContext;
import eu.midnightdust.lib.config.MidnightConfig;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

//? if >=26.1 {
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;
//?} else
//import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public final class ScaleMeCommands {
    public static final String HIDE_HYPIXEL_NOTICE = "/scaleme hidehypixelnotice";

    private ScaleMeCommands() {
    }

    public static void register() {
        //noinspection unused
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
                literal("scaleme")
                        .executes(ScaleMeCommands::openConfig)
                        .then(literal("config").executes(ScaleMeCommands::openConfig))
                        //? if >=1.21.9
                        .then(literal("hidehypixelnotice").executes(ScaleMeCommands::hideHypixelNotice))
        ));
    }

    private static int openConfig(CommandContext<FabricClientCommandSource> context) {
        Minecraft client = Minecraft.getInstance();
        Runnable open = () -> {
            Screen screen = MidnightConfig.getScreen(null, ScaleMe.MOD_ID);
            //? if >=26.2 {
            client.gui.setScreen(screen);
            //?} else
            //client.setScreen(screen);
        };
        //? if >=1.21.9 {
        client.schedule(open);
        //?} else
        //client.tell(open);
        return 1;
    }

    private static int hideHypixelNotice(CommandContext<FabricClientCommandSource> context) {
        ScaleMeConfig.showHypixelNotice = false;
        ScaleMeConfig.write(ScaleMe.MOD_ID);
        context.getSource().sendFeedback(
                Component.translatable("scaleme.hypixel.hidden").withStyle(ChatFormatting.GRAY));
        return 1;
    }
}
