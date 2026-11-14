package com.github.kdgaming0.scaleme.gui.component.overrides;

//? if >=1.21.10 {
import com.daqem.uilib.api.widget.IWidget;
import com.daqem.uilib.gui.component.EmptyComponent;
import com.daqem.uilib.gui.widget.ButtonWidget;
import com.github.kdgaming0.scaleme.config.HandPresetCode;
import com.github.kdgaming0.scaleme.config.OverrideCode;
import com.github.kdgaming0.scaleme.config.OverrideEntry;
import com.github.kdgaming0.scaleme.config.OverrideList;
import com.github.kdgaming0.scaleme.config.OverrideVisibility;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.gui.ScaleMeState;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import com.github.kdgaming0.scaleme.gui.component.settings.SettingsList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * What the Overrides page's list and an override's own page both build their rows from.
 */
final class Rows {
    static final String KEY = "scaleme.screen.override.";

    private Rows() {
    }

    static EmptyComponent row(int rowWidth) {
        return new EmptyComponent(0, 0, rowWidth, ScaleMeStyle.ROW_HEIGHT);
    }

    static void add(EmptyComponent row, AbstractWidget widget, int x, boolean active) {
        widget.setX(x);
        widget.setY(0);
        widget.active = active;
        // Everything here is greyed out while Custom Hand is off, so the greyed widgets say why.
        if (!active && !ScaleMeConfig.customHandEnabled) widget.setTooltip(Tooltip.create(text("custom_hand_off")));
        // UI Lib's AbstractWidgetMixin makes every vanilla widget an IWidget at runtime.
        row.addWidget((IWidget) widget);
    }

    static ButtonWidget button(Component label, int width, String tooltipKey, Runnable onPress) {
        ButtonWidget button = new ButtonWidget(0, 0, width, ScaleMeStyle.ROW_HEIGHT, label, pressed -> onPress.run());
        button.setTooltip(Tooltip.create(text(tooltipKey)));
        return button;
    }

    static <T extends OverrideList.Listed<E>, E extends OverrideEntry> void addCodeRow(SettingsList list, int rowWidth,
            OverrideCode.Kind<T, E> kind, Runnable refresh, boolean enabled) {
        int width = (rowWidth - ScaleMeStyle.GAP) / 2;
        List<T> all = kind.list().all();
        EmptyComponent row = row(rowWidth);
        add(row, button(text("code.copy_all"), width, "code.copy_all.tooltip", () -> {
            copy(kind, all, all.size());
            refresh.run();
        }), 0, enabled && !all.isEmpty());
        add(row, button(text("code.paste"), rowWidth - width - ScaleMeStyle.GAP, "code.paste.tooltip", () -> {
            paste(kind);
            refresh.run();
        }), width + ScaleMeStyle.GAP, enabled);
        list.addComponent(row);
    }

    static <T extends OverrideList.Listed<E>, E extends OverrideEntry> ButtonWidget copyOneButton(int width,
            OverrideCode.Kind<T, E> kind, T override, Runnable refresh) {
        return button(text("code.copy_one"), width, "code.copy_one.tooltip", () -> {
            copy(kind, List.of(override), 1);
            refresh.run();
        });
    }

    private static <T extends OverrideList.Listed<E>, E extends OverrideEntry> void copy(OverrideCode.Kind<T, E> kind, List<T> overrides, int count) {
        Minecraft.getInstance().keyboardHandler.setClipboard(OverrideCode.encode(kind, overrides));
        ScaleMeState.session().notice = Component.translatable(KEY + "code.copied", count);
    }

    private static <T extends OverrideList.Listed<E>, E extends OverrideEntry> void paste(OverrideCode.Kind<T, E> kind) {
        try {
            List<T> added = OverrideCode.decode(kind, Minecraft.getInstance().keyboardHandler.getClipboard());
            int dropped = kind.list().addAll(added);
            ScaleMeState.session().notice = dropped == 0 ? Component.translatable(KEY + "code.pasted", added.size())
                    : Component.translatable(KEY + "code.pasted.dropped", added.size(), dropped);
        } catch (HandPresetCode.InvalidCodeException e) {
            ScaleMeState.session().notice = Component.translatable(KEY + "code.paste_failed", e.message());
        }
    }

    static ButtonWidget visibilityButton(int width, Supplier<OverrideVisibility> value, Consumer<OverrideVisibility> set,
                                         boolean alwaysShow, Runnable changed) {
        OverrideVisibility current = value.get();
        Component label = Component.translatable(KEY + "visibility",
                text("visibility." + current.name().toLowerCase(Locale.ROOT)));
        return button(label, width, alwaysShow ? "visibility.players.tooltip" : "visibility.tooltip", () -> {
            OverrideVisibility next = switch (value.get()) {
                case DEFAULT -> OverrideVisibility.HIDE;
                case HIDE -> alwaysShow ? OverrideVisibility.ALWAYS_SHOW : OverrideVisibility.DEFAULT;
                case ALWAYS_SHOW -> OverrideVisibility.DEFAULT;
            };
            set.accept(next);
            changed.run();
        });
    }

    static Component text(String key) {
        return Component.translatable(KEY + key);
    }
}
//?}
