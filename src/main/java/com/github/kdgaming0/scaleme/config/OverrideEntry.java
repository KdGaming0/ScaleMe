package com.github.kdgaming0.scaleme.config;

import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * What an item or mob override entry shares: its text, and whether that text is a regex. Gson writes a subclass's own
 * fields first, so the subclass's type still comes first in the file.
 */
public abstract class OverrideEntry {
    public String value = "";
    public boolean regex;

    private transient String compiledFrom;
    private transient Pattern pattern;

    /**
     * The entry's kind, such as ITEM or NAME.
     */
    public abstract Enum<?> kind();

    /**
     * Matches by name, the only kind that can be a regex and the only kind more than one override can share.
     */
    public abstract boolean isName();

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
        return isName() && regex && !value.isEmpty() && pattern() == null;
    }

    public boolean sameAs(OverrideEntry other) {
        return kind() == other.kind() && regex == other.regex && value.trim().equalsIgnoreCase(other.value.trim());
    }
}
