package com.github.kdgaming0.scaleme.gui.component;

//? if >=1.21.10 {
import com.daqem.uilib.api.widget.IWidget;
import com.daqem.uilib.gui.component.EmptyComponent;
import com.daqem.uilib.gui.widget.ButtonWidget;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/**
 * The pieces the menu's rows are built from.
 */
public final class RowParts {
    private RowParts() {
    }

    public static EmptyComponent row(int width) {
        return new EmptyComponent(0, 0, width, ScaleMeStyle.ROW_HEIGHT);
    }

    public static void place(EmptyComponent row, AbstractWidget widget, int x, boolean active) {
        place(row, widget, x, 0, active);
    }

    public static void place(EmptyComponent row, AbstractWidget widget, int x, int y, boolean active) {
        widget.setX(x);
        widget.setY(y);
        widget.active = active;
        row.addWidget((IWidget) widget);
    }

    public static ButtonWidget button(Component label, int width, @Nullable Component tooltip, Runnable onPress) {
        ButtonWidget button = new ButtonWidget(0, 0, width, ScaleMeStyle.ROW_HEIGHT, label, pressed -> onPress.run());
        if (tooltip != null) button.setTooltip(Tooltip.create(tooltip));
        return button;
    }
}
//?}
