package com.github.kdgaming0.scaleme.config;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public final class ItemOverride {
    public String name = "";
    public boolean enabled = true;
    public List<Entry> entries = new ArrayList<>();
    public HandSettings settings = new HandSettings();

    public ItemOverride() {
    }

    public ItemOverride(String name, boolean enabled, HandSettings settings, Entry... entries) {
        this.name = name;
        this.enabled = enabled;
        this.settings = settings;
        this.entries = new ArrayList<>(List.of(entries));
    }

    public static final class Entry {
        public Type type = Type.NAME;
        public String value = "";
        public boolean regex;

        private transient String compiledFrom;
        private transient Pattern pattern;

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

        public Pattern pattern() {
            if (!value.equals(compiledFrom)) {
                compiledFrom = value;
                try {
                    pattern = value.isEmpty() ? null : Pattern.compile(value, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
                } catch (PatternSyntaxException e) {
                    pattern = null;
                }
            }
            return pattern;
        }

        public boolean isBroken() {
            return type == Type.NAME && regex && !value.isEmpty() && pattern() == null;
        }
    }

    public enum Type {
        GROUP,
        ITEM,
        NAME
    }
}
