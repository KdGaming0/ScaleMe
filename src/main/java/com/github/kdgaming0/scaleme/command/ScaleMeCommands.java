package com.github.kdgaming0.scaleme.command;

import com.github.kdgaming0.scaleme.ScaleMe;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.util.HandPresets;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import eu.midnightdust.lib.config.MidnightConfig;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

//? if >=1.21.10
import com.github.kdgaming0.scaleme.gui.ScaleMeScreen;
//? if >=26.1 {
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;
//?} else
//import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public final class ScaleMeCommands {
    public static final String HIDE_HYPIXEL_NOTICE = "/scaleme hidehypixelnotice";

    private ScaleMeCommands() {
    }

    public static void register() {
        LiteralArgumentBuilder<FabricClientCommandSource> preset = literal("preset");
        for (HandPresets handPreset : HandPresets.values()) {
            preset.then(literal(handPreset.id()).executes(context -> applyPreset(context, handPreset)));
        }

        //noinspection unused
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
                literal("scaleme")
                        .executes(ScaleMeCommands::openMenu)
                        .then(literal("config").executes(ScaleMeCommands::openConfig))
                        .then(preset)
                        //? if >=1.21.9
                        .then(literal("hidehypixelnotice").executes(ScaleMeCommands::hideHypixelNotice))
        ));
    }

    // Version 1.20.1 and 1.21.1 don't have the custom screen.
    private static int openMenu(CommandContext<FabricClientCommandSource> context) {
        //? if >=1.21.10 {
        return openScreen(ScaleMeScreen::new);
        //?} else
        //return openConfig(context);
    }

    private static int openConfig(CommandContext<FabricClientCommandSource> context) {
        return openScreen(() -> MidnightConfig.getScreen(null, ScaleMe.MOD_ID));
    }

    private static int openScreen(Supplier<Screen> screenFactory) {
        Minecraft client = Minecraft.getInstance();
        Runnable open = () -> {
            Screen screen = screenFactory.get();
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

    private static int applyPreset(CommandContext<FabricClientCommandSource> context, HandPresets preset) {
        preset.applyToMain();
        ScaleMeConfig.write(ScaleMe.MOD_ID);
        context.getSource().sendFeedback(Component.translatable("scaleme.preset.applied",
                Component.translatable(preset.translationKey())).withStyle(ChatFormatting.GRAY));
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
