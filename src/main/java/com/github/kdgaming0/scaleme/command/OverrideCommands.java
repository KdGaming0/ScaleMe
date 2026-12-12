package com.github.kdgaming0.scaleme.command;

import com.github.kdgaming0.scaleme.config.SharePart;
import com.github.kdgaming0.scaleme.config.override.HighlightColors;
import com.github.kdgaming0.scaleme.config.override.MobOverride;
import com.github.kdgaming0.scaleme.config.override.OverrideEntry;
import com.github.kdgaming0.scaleme.config.override.OverrideList;
import com.github.kdgaming0.scaleme.config.override.OverrideLists;
import com.github.kdgaming0.scaleme.config.override.PlayerOverride;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;
import java.util.concurrent.CompletableFuture;

import static com.github.kdgaming0.scaleme.command.ScaleMeCommands.argument;
import static com.github.kdgaming0.scaleme.command.ScaleMeCommands.error;
import static com.github.kdgaming0.scaleme.command.ScaleMeCommands.feedback;
import static com.github.kdgaming0.scaleme.command.ScaleMeCommands.literal;

/**
 * /scaleme override <items|entities|players> list|toggle|clear: the override lists without the live menu, which
 * 1.20.1 and 1.21.1 don't have.
 */
final class OverrideCommands {
    private static final String KEY = "scaleme.override_command.";
    private static final String NAME = "name";
    private static final String VALUE = "value";
    private static final long CONFIRM_MILLIS = 10_000L;

    private static OverrideList<?, ?> pendingClear;
    private static long pendingClearUntil;

    private OverrideCommands() {
    }

    static LiteralArgumentBuilder<Object> build() {
        LiteralArgumentBuilder<Object> override = literal("override");
        for (OverrideList<?, ?> kind : OverrideLists.ALL) override.then(kind(kind));
        return override;
    }

    private static <T extends OverrideList.Listed<E>, E extends OverrideEntry> LiteralArgumentBuilder<Object> kind(
            OverrideList<T, E> kind) {
        LiteralArgumentBuilder<Object> node = literal(SharePart.of(kind).id)
                .then(literal("list").executes(context -> list(context, kind)))
                .then(literal("toggle").then(argument(NAME, StringArgumentType.greedyString())
                        .suggests(ScaleMeCommands.suggest((context, builder) -> suggestNames(kind, builder, false)))
                        .executes(context -> toggle(context, kind))))
                .then(literal("clear").executes(context -> clear(context, kind)));
        if (kind == OverrideLists.MOBS || kind == OverrideLists.PLAYERS) {
            node.then(literal("highlight").then(argument(NAME, StringArgumentType.string())
                    .suggests(ScaleMeCommands.suggest((context, builder) -> suggestNames(kind, builder, true)))
                    .executes(context -> highlight(context, kind, null))
                    .then(argument(VALUE, StringArgumentType.word())
                            .suggests(ScaleMeCommands.suggest((context, builder) -> suggestValues(builder, "on", "off", "#55FF55", "#55FFFF", "#FFFF55", "#FF5555")))
                            .executes(context -> highlight(context, kind, StringArgumentType.getString(context, VALUE))))));
            node.then(literal("throughwalls").then(argument(NAME, StringArgumentType.string())
                    .suggests(ScaleMeCommands.suggest((context, builder) -> suggestNames(kind, builder, true)))
                    .executes(context -> throughWalls(context, kind, null))
                    .then(argument(VALUE, StringArgumentType.word())
                            .suggests(ScaleMeCommands.suggest((context, builder) -> suggestValues(builder, "on", "off")))
                            .executes(context -> throughWalls(context, kind, StringArgumentType.getString(context, VALUE))))));
        }
        return node;
    }

    private static <T extends OverrideList.Listed<E>, E extends OverrideEntry> CompletableFuture<Suggestions> suggestNames(
            OverrideList<T, E> kind, SuggestionsBuilder builder, boolean quoteSpaces) {
        String typed = builder.getRemaining().toLowerCase(Locale.ROOT);
        for (T override : kind.all()) {
            String name = override.name();
            if (name.isBlank()) continue;
            String suggestion = quoteSpaces && name.indexOf(' ') >= 0 ? "\"" + name + "\"" : name;
            if (name.toLowerCase(Locale.ROOT).startsWith(typed) || suggestion.toLowerCase(Locale.ROOT).startsWith(typed))
                builder.suggest(suggestion);
        }
        return builder.buildFuture();
    }

