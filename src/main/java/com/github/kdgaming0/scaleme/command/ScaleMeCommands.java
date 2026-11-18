package com.github.kdgaming0.scaleme.command;

import com.github.kdgaming0.scaleme.ScaleMe;
import com.github.kdgaming0.scaleme.config.ConfigFiles;
import com.github.kdgaming0.scaleme.config.HandSettings;
import com.github.kdgaming0.scaleme.config.PasteBackup;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.config.ShareCode;
import com.github.kdgaming0.scaleme.config.SharePart;
import com.github.kdgaming0.scaleme.preset.UserHandPreset;
import com.github.kdgaming0.scaleme.preset.UserHandPresets;
import com.github.kdgaming0.scaleme.preset.HandPreset;
import com.github.kdgaming0.scaleme.preset.HandPresets;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import eu.midnightdust.lib.config.MidnightConfig;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;
import java.util.concurrent.CompletableFuture;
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
    private static final String PARTS = "parts";
    private static final String NAME_WORD = "name";
    private static final String UNDO = "undo";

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

        LiteralArgumentBuilder<FabricClientCommandSource> share = literal("share").executes(context -> share(context, ""));
        share.then(argument(PARTS, StringArgumentType.greedyString()).suggests(ScaleMeCommands::suggestParts)
                .executes(context -> share(context, StringArgumentType.getString(context, PARTS))));

        //noinspection unused
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
                literal("scaleme")
                        .executes(ScaleMeCommands::openMenu)
                        .then(literal("help").executes(ScaleMeCommands::help))
                        .then(literal("config").executes(ScaleMeCommands::openConfig))
                        .then(preset)
                        .then(share)
                        .then(literal("paste").executes(ScaleMeCommands::importCode))
                        .then(literal("import").executes(ScaleMeCommands::importCode))
                        .then(literal(UNDO).executes(ScaleMeCommands::undo))
                        //? if >=1.21.9
                        .then(literal("hidehypixelnotice").executes(ScaleMeCommands::hideHypixelNotice))
        ));
    }

    private static int help(CommandContext<FabricClientCommandSource> context) {
        context.getSource().sendFeedback(Component.translatable("scaleme.help.title"));
        for (String line : List.of("menu", "config", "preset", "preset_own", "share", "paste", "undo")) {
            context.getSource().sendFeedback(Component.translatable("scaleme.help." + line).withStyle(ChatFormatting.GRAY));
        }
        return 1;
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

    private static int share(CommandContext<FabricClientCommandSource> context, String input) {
        List<SharePart> parts = new ArrayList<>();
        String name = "";
        String[] words = input.trim().isEmpty() ? new String[0] : input.trim().split("\\s+");
        for (int i = 0; i < words.length; i++) {
            if (words[i].equalsIgnoreCase(NAME_WORD)) {
                name = String.join(" ", Arrays.copyOfRange(words, i + 1, words.length));
                break;
            }
            SharePart part = SharePart.byId(words[i].toLowerCase(Locale.ROOT));
            if (part == null) {
                context.getSource().sendError(Component.translatable("scaleme.share.unknown_part", words[i], partIds()));
                return 0;
            }
            if (!parts.contains(part)) parts.add(part);
        }
        if (parts.isEmpty()) {
            for (SharePart part : SharePart.values()) {
                if (part.currentCount() > 0) parts.add(part);
            }
        }
        parts.removeIf(part -> !part.isTab() && part.currentCount() == 0);
        if (parts.isEmpty()) {
            context.getSource().sendError(Component.translatable("scaleme.share.nothing"));
            return 0;
        }
        Minecraft.getInstance().keyboardHandler.setClipboard(ShareCode.encode(name, parts));
        context.getSource().sendFeedback(Component.translatable("scaleme.share.copied", SharePart.titles(parts))
                .withStyle(ChatFormatting.GREEN));
        context.getSource().sendFeedback(Component.translatable("scaleme.share.copied.how").withStyle(ChatFormatting.GRAY));
        return 1;
    }

    private static CompletableFuture<Suggestions> suggestParts(CommandContext<FabricClientCommandSource> context, SuggestionsBuilder builder) {
        String remaining = builder.getRemaining();
        int start = remaining.lastIndexOf(' ') + 1;
        List<String> typed = Arrays.asList(remaining.substring(0, start).trim().split("\\s+"));
        if (typed.contains(NAME_WORD)) return builder.buildFuture();
        SuggestionsBuilder word = builder.createOffset(builder.getStart() + start);
        String prefix = remaining.substring(start).toLowerCase(Locale.ROOT);
        for (SharePart part : SharePart.values()) {
            if (!typed.contains(part.id) && part.id.startsWith(prefix)) word.suggest(part.id);
        }
        if (start > 0 && NAME_WORD.startsWith(prefix)) word.suggest(NAME_WORD);
        return word.buildFuture();
    }

    private static String partIds() {
        StringJoiner ids = new StringJoiner(", ");
        for (SharePart part : SharePart.values()) ids.add(part.id);
        return ids.toString();
    }

    private static int importCode(CommandContext<FabricClientCommandSource> context) {
        ShareCode.Contents contents;
        try {
            contents = ShareCode.read(Minecraft.getInstance().keyboardHandler.getClipboard());
        } catch (ShareCode.InvalidCodeException e) {
            context.getSource().sendError(Component.translatable("scaleme.share.paste_failed", e.message()));
            return 0;
        }
        PasteBackup backup = new PasteBackup();
        int dropped = 0;
        for (SharePart part : contents.parts()) dropped += ShareCode.apply(contents, part, backup);
        ConfigFiles.saveAll();
        backup.save();
        Component parts = SharePart.titles(contents.parts());
        MutableComponent message = (contents.name().isEmpty() ? Component.translatable("scaleme.share.pasted", parts)
                : Component.translatable("scaleme.share.pasted.named", parts, contents.name())).withStyle(ChatFormatting.GRAY);
        if (dropped > 0) message.append(" ").append(Component.translatable("scaleme.share.dropped", dropped));
        message.append(" ").append(Component.translatable("scaleme.share.undo_link").withStyle(style -> style
                .withColor(ChatFormatting.AQUA)
                // ClickEvent became a set of records in 1.21.5.
                //? if >=1.21.5 {
                .withClickEvent(new ClickEvent.RunCommand("/scaleme " + UNDO))));
                //?} else
                //.withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/scaleme " + UNDO))));
        context.getSource().sendFeedback(message);
        return 1;
    }

    private static int undo(CommandContext<FabricClientCommandSource> context) {
        PasteBackup backup = PasteBackup.load();
        if (backup == null) {
            context.getSource().sendError(Component.translatable("scaleme.share.nothing_to_undo"));
            return 0;
        }
        Component parts = SharePart.titles(backup.parts());
        backup.restoreAll();
        ConfigFiles.saveAll();
        PasteBackup.delete();
        context.getSource().sendFeedback(Component.translatable("scaleme.share.undone", parts).withStyle(ChatFormatting.GRAY));
        return 1;
    }

    //? if >=1.21.9 {
    private static int hideHypixelNotice(CommandContext<FabricClientCommandSource> context) {
        ScaleMeConfig.showHypixelNotice = false;
        ScaleMeConfig.write(ScaleMe.MOD_ID);
        context.getSource().sendFeedback(
                Component.translatable("scaleme.hypixel.hidden").withStyle(ChatFormatting.GRAY));
        return 1;
    }
    //?}
}
