package com.github.kdgaming0.scaleme.command;

import com.github.kdgaming0.scaleme.ScaleMe;
import com.github.kdgaming0.scaleme.config.*;
import com.github.kdgaming0.scaleme.preset.HandPreset;
import com.github.kdgaming0.scaleme.preset.HandPresets;
import com.github.kdgaming0.scaleme.preset.UserHandPreset;
import com.github.kdgaming0.scaleme.preset.UserHandPresets;
import com.github.kdgaming0.scaleme.util.Screens;
import com.github.kdgaming0.scaleme.util.WelcomeNotice;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
//? if >=26.4 {
import net.minecraft.commands.suggestions.ServerOnlyCustomSuggestion;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.server.MinecraftServer;
//?}
import eu.midnightdust.lib.config.MidnightConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

//? if >=1.21.10
import com.github.kdgaming0.scaleme.gui.ScaleMeScreen;

// The client commands. They never read the command source, so one tree serves every loader: it is built for Object
// and handed to each loader's dispatcher.
public final class ScaleMeCommands {
    public static final String HIDE_HYPIXEL_NOTICE = "/scaleme hidehypixelnotice";
    private static final String NAME = "name";
    private static final String PARTS = "parts";
    private static final String NAME_WORD = "name";
    private static final String UNDO = "undo";

    private ScaleMeCommands() {
    }

    @SuppressWarnings("unchecked")
    public static <S> LiteralArgumentBuilder<S> build() {
        LiteralArgumentBuilder<Object> preset = literal("preset");
        for (HandPresets handPreset : HandPresets.values()) {
            preset.then(literal(handPreset.id()).executes(context -> applyPreset(context, handPreset)));
        }
        SuggestionProvider<Object> ownNames = suggest((context, builder) -> {
            for (UserHandPreset own : UserHandPresets.all()) builder.suggest(own.name);
            return builder.buildFuture();
        });
        preset.then(literal("save").then(argument(NAME, StringArgumentType.greedyString())
                .executes(ScaleMeCommands::savePreset)));
        preset.then(literal("load").then(argument(NAME, StringArgumentType.greedyString()).suggests(ownNames)
                .executes(ScaleMeCommands::loadPreset)));
        preset.then(literal("delete").then(argument(NAME, StringArgumentType.greedyString()).suggests(ownNames)
                .executes(ScaleMeCommands::deletePreset)));

        LiteralArgumentBuilder<Object> share = literal("share").executes(context -> share(context, ""));
        share.then(argument(PARTS, StringArgumentType.greedyString()).suggests(suggest(ScaleMeCommands::suggestParts))
                .executes(context -> share(context, StringArgumentType.getString(context, PARTS))));

        LiteralArgumentBuilder<Object> root = literal("scaleme")
                .executes(ScaleMeCommands::openMenu)
                .then(literal("help").executes(ScaleMeCommands::help))
                .then(literal("config").executes(ScaleMeCommands::openConfig))
                .then(preset)
                .then(share)
                .then(literal("paste").executes(ScaleMeCommands::importCode))
                .then(literal("import").executes(ScaleMeCommands::importCode))
                .then(literal(UNDO).executes(ScaleMeCommands::undo))
                .then(OverrideCommands.build());
        //? if >=1.21.9
        root.then(literal("hidehypixelnotice").executes(ScaleMeCommands::hideHypixelNotice));
        return (LiteralArgumentBuilder<S>) (LiteralArgumentBuilder<?>) root;
    }

    static LiteralArgumentBuilder<Object> literal(String name) {
        return LiteralArgumentBuilder.literal(name);
    }

    static <T> RequiredArgumentBuilder<Object, T> argument(String name, ArgumentType<T> type) {
        return RequiredArgumentBuilder.argument(name, type);
    }

    // 26.4 wraps custom SuggestionProviders in CustomSuggestion so NeoForge's ClientCommandHandler can merge them.
    @SuppressWarnings("unchecked")
    static SuggestionProvider<Object> suggest(SuggestionProvider<Object> provider) {
        //? if >=26.4 {
        return new ServerOnlyCustomSuggestion() {
            @Override
            public CompletableFuture<Suggestions> generate(CommandContext<? extends SuggestionContext> context,
                                                           SuggestionsBuilder builder) throws CommandSyntaxException {
                return provider.getSuggestions((CommandContext<Object>) (CommandContext<?>) context, builder);
            }

            @Override
            public CompletableFuture<Suggestions> generate(MinecraftServer server,
                                                           CommandContext<? extends SuggestionContext> context,
                                                           SuggestionsBuilder builder) throws CommandSyntaxException {
                return generate(context, builder);
            }
        }.toBrigadier();
        //?} else {
        /*return provider;
        *///?}
    }

    static void feedback(Component message) {
        Screens.chat(message);
    }

    static void error(Component message) {
        feedback(Component.empty().append(message).withStyle(ChatFormatting.RED));
    }

    private static int help(CommandContext<Object> context) {
        feedback(Component.translatable("scaleme.help.title"));
        for (String line : List.of("menu", "config", "preset", "preset_own", "share", "paste", "undo", "override")) {
            feedback(Component.translatable("scaleme.help." + line).withStyle(ChatFormatting.GRAY));
        }
        return 1;
    }

