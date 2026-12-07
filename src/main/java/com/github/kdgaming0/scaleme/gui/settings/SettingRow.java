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

    default List<Setting> settings() {
        return List.of();
    }

    record Header(Component title, BooleanSupplier visible, BooleanSupplier enabled) implements SettingRow {
    }

    record Preset(BooleanSupplier visible, BooleanSupplier enabled) implements SettingRow {
    }

    record OverrideLink(OverrideKind<?, ?> kind, BooleanSupplier visible,
                        BooleanSupplier enabled) implements SettingRow {
    }

    record Single(Setting setting, BooleanSupplier visible, BooleanSupplier enabled) implements SettingRow {
        @Override
        public List<Setting> settings() {
            return List.of(setting);
        }
    }

    /**
     * One on/off row per SkyBlock island for the list setting of chosen islands.
     */
    record AreaToggles(Setting setting, BooleanSupplier visible, BooleanSupplier enabled) implements SettingRow {
        @Override
        public List<Setting> settings() {
            return List.of(setting);
        }
    }

    record Group(Component title, List<Setting> settings, List<Component> labels,
                 BooleanSupplier visible, BooleanSupplier enabled) implements SettingRow {
    }
}
//?}
