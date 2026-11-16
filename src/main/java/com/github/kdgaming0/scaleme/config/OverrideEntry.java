package com.github.kdgaming0.scaleme.config;

import java.util.Locale;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * What an item or mob override entry shares: its text, and whether that text is a regex. Gson writes a subclass's own
 * fields first, so the subclass's type still comes first in the file.
 */
public abstract class OverrideEntry {
    public String value = "";
    public boolean regex;

    // Each kept with the value it was made from, set in one write, so a reader never pairs one value with another's.
    private transient Compiled compiled;
    private transient Normalized normalized;

    private record Compiled(String from, Pattern pattern) {
    }

    private record Normalized(String from, String lower, String id) {
    }

    /**
     * The entry's kind, such as ITEM or NAME.
     */
    public abstract Enum<?> kind();

    /**
     * Matches by name, the only kind that can be a regex and the only kind more than one override can share.
     */
    public abstract boolean isName();

    public Pattern pattern() {
        String from = value;
        Compiled current = compiled;
        if (current == null || !current.from.equals(from)) {
            Pattern pattern;
            try {
                pattern = from.isEmpty() ? null : Pattern.compile(from, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
            } catch (PatternSyntaxException e) {
                pattern = null;
            }
            current = compiled = new Compiled(from, pattern);
        }
        return current.pattern;
    }

    public String lower() {
        return normalized().lower;
    }

    public String id() {
        return normalized().id;
    }

    // Kept per value, because matching runs for every entity.
    private Normalized normalized() {
        String from = value;
        Normalized current = normalized;
        if (current == null || !current.from.equals(from)) {
            String lower = from.trim().toLowerCase(Locale.ROOT);
            current = normalized = new Normalized(from, lower, lower.indexOf(':') >= 0 ? lower : "minecraft:" + lower);
        }
        return current;
    }

    public boolean isBroken() {
        return isName() && regex && !value.isEmpty() && pattern() == null;
    }

    public boolean sameAs(OverrideEntry other) {
        return kind() == other.kind() && regex == other.regex && value.trim().equalsIgnoreCase(other.value.trim());
    }
}
