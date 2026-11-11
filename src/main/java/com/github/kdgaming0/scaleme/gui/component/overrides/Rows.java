package com.github.kdgaming0.scaleme.gui.component.overrides;

//? if >=1.21.10 {
import com.daqem.uilib.api.widget.IWidget;
import com.daqem.uilib.gui.component.EmptyComponent;
import com.daqem.uilib.gui.widget.ButtonWidget;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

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

    static Component text(String key) {
        return Component.translatable(KEY + key);
    }
}
//?}
