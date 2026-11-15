package com.github.kdgaming0.scaleme.gui.settings;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.gui.OverrideKind;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * One line of the settings list. Hidden rows are left out; disabled rows are shown greyed out.
 */
public sealed interface SettingRow {
    BooleanSupplier visible();

    BooleanSupplier enabled();

    /**
     * The settings this row edits, empty for headers.
     */
    default List<Setting> settings() {
        return List.of();
    }

    record Header(Component title, BooleanSupplier visible, BooleanSupplier enabled) implements SettingRow {
    }

    /**
     * The Preset field and, while it is open, the presets beneath it.
     */
    record Preset(BooleanSupplier visible, BooleanSupplier enabled) implements SettingRow {
    }

    /**
     * A button that opens a kind of override's list in place of the page's rows.
     */
    record OverrideLink(OverrideKind<?, ?> kind, BooleanSupplier visible, BooleanSupplier enabled) implements SettingRow {
    }

    /**
     * A single setting; its type picks the widget.
     */
    record Single(Setting setting, BooleanSupplier visible, BooleanSupplier enabled) implements SettingRow {
        @Override
        public List<Setting> settings() {
            return List.of(setting);
        }
    }

    /**
     * Sliders that belong together, such as X, Y and Z, side by side under one caption.
     */
    record Group(Component title, List<Setting> settings, List<Component> labels,
                 BooleanSupplier visible, BooleanSupplier enabled) implements SettingRow {
    }
}
//?}
