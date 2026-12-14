package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.ScaleMe;
import com.github.kdgaming0.scaleme.ScaleMeKeys;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import eu.midnightdust.lib.config.MidnightConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;

/**
 * The chat message that tells a new player how to open the settings menu, or someone updating from 3.x
 * what changed.
 *
 * <p>It is posted once per connection, after the player has spent {@link #CALM_TICKS} in the world with no
 * screen open, so it lands after a server's join messages instead of between them. It counts as read once
 * the settings menu opens, by any route; until then it comes back on each join, at most {@link #MAX_SHOWS} times.
 */
public final class WelcomeNotice {
    private static final int CALM_TICKS = 100;
    private static final int MAX_SHOWS = 3;
    private static final String COMMAND = "/scaleme";

    private static int calmTicks;
    private static boolean postedThisConnection;

    private WelcomeNotice() {
    }

    public static void onDisconnect() {
        calmTicks = 0;
        postedThisConnection = false;
    }

    public static void menuOpened() {
        if (ScaleMeConfig.showUpdateNotice || ScaleMeConfig.showWelcomeNotice) {
            ScaleMeConfig.showUpdateNotice = false;
            ScaleMeConfig.showWelcomeNotice = false;
            MidnightConfig.write(ScaleMe.MOD_ID);
        }
    }

    public static void tick(Minecraft client) {
        String key = activeKey();
        if (key == null || postedThisConnection) return;
        if (client.player == null || Screens.anyOpen()) {
            calmTicks = 0;
            return;
        }
        if (++calmTicks < CALM_TICKS) return;

        postedThisConnection = true;
        Screens.chat(message(key));
        if (++ScaleMeConfig.noticeShown >= MAX_SHOWS) {
            ScaleMeConfig.showUpdateNotice = false;
            ScaleMeConfig.showWelcomeNotice = false;
        }
        MidnightConfig.write(ScaleMe.MOD_ID);
    }

    private static String activeKey() {
        if (ScaleMeConfig.showUpdateNotice) return "scaleme.update";
        if (ScaleMeConfig.showWelcomeNotice) return "scaleme.welcome";
        return null;
    }

    private static Component message(String key) {
        String textKey = key + ".text";
        // Versions before 1.21.10 only have the classic MidnightLib menu.
        //? if <1.21.10
        //textKey += ".classic";

        Component hover = Component.translatable("scaleme.notice.open")
                .append("\n")
                .append(Component.literal(COMMAND).withStyle(ChatFormatting.GRAY));

        Component button = Component.literal("[")
                .append(Component.translatable("scaleme.notice.button"))
                .append("]")
                .withStyle(style -> {
                    style = Screens.runCommand(style
                            .withColor(ChatFormatting.GREEN)
                            .withBold(true), COMMAND);
                    // HoverEvent became a set of records in 1.21.5.
                    //? if >=1.21.5 {
                    return style.withHoverEvent(new HoverEvent.ShowText(hover));
                    //?} else {
                    /*return style.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, hover));
                    *///?}
                });

        Component shortcut = ScaleMeKeys.openMenuShortcut();
        Component hint = shortcut != null
                ? Component.translatable("scaleme.notice.press", shortcut.copy().withStyle(ChatFormatting.YELLOW))
                : Component.translatable("scaleme.notice.type", Component.literal(COMMAND).withStyle(ChatFormatting.YELLOW));

        return Component.empty()
                .append(divider())
                .append("\n")
                .append(Component.translatable(key + ".title").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD))
                .append("\n")
                .append(Component.translatable(textKey).withStyle(ChatFormatting.GRAY))
                .append("\n\n")
                .append(button)
                .append("  ")
                .append(hint.copy().withStyle(ChatFormatting.GRAY))
                .append("\n")
                .append(divider());
    }

    private static Component divider() {
        return Component.literal(" ".repeat(60))
                .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.STRIKETHROUGH);
    }
}
