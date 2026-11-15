package com.github.kdgaming0.scaleme.gui.settings;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.ScaleMe;
import com.github.kdgaming0.scaleme.config.OverrideCode;
import com.github.kdgaming0.scaleme.util.HandOverrides;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import eu.midnightdust.lib.config.MidnightConfig;
import org.jspecify.annotations.Nullable;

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
    // The override lists as they are now, serialized once per refresh rather than on every check.
    private @Nullable List<String> currentOverrides;

    public SettingsSnapshot(List<Page> pages) {
        pages.stream().flatMap(Page::settings).forEach(setting -> opened.put(setting, setting.configValue()));
        for (OverrideCode.Kind<?, ?> kind : OverrideCode.Kind.ALL) openedOverrides.add(kind.list().snapshot());
    }

    /**
     * Reads the override lists again; the checks below reuse what it read until the next refresh.
     */
    public void refresh() {
        currentOverrides = null;
    }

    private String current(int kind) {
        if (currentOverrides == null) {
            currentOverrides = new ArrayList<>();
            for (OverrideCode.Kind<?, ?> each : OverrideCode.Kind.ALL) currentOverrides.add(each.list().snapshot());
        }
        return currentOverrides.get(kind);
    }

    public boolean hasChanges() {
        refresh();
        for (Map.Entry<Setting, Object> entry : opened.entrySet()) {
            if (!Objects.equals(entry.getKey().configValue(), entry.getValue())) return true;
        }
        for (int i = 0; i < openedOverrides.size(); i++) {
            if (!openedOverrides.get(i).equals(current(i))) return true;
        }
        return false;
    }

    public boolean changed(Page page) {
        return page.settings().anyMatch(this::changed)
                || OverrideCode.Kind.ALL.stream().anyMatch(kind -> pageLinks(page, kind) && changed(kind));
    }

    public boolean changed(OverrideCode.Kind<?, ?> kind) {
        int index = OverrideCode.Kind.ALL.indexOf(kind);
        return !openedOverrides.get(index).equals(current(index));
    }

    /**
     * Roughly how many things Done saves: each changed setting, plus each override added, removed or edited. An
     * override that was only moved counts once for its list.
     */
    public int changeCount() {
        int count = (int) opened.keySet().stream().filter(this::changed).count();
        for (OverrideCode.Kind<?, ?> kind : OverrideCode.Kind.ALL) {
            if (!changed(kind)) continue;
            int index = OverrideCode.Kind.ALL.indexOf(kind);
            List<JsonElement> before = elements(openedOverrides.get(index));
            List<JsonElement> after = elements(current(index));
            List<JsonElement> added = new ArrayList<>(after);
            for (JsonElement element : before) added.remove(element);
            List<JsonElement> removed = new ArrayList<>(before);
            for (JsonElement element : after) removed.remove(element);
            // An edited override shows up as one added and one removed.
            count += Math.max(1, Math.max(added.size(), removed.size()));
        }
        return count;
    }

    private boolean changed(Setting setting) {
        return opened.containsKey(setting) && !Objects.equals(setting.configValue(), opened.get(setting));
    }

    private static boolean pageLinks(Page page, OverrideCode.Kind<?, ?> code) {
        return page.rows().stream().anyMatch(row -> row instanceof SettingRow.OverrideLink link && link.kind().code == code);
    }

    private static List<JsonElement> elements(String json) {
        List<JsonElement> elements = new ArrayList<>();
        JsonParser.parseString(json).getAsJsonArray().forEach(elements::add);
        return elements;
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
