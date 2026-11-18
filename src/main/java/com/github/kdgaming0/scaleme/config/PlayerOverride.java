package com.github.kdgaming0.scaleme.config;

import eu.midnightdust.lib.config.MidnightConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * A model and name tag size for the players and NPCs its names match. Saved with Gson, so the fields are the file format.
 */
public final class PlayerOverride implements OverrideList.Listed<PlayerOverride.Entry> {
    public String name = "";
    public boolean enabled = true;
    public List<Entry> entries = new ArrayList<>();
    // The menu's sliders take their ranges from these.
    @MidnightConfig.Entry(isSlider = true, min = 0.1f, max = 5.0f)
    public float scale = 1.0f;
    @MidnightConfig.Entry(isSlider = true, min = 0.1f, max = 5.0f)
    public float nameTagScale = 1.0f;
    @MidnightConfig.Entry(isSlider = true, min = 0.1f, max = 3.0f)
    public float heldItemScale = 1.0f;
    public OverrideVisibility visibility = OverrideVisibility.DEFAULT;

    public PlayerOverride() {
    }

    public PlayerOverride(String name, float scale, float nameTagScale, Entry... entries) {
        this.name = name;
        this.scale = scale;
        this.nameTagScale = nameTagScale;
        this.entries = new ArrayList<>(List.of(entries));
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public void setName(String name) {
        this.name = name;
    }

    @Override
    public boolean enabled() {
        return enabled;
    }

    @Override
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public List<Entry> entries() {
        return entries;
    }

    public List<String> names() {
        List<String> names = new ArrayList<>();
        for (Entry entry : entries) {
            if (!entry.regex && !entry.value.isBlank()) names.add(entry.value.trim());
        }
        return names;
    }

    /**
     * A player's name, or a regex. Without regex it must match the whole name, ignoring capitals.
     */
    public static final class Entry extends OverrideEntry {
        public Entry() {
        }

        public Entry(String value) {
            this.value = value;
        }

        public static Entry regex(String value) {
            Entry entry = new Entry(value);
            entry.regex = true;
            return entry;
        }

        @Override
        public Type kind() {
            return Type.NAME;
        }

        @Override
        public boolean isName() {
            return true;
        }
    }

    public enum Type {
        NAME
    }
}