    private static CompletableFuture<Suggestions> suggestValues(SuggestionsBuilder builder, String... options) {
        String typed = builder.getRemaining().toLowerCase(Locale.ROOT);
        for (String option : options) {
            if (option.toLowerCase(Locale.ROOT).startsWith(typed)) builder.suggest(option);
        }
        return builder.buildFuture();
    }

    private static <T extends OverrideList.Listed<E>, E extends OverrideEntry> int list(
            CommandContext<Object> context, OverrideList<T, E> kind) {
        List<T> overrides = kind.all();
        Component title = SharePart.of(kind).title();
        if (overrides.isEmpty()) {
            feedback(Component.translatable(KEY + "empty", title).withStyle(ChatFormatting.GRAY));
            return 1;
        }
        feedback(Component.translatable(KEY + "list", title));
        for (int i = 0; i < overrides.size(); i++) {
            T override = overrides.get(i);
            MutableComponent line = Component.literal((i + 1) + ". ").withStyle(ChatFormatting.GRAY)
                    .append(displayName(override).copy().withStyle(ChatFormatting.WHITE))
                    .append(" ")
                    .append(state(override.enabled()))
                    .append(Component.literal(" " + entries(override)).withStyle(ChatFormatting.GRAY));
            feedback(line);
        }
        return 1;
    }

    private static <T extends OverrideList.Listed<E>, E extends OverrideEntry> int toggle(
            CommandContext<Object> context, OverrideList<T, E> kind) {
        String typed = StringArgumentType.getString(context, NAME).trim();
        T override = find(kind.all(), typed);
        if (override == null) {
            error(Component.translatable(KEY + "unknown", typed, SharePart.of(kind).title()));
            return 0;
        }
        override.setEnabled(!override.enabled());
        kind.changed();
        kind.save();
        feedback(Component.translatable(KEY + "toggled", displayName(override), state(override.enabled()))
                .withStyle(ChatFormatting.GRAY));
        return 1;
    }

    private static <T extends OverrideList.Listed<E>, E extends OverrideEntry> int highlight(
            CommandContext<Object> context, OverrideList<T, E> kind, String value) {
        String typed = StringArgumentType.getString(context, NAME).trim();
        T override = find(kind.all(), typed);
        if (override == null) {
            error(Component.translatable(KEY + "unknown", typed, SharePart.of(kind).title()));
            return 0;
        }
        boolean enabled;
        String color;
        if (value == null) {
            enabled = !isHighlightEnabled(override);
            color = highlightColor(override);
        } else if ("on".equalsIgnoreCase(value)) {
            enabled = true;
            color = highlightColor(override);
        } else if ("off".equalsIgnoreCase(value)) {
            enabled = false;
            color = highlightColor(override);
        } else if (HighlightColors.isValid(value)) {
            enabled = true;
            color = HighlightColors.normalize(value);
        } else {
            error(Component.translatable(KEY + "highlight_invalid", value));
            return 0;
        }
        setHighlight(override, enabled, color);
        kind.changed();
        kind.save();
        if (enabled) {
            Component colorText = Component.literal(color).withStyle(style -> style.withColor(HighlightColors.argb(color) & 0xFFFFFF));
            feedback(Component.translatable(KEY + "highlight", displayName(override), state(true), colorText)
                    .withStyle(ChatFormatting.GRAY));
        } else {
            feedback(Component.translatable(KEY + "highlight_off", displayName(override), state(false))
                    .withStyle(ChatFormatting.GRAY));
        }
        return 1;
    }

