package com.github.kdgaming0.scaleme.gui.settings;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.ScaleMe;
import eu.midnightdust.lib.config.MidnightConfig;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * The values from when the menu opened, so Cancel can put them back. The menu edits the live config, so the game
 * shows every change straight away.
 */
public final class SettingsSnapshot {
    private final Map<Setting, Object> opened = new LinkedHashMap<>();

    public SettingsSnapshot(List<Page> pages) {
        pages.stream().flatMap(Page::settings).forEach(setting -> opened.put(setting, setting.value()));
    }

    public boolean hasChanges() {
        for (Map.Entry<Setting, Object> entry : opened.entrySet()) {
            if (!Objects.equals(entry.getKey().value(), entry.getValue())) return true;
        }
        return false;
    }

    public void discard() {
        opened.forEach(Setting::set);
    }

    public void save() {
        MidnightConfig.write(ScaleMe.MOD_ID);
    }
}
//?}
