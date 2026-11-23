package com.github.kdgaming0.scaleme.gui.component.overrides;

//? if >=1.21.10 {
import com.daqem.uilib.gui.widget.ButtonWidget;
import com.github.kdgaming0.scaleme.gui.component.RowParts;
import com.github.kdgaming0.scaleme.config.override.OverrideEntry;
import com.github.kdgaming0.scaleme.config.override.OverrideList;
import com.github.kdgaming0.scaleme.config.ShareCode;
import com.github.kdgaming0.scaleme.gui.ScaleMeState;
import net.minecraft.client.Minecraft;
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
        return RowParts.button(label, width, tooltip, onPress);
    }

    static <T extends OverrideList.Listed<E>, E extends OverrideEntry> void copy(OverrideList<T, E> kind, List<T> overrides) {
        Minecraft.getInstance().keyboardHandler.setClipboard(ShareCode.encode(kind, overrides));
        ScaleMeState.session().notice = Component.translatable(KEY + "code.copied");
    }

    static Component text(String key) {
        return Component.translatable(KEY + key);
    }
}
//?}
