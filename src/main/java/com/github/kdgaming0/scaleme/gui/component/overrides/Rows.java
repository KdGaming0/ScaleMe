package com.github.kdgaming0.scaleme.gui.component.overrides;

//? if >=1.21.10 {
import com.daqem.uilib.gui.widget.ButtonWidget;
import com.github.kdgaming0.scaleme.config.HandPresetCode;
import com.github.kdgaming0.scaleme.config.OverrideCode;
import com.github.kdgaming0.scaleme.config.OverrideEntry;
import com.github.kdgaming0.scaleme.config.OverrideList;
import com.github.kdgaming0.scaleme.gui.ScaleMeState;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Buttons and texts every kind of override row uses. The texts all kinds word the same way live under {@link #KEY}.
 */
final class Rows {
    static final String KEY = "scaleme.screen.override.";

    private Rows() {
    }

    static ButtonWidget button(Component label, int width, String tooltipKey, Runnable onPress) {
        return button(label, width, text(tooltipKey), onPress);
    }

    static ButtonWidget button(Component label, int width, Component tooltip, Runnable onPress) {
        ButtonWidget button = new ButtonWidget(0, 0, width, ScaleMeStyle.ROW_HEIGHT, label, pressed -> onPress.run());
        button.setTooltip(Tooltip.create(tooltip));
        return button;
    }

    static <T extends OverrideList.Listed<E>, E extends OverrideEntry> void copy(OverrideCode.Kind<T, E> kind, List<T> overrides, int count) {
        Minecraft.getInstance().keyboardHandler.setClipboard(OverrideCode.encode(kind, overrides));
        ScaleMeState.session().notice = Component.translatable(KEY + "code.copied", count);
    }

    static <T extends OverrideList.Listed<E>, E extends OverrideEntry> void paste(OverrideCode.Kind<T, E> kind) {
        try {
            List<T> added = OverrideCode.decode(kind, Minecraft.getInstance().keyboardHandler.getClipboard());
            int dropped = kind.list().addAll(added);
            ScaleMeState.session().notice = dropped == 0 ? Component.translatable(KEY + "code.pasted", added.size())
                    : Component.translatable(KEY + "code.pasted.dropped", added.size(), dropped);
        } catch (HandPresetCode.InvalidCodeException e) {
            ScaleMeState.session().notice = Component.translatable(KEY + "code.paste_failed", e.message());
        }
    }

    static Component text(String key) {
        return Component.translatable(KEY + key);
    }
}
//?}
