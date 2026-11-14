package com.github.kdgaming0.scaleme.command;

import com.github.kdgaming0.scaleme.ScaleMe;
import com.github.kdgaming0.scaleme.config.HandPresetCode;
import com.github.kdgaming0.scaleme.config.HandSettings;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.config.UserHandPreset;
import com.github.kdgaming0.scaleme.config.UserHandPresets;
import com.github.kdgaming0.scaleme.util.HandPreset;
import com.github.kdgaming0.scaleme.util.HandPresets;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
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
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;
//?} else {
/*import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;
*///?}

public final class ScaleMeCommands {
    public static final String HIDE_HYPIXEL_NOTICE = "/scaleme hidehypixelnotice";
    private static final String NAME = "name";

    private ScaleMeCommands() {
    }

    public static void register() {
        LiteralArgumentBuilder<FabricClientCommandSource> preset = literal("preset");
        for (HandPresets handPreset : HandPresets.values()) {
            preset.then(literal(handPreset.id()).executes(context -> applyPreset(context, handPreset)));
        }
        SuggestionProvider<FabricClientCommandSource> ownNames = (context, builder) -> {
            for (UserHandPreset own : UserHandPresets.all()) builder.suggest(own.name);
            return builder.buildFuture();
        };
        preset.then(literal("save").then(argument(NAME, StringArgumentType.greedyString())
                .executes(ScaleMeCommands::savePreset)));
        preset.then(literal("load").then(argument(NAME, StringArgumentType.greedyString()).suggests(ownNames)
                .executes(ScaleMeCommands::loadPreset)));
        preset.then(literal("delete").then(argument(NAME, StringArgumentType.greedyString()).suggests(ownNames)
                .executes(ScaleMeCommands::deletePreset)));
        preset.then(literal("export").executes(ScaleMeCommands::exportPreset));
        preset.then(literal("import").executes(ScaleMeCommands::importPreset));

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

    private static int applyPreset(CommandContext<FabricClientCommandSource> context, HandPreset preset) {
        preset.applyToMain();
        ScaleMeConfig.write(ScaleMe.MOD_ID);
        context.getSource().sendFeedback(Component.translatable("scaleme.preset.applied", preset.label())
                .withStyle(ChatFormatting.GRAY));
        return 1;
    }

    private static int savePreset(CommandContext<FabricClientCommandSource> context) {
        String name = UserHandPreset.cleanName(StringArgumentType.getString(context, NAME));
        if (name.isEmpty()) return 0;
        boolean replaced = UserHandPresets.put(UserHandPreset.of(name, new HandSettings().loadFromConfig()));
        context.getSource().sendFeedback(Component.translatable(replaced ? "scaleme.preset.replaced" : "scaleme.preset.saved", name)
                .withStyle(ChatFormatting.GRAY));
        return 1;
    }

    private static int loadPreset(CommandContext<FabricClientCommandSource> context) {
        UserHandPreset preset = ownPreset(context);
        return preset == null ? 0 : applyPreset(context, preset);
    }

    private static int deletePreset(CommandContext<FabricClientCommandSource> context) {
        UserHandPreset preset = ownPreset(context);
        if (preset == null) return 0;
        UserHandPresets.delete(preset);
        context.getSource().sendFeedback(Component.translatable("scaleme.preset.deleted", preset.name)
                .withStyle(ChatFormatting.GRAY));
        return 1;
    }

    private static UserHandPreset ownPreset(CommandContext<FabricClientCommandSource> context) {
        String name = StringArgumentType.getString(context, NAME);
        UserHandPreset preset = UserHandPresets.find(name);
        if (preset == null) context.getSource().sendError(Component.translatable("scaleme.preset.unknown", name.trim()));
        return preset;
    }

    private static int exportPreset(CommandContext<FabricClientCommandSource> context) {
        Minecraft.getInstance().keyboardHandler.setClipboard(
                HandPresetCode.encode(UserHandPreset.of("", new HandSettings().loadFromConfig())));
        context.getSource().sendFeedback(Component.translatable("scaleme.preset.exported").withStyle(ChatFormatting.GREEN));
        context.getSource().sendFeedback(Component.translatable("scaleme.preset.exported.how").withStyle(ChatFormatting.GRAY));
        return 1;
    }

    private static int importPreset(CommandContext<FabricClientCommandSource> context) {
        UserHandPreset preset;
        try {
            preset = HandPresetCode.decode(Minecraft.getInstance().keyboardHandler.getClipboard());
        } catch (HandPresetCode.InvalidCodeException e) {
            context.getSource().sendError(Component.translatable("scaleme.preset.import_failed", e.message()));
            return 0;
        }
        UserHandPreset kept = UserHandPresets.addShared(preset);
        kept.applyToMain();
        ScaleMeConfig.write(ScaleMe.MOD_ID);
        context.getSource().sendFeedback(Component.translatable("scaleme.preset.imported", kept.name)
                .withStyle(ChatFormatting.GRAY));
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
