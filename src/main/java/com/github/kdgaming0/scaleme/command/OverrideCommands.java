package com.github.kdgaming0.scaleme.command;

import com.github.kdgaming0.scaleme.config.OverrideEntry;
import com.github.kdgaming0.scaleme.config.OverrideList;
import com.github.kdgaming0.scaleme.config.OverrideLists;
import com.github.kdgaming0.scaleme.config.SharePart;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;

//? if >=26.1 {
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;
//?} else {
/*import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;
*///?}

/**
 * /scaleme override <items|entities|players> list|toggle|clear: the override lists without the live menu, which
 * 1.20.1 and 1.21.1 don't have. Kinds are named by their share part ids.
 */
final class OverrideCommands {
    private static final String KEY = "scaleme.override_command.";
    private static final String NAME = "name";
    private static final long CONFIRM_MILLIS = 10_000L;

    private static OverrideLists.Kind<?, ?> pendingClear;
    private static long pendingClearUntil;

    private OverrideCommands() {
    }

    static LiteralArgumentBuilder<FabricClientCommandSource> build() {
        LiteralArgumentBuilder<FabricClientCommandSource> override = literal("override");
        for (OverrideLists.Kind<?, ?> kind : OverrideLists.ALL) override.then(kind(kind));
        return override;
    }

    private static <T extends OverrideList.Listed<E>, E extends OverrideEntry> LiteralArgumentBuilder<FabricClientCommandSource> kind(
            OverrideLists.Kind<T, E> kind) {
        return literal(SharePart.of(kind).id)
                .then(literal("list").executes(context -> list(context, kind)))
                .then(literal("toggle").then(argument(NAME, StringArgumentType.greedyString())
                        .suggests((context, builder) -> {
                            String typed = builder.getRemaining().toLowerCase(Locale.ROOT);
                            for (T override : kind.list().all()) {
                                if (!override.name().isBlank() && override.name().toLowerCase(Locale.ROOT).startsWith(typed))
                                    builder.suggest(override.name());
                            }
                            return builder.buildFuture();
                        })
                        .executes(context -> toggle(context, kind))))
                .then(literal("clear").executes(context -> clear(context, kind)));
    }

    private static <T extends OverrideList.Listed<E>, E extends OverrideEntry> int list(
            CommandContext<FabricClientCommandSource> context, OverrideLists.Kind<T, E> kind) {
        List<T> overrides = kind.list().all();
        Component title = SharePart.of(kind).title();
        if (overrides.isEmpty()) {
            context.getSource().sendFeedback(Component.translatable(KEY + "empty", title).withStyle(ChatFormatting.GRAY));
            return 1;
        }
        context.getSource().sendFeedback(Component.translatable(KEY + "list", title));
        for (int i = 0; i < overrides.size(); i++) {
            T override = overrides.get(i);
            MutableComponent line = Component.literal((i + 1) + ". ").withStyle(ChatFormatting.GRAY)
                    .append(displayName(override).copy().withStyle(ChatFormatting.WHITE))
                    .append(" ")
                    .append(state(override.enabled()))
                    .append(Component.literal(" " + entries(override)).withStyle(ChatFormatting.GRAY));
            context.getSource().sendFeedback(line);
        }
        return 1;
    }

    private static <T extends OverrideList.Listed<E>, E extends OverrideEntry> int toggle(
            CommandContext<FabricClientCommandSource> context, OverrideLists.Kind<T, E> kind) {
        String typed = StringArgumentType.getString(context, NAME).trim();
        T override = find(kind.list().all(), typed);
        if (override == null) {
            context.getSource().sendError(Component.translatable(KEY + "unknown", typed, SharePart.of(kind).title()));
            return 0;
        }
        override.setEnabled(!override.enabled());
        kind.list().changed();
        kind.list().save();
        context.getSource().sendFeedback(Component.translatable(KEY + "toggled", displayName(override), state(override.enabled()))
                .withStyle(ChatFormatting.GRAY));
        return 1;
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
            CommandContext<FabricClientCommandSource> context, OverrideLists.Kind<T, E> kind) {
        Component title = SharePart.of(kind).title();
        int count = kind.list().all().size();
        if (count == 0) {
            context.getSource().sendFeedback(Component.translatable(KEY + "empty", title).withStyle(ChatFormatting.GRAY));
            return 1;
        }
        long now = System.currentTimeMillis();
        if (pendingClear != kind || now > pendingClearUntil) {
            pendingClear = kind;
            pendingClearUntil = now + CONFIRM_MILLIS;
            context.getSource().sendFeedback(Component.translatable(KEY + "clear.confirm", count, title).withStyle(ChatFormatting.YELLOW));
            return 1;
        }
        pendingClear = null;
        kind.list().all().clear();
        kind.list().changed();
        kind.list().save();
        context.getSource().sendFeedback(Component.translatable(KEY + "cleared", count, title).withStyle(ChatFormatting.GRAY));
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
            text.add(entry.regex ? "/" + entry.value + "/" : entry.isName() ? "\"" + entry.value + "\"" : entry.value);
        }
        return text.toString();
    }
}
