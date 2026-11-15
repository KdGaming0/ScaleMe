package com.github.kdgaming0.scaleme.config;

import java.util.ArrayList;
import java.util.List;

public final class ItemOverride implements OverrideList.Listed<ItemOverride.Entry> {
    public String name = "";
    public boolean enabled = true;
    public List<Entry> entries = new ArrayList<>();
    public HandSettings settings = new HandSettings();

    public ItemOverride() {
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

    public ItemOverride(String name, boolean enabled, HandSettings settings, Entry... entries) {
        this.name = name;
        this.enabled = enabled;
        this.settings = settings;
        this.entries = new ArrayList<>(List.of(entries));
    }

    public static final class Entry extends OverrideEntry {
        public Type type = Type.NAME;

        public Entry() {
        }

        public Entry(Type type, String value) {
            this.type = type;
            this.value = value;
        }

        public static Entry regex(String value) {
            Entry entry = new Entry(Type.NAME, value);
            entry.regex = true;
            return entry;
        }

        @Override
        public Type kind() {
            return type;
        }

        @Override
        public boolean isName() {
            return type == Type.NAME;
        }
    }

    public enum Type {
        GROUP,
        ITEM,
        NAME
    }
}
