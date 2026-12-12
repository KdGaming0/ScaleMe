package com.github.kdgaming0.scaleme.config.override;

import eu.midnightdust.lib.config.MidnightConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * A model and name tag size for the players and NPCs its names match. Saved with Gson, so the fields are the file format.
 */
public final class PlayerOverride extends OverrideList.Listed<PlayerOverride.Entry> {
    @MidnightConfig.Entry(isSlider = true, min = 0.1f, max = 5.0f)
    public float scale = 1.0f;
    @MidnightConfig.Entry(isSlider = true, min = 0.1f, max = 5.0f)
    public float nameTagScale = 1.0f;
    @MidnightConfig.Entry(isSlider = true, min = 0.1f, max = 3.0f)
    public float heldItemScale = 1.0f;
    public OverrideVisibility visibility = OverrideVisibility.DEFAULT;
    public boolean highlight = false;
    public String highlightColor = HighlightColors.DEFAULT;
    public boolean highlightThroughWalls = false;

    public PlayerOverride() {
    }

    public PlayerOverride(String name, float scale, float nameTagScale, Entry... entries) {
        this.name = name;
        this.scale = scale;
        this.nameTagScale = nameTagScale;
        this.entries = new ArrayList<>(List.of(entries));
    }

    public List<String> names() {
        List<String> names = new ArrayList<>();
        for (Entry entry : entries) {
            if (entry.isName() && !entry.regex && !entry.value.isBlank()) names.add(entry.value.trim());
        }
        return names;
    }

    /**
     * A player's name, or a regex. Without regex it must match the whole name, ignoring capitals. A PARTY entry
     * matches the members of your Hypixel party instead and has no text.
     */
    public static final class Entry extends OverrideEntry {
        public Type type = Type.NAME;

        public Entry() {
        }

        public Entry(String value) {
            this.value = value;
        }

        public static Entry party() {
            Entry entry = new Entry("");
            entry.type = Type.PARTY;
            return entry;
        }

        public static Entry regex(String value) {
            Entry entry = new Entry(value);
            entry.regex = true;
            return entry;
        }

        @Override
        public Type kind() {
            return type;
        }

        @Override
        public boolean hasText() {
            return type != Type.PARTY;
        }
    }

    public enum Type {
        NAME, PARTY
    }
}