    private static <T extends OverrideList.Listed<E>, E extends OverrideEntry> int throughWalls(
            CommandContext<Object> context, OverrideList<T, E> kind, String value) {
        String typed = StringArgumentType.getString(context, NAME).trim();
        T override = find(kind.all(), typed);
        if (override == null) {
            error(Component.translatable(KEY + "unknown", typed, SharePart.of(kind).title()));
            return 0;
        }
        boolean enabled;
        if (value == null) {
            enabled = !isThroughWalls(override);
        } else if ("on".equalsIgnoreCase(value)) {
            enabled = true;
        } else if ("off".equalsIgnoreCase(value)) {
            enabled = false;
        } else {
            error(Component.translatable(KEY + "through_walls_invalid", value));
            return 0;
        }
        setThroughWalls(override, enabled);
        kind.changed();
        kind.save();
        feedback(Component.translatable(KEY + "through_walls", displayName(override), state(enabled))
                .withStyle(ChatFormatting.GRAY));
        return 1;
    }

    private static boolean isHighlightEnabled(OverrideList.Listed<?> override) {
        if (override instanceof MobOverride mob) return mob.highlight;
        return override instanceof PlayerOverride player && player.highlight;
    }

    private static String highlightColor(OverrideList.Listed<?> override) {
        if (override instanceof MobOverride mob) return mob.highlightColor;
        if (override instanceof PlayerOverride player) return player.highlightColor;
        return HighlightColors.DEFAULT;
    }

    private static void setHighlight(OverrideList.Listed<?> override, boolean enabled, String color) {
        if (override instanceof MobOverride mob) {
            mob.highlight = enabled;
            mob.highlightColor = color;
        } else if (override instanceof PlayerOverride player) {
            player.highlight = enabled;
            player.highlightColor = color;
        }
    }

    private static boolean isThroughWalls(OverrideList.Listed<?> override) {
        if (override instanceof MobOverride mob) return mob.highlightThroughWalls;
        return override instanceof PlayerOverride player && player.highlightThroughWalls;
    }

    private static void setThroughWalls(OverrideList.Listed<?> override, boolean enabled) {
        if (override instanceof MobOverride mob) mob.highlightThroughWalls = enabled;
        else if (override instanceof PlayerOverride player) player.highlightThroughWalls = enabled;
    }

    // An exact name first, ignoring case, then a number from the list.
    private static <T extends OverrideList.Listed<?>> T find(List<T> overrides, String typed) {
        for (T override : overrides) {
            if (override.name().equalsIgnoreCase(typed)) return override;
        }
        try {
            int index = Integer.parseInt(typed) - 1;
            return index >= 0 && index < overrides.size() ? overrides.get(index) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static <T extends OverrideList.Listed<E>, E extends OverrideEntry> int clear(
            CommandContext<Object> context, OverrideList<T, E> kind) {
        Component title = SharePart.of(kind).title();
        int count = kind.all().size();
        if (count == 0) {
            feedback(Component.translatable(KEY + "empty", title).withStyle(ChatFormatting.GRAY));
            return 1;
        }
        long now = System.currentTimeMillis();
        if (pendingClear != kind || now > pendingClearUntil) {
            pendingClear = kind;
            pendingClearUntil = now + CONFIRM_MILLIS;
            feedback(Component.translatable(KEY + "clear.confirm", count, title).withStyle(ChatFormatting.YELLOW));
            return 1;
        }
        pendingClear = null;
        kind.all().clear();
        kind.changed();
        kind.save();
        feedback(Component.translatable(KEY + "cleared", count, title).withStyle(ChatFormatting.GRAY));
        return 1;
    }

    private static Component displayName(OverrideList.Listed<?> override) {
        return override.name().isBlank() ? Component.translatable(KEY + "unnamed") : Component.literal(override.name());
    }

    private static Component state(boolean enabled) {
        return Component.translatable(KEY + (enabled ? "on" : "off"))
                .withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.RED);
    }

    private static String entries(OverrideList.Listed<? extends OverrideEntry> override) {
        if (override.entries().isEmpty()) return "-";
        StringJoiner text = new StringJoiner(", ");
        for (OverrideEntry entry : override.entries()) {
            // An entry without text, such as My Party, is listed by its kind.
            String plain = entry.value.isEmpty() ? entry.kind().name().toLowerCase(Locale.ROOT) : entry.value;
            text.add(entry.regex ? "/" + entry.value + "/" : entry.isName() ? "\"" + entry.value + "\"" : plain);
        }
        return text.toString();
    }
}
