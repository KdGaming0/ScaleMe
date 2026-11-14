package com.github.kdgaming0.scaleme.gui.settings;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.ScaleMe;
import com.github.kdgaming0.scaleme.config.ItemOverrides;
import com.github.kdgaming0.scaleme.config.MobOverrides;
import com.github.kdgaming0.scaleme.config.PlayerOverrides;
import com.github.kdgaming0.scaleme.util.HandOverrides;
import eu.midnightdust.lib.config.MidnightConfig;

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
    private final String openedOverrides;
    private final String openedMobOverrides;
    private final String openedPlayerOverrides;

    public SettingsSnapshot(List<Page> pages) {
        pages.stream().flatMap(Page::settings).forEach(setting -> opened.put(setting, setting.configValue()));
        openedOverrides = ItemOverrides.snapshot();
        openedMobOverrides = MobOverrides.snapshot();
        openedPlayerOverrides = PlayerOverrides.snapshot();
    }

    public boolean hasChanges() {
        for (Map.Entry<Setting, Object> entry : opened.entrySet()) {
            if (!Objects.equals(entry.getKey().configValue(), entry.getValue())) return true;
        }
        return !openedOverrides.equals(ItemOverrides.snapshot()) || !openedMobOverrides.equals(MobOverrides.snapshot())
                || !openedPlayerOverrides.equals(PlayerOverrides.snapshot());
    }

    public void discard() {
        opened.forEach(Setting::setConfigValue);
        ItemOverrides.restore(openedOverrides);
        MobOverrides.restore(openedMobOverrides);
        PlayerOverrides.restore(openedPlayerOverrides);
        HandOverrides.setEdited(null);
    }

    public void save() {
        MidnightConfig.write(ScaleMe.MOD_ID);
        ItemOverrides.save();
        MobOverrides.save();
        PlayerOverrides.save();
    }
}
//?}
