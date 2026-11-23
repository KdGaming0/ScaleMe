package com.github.kdgaming0.scaleme.gui.component.preview;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.config.override.ItemOverride;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.gui.settings.PreviewTarget;
import com.github.kdgaming0.scaleme.util.HandOverrides;
import com.github.kdgaming0.scaleme.preview.PreviewHeldItem;
import com.github.kdgaming0.scaleme.preview.MenuPreview;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public final class HandPreview {
    private static final int SWING_INTERVAL_TICKS = 45;

    private int ticks;
    private boolean offHandNext;

    private static @Nullable LocalPlayer player() {
        return Minecraft.getInstance().player;
    }

    public void tick(PreviewTarget target) {
        if (++ticks % SWING_INTERVAL_TICKS != 0) return;

        swing(switch (target) {
            case OFF_HAND -> InteractionHand.OFF_HAND;
            case BOTH_HANDS -> nextAlternatingHand();
            default -> InteractionHand.MAIN_HAND;
        });
    }

    private InteractionHand nextAlternatingHand() {
        offHandNext = !offHandNext;
        return offHandNext ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
    }

    public static void swing(InteractionHand hand) {
        LocalPlayer player = player();
        if (player == null) return;
        ItemStack item = hand == InteractionHand.MAIN_HAND ? shownItem() : shownOffHandItem();
        //? if >=26.3 {
        player.swing(hand, item.getAttackAnimation(), false);
        //?} else
        //player.swing(hand, false);
    }

    public static ItemStack shownItem() {
        LocalPlayer player = player();
        return player == null ? ItemStack.EMPTY : PreviewHeldItem.mainHand(player, player.getMainHandItem());
    }

    public static ItemStack shownOffHandItem() {
        LocalPlayer player = player();
        return player == null ? ItemStack.EMPTY : PreviewHeldItem.offHand(player, player.getOffhandItem());
    }

    public static @Nullable Component hint(PreviewTarget target) {
        LocalPlayer player = player();
        if (player == null) return null;
        if (!ScaleMeConfig.customHandEnabled) return hint("custom_hand_off");
        ItemOverride edited = MenuPreview.edited();
        if (edited != null && !edited.enabled) return hint("override_off");
        ItemStack main = shownItem();
        boolean mainEmpty = main.isEmpty();
        if (edited != null && !mainEmpty && !HandOverrides.matches(edited, main) && !HandOverrides.matches(edited, shownOffHandItem()))
            return hint("override_no_match");

        return switch (target) {
            case OFF_HAND -> shownOffHandItem().isEmpty() ? hint("off_hand_empty") : null;
            case MAIN_HAND -> mainEmpty ? hint("main_hand_empty") : null;
            case EMPTY_HAND -> mainEmpty ? null : hint("main_hand_full");
            default -> null;
        };
    }

    private static final Map<String, Component> HINTS = new HashMap<>();

    private static Component hint(String key) {
        return HINTS.computeIfAbsent(key, k -> Component.translatable("scaleme.screen.hint." + k));
    }
}
//?}
