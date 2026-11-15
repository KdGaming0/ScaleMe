package com.github.kdgaming0.scaleme.gui.settings;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.ScaleMe;
import com.github.kdgaming0.scaleme.config.OverrideCode;
import com.github.kdgaming0.scaleme.util.HandOverrides;
import eu.midnightdust.lib.config.MidnightConfig;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * The values from when the menu opened, item, mob and player overrides included, so Cancel can put them back. The menu edits the live
 * config, so the game shows every change straight away.
 */
public final class SettingsSnapshot {
    private final Map<Setting, Object> opened = new LinkedHashMap<>();
    private final List<String> openedOverrides = new ArrayList<>();

    public SettingsSnapshot(List<Page> pages) {
        pages.stream().flatMap(Page::settings).forEach(setting -> opened.put(setting, setting.configValue()));
        for (OverrideCode.Kind<?, ?> kind : OverrideCode.Kind.ALL) openedOverrides.add(kind.list().snapshot());
    }

    public boolean hasChanges() {
        for (Map.Entry<Setting, Object> entry : opened.entrySet()) {
            if (!Objects.equals(entry.getKey().configValue(), entry.getValue())) return true;
        }
        for (int i = 0; i < openedOverrides.size(); i++) {
            if (!openedOverrides.get(i).equals(OverrideCode.Kind.ALL.get(i).list().snapshot())) return true;
        }
        return false;
    }

    public void discard() {
        opened.forEach(Setting::setConfigValue);
        for (int i = 0; i < openedOverrides.size(); i++) OverrideCode.Kind.ALL.get(i).list().restore(openedOverrides.get(i));
        HandOverrides.setEdited(null);
    }

    public void save() {
        MidnightConfig.write(ScaleMe.MOD_ID);
        for (OverrideCode.Kind<?, ?> kind : OverrideCode.Kind.ALL) kind.list().save();
    }
}
//?}