    // Version 1.20.1 and 1.21.1 don't have the custom screen.
    private static int openMenu(CommandContext<Object> context) {
        //? if >=1.21.10 {
        return openScreen(ScaleMeScreen::new);
        //?} else
        //return openConfig(context);
    }

    private static int openConfig(CommandContext<Object> context) {
        WelcomeNotice.menuOpened();
        return openScreen(() -> MidnightConfig.getScreen(null, ScaleMe.MOD_ID));
    }

    private static int openScreen(Supplier<Screen> screenFactory) {
        Minecraft client = Minecraft.getInstance();
        Runnable open = () -> Screens.open(screenFactory.get());
        //? if >=1.21.9 {
        client.schedule(open);
        //?} else
        //client.tell(open);
        return 1;
    }

    private static int applyPreset(CommandContext<Object> context, HandPreset preset) {
        preset.applyToMain();
        ScaleMeConfig.write(ScaleMe.MOD_ID);
        feedback(Component.translatable("scaleme.preset.applied", preset.label())
                .withStyle(ChatFormatting.GRAY));
        return 1;
    }

    private static int savePreset(CommandContext<Object> context) {
        String name = UserHandPreset.cleanName(StringArgumentType.getString(context, NAME));
        if (name.isEmpty()) return 0;
        boolean replaced = UserHandPresets.put(UserHandPreset.of(name, new HandSettings().loadFromConfig()));
        feedback(Component.translatable(replaced ? "scaleme.preset.replaced" : "scaleme.preset.saved", name)
                .withStyle(ChatFormatting.GRAY));
        return 1;
    }

    private static int loadPreset(CommandContext<Object> context) {
        UserHandPreset preset = ownPreset(context);
        return preset == null ? 0 : applyPreset(context, preset);
    }

    private static int deletePreset(CommandContext<Object> context) {
        UserHandPreset preset = ownPreset(context);
        if (preset == null) return 0;
        UserHandPresets.delete(preset);
        feedback(Component.translatable("scaleme.preset.deleted", preset.name)
                .withStyle(ChatFormatting.GRAY));
        return 1;
    }

    private static UserHandPreset ownPreset(CommandContext<Object> context) {
        String name = StringArgumentType.getString(context, NAME);
        UserHandPreset preset = UserHandPresets.find(name);
        if (preset == null)
            error(Component.translatable("scaleme.preset.unknown", name.trim()));
        return preset;
    }

    private static int share(CommandContext<Object> context, String input) {
        Set<SharePart> parts = EnumSet.noneOf(SharePart.class);
        String name = "";
        String[] words = input.trim().isEmpty() ? new String[0] : input.trim().split("\\s+");
        for (int i = 0; i < words.length; i++) {
            if (words[i].equalsIgnoreCase(NAME_WORD)) {
                name = String.join(" ", Arrays.copyOfRange(words, i + 1, words.length));
                break;
            }
            SharePart part = SharePart.byId(words[i].toLowerCase(Locale.ROOT));
            if (part == null) {
                error(Component.translatable("scaleme.share.unknown_part", words[i], partIds()));
                return 0;
            }
            parts.add(part);
        }
        parts = SharePart.withContent(parts.isEmpty() ? SharePart.defaultSelection() : parts);
        if (parts.isEmpty()) {
            error(Component.translatable("scaleme.share.nothing"));
            return 0;
        }
        Minecraft.getInstance().keyboardHandler.setClipboard(ShareCode.encode(name, parts));
        feedback(Component.translatable("scaleme.share.copied", SharePart.titles(parts))
                .withStyle(ChatFormatting.GREEN));
        feedback(Component.translatable("scaleme.share.copied.how").withStyle(ChatFormatting.GRAY));
        return 1;
    }

    private static CompletableFuture<Suggestions> suggestParts(CommandContext<Object> context, SuggestionsBuilder builder) {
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

    private static int importCode(CommandContext<Object> context) {
        ShareCode.Contents contents;
        try {
            contents = ShareCode.read(Minecraft.getInstance().keyboardHandler.getClipboard());
        } catch (ShareCode.InvalidCodeException e) {
            error(Component.translatable("scaleme.share.paste_failed", e.message()));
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
        message.append(" ").append(Component.translatable("scaleme.share.undo_link").withStyle(style ->
                Screens.runCommand(style.withColor(ChatFormatting.AQUA), "/scaleme " + UNDO)));
        feedback(message);
        return 1;
    }

    private static int undo(CommandContext<Object> context) {
        PasteBackup backup = PasteBackup.load();
        if (backup == null) {
            error(Component.translatable("scaleme.share.nothing_to_undo"));
            return 0;
        }
        Component parts = SharePart.titles(backup.parts());
        backup.restoreAll();
        ConfigFiles.saveAll();
        PasteBackup.delete();
        feedback(Component.translatable("scaleme.share.undone", parts).withStyle(ChatFormatting.GRAY));
        return 1;
    }

    //? if >=1.21.9 {
    private static int hideHypixelNotice(CommandContext<Object> context) {
        ScaleMeConfig.showHypixelNotice = false;
        ScaleMeConfig.write(ScaleMe.MOD_ID);
        feedback(
                Component.translatable("scaleme.hypixel.hidden").withStyle(ChatFormatting.GRAY));
        return 1;
    }
    //?}
}
