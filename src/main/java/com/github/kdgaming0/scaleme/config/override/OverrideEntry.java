package com.github.kdgaming0.scaleme.config.override;

import com.github.kdgaming0.scaleme.ScaleMe;
import org.jspecify.annotations.NonNull;

import java.util.Locale;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * What every override entry shares: its text, and whether that text is a regex. Gson writes a subclass's own
 * fields first, so the subclass's type still comes first in the file.
 */
public abstract class OverrideEntry {
    /**
     * The longest entry text the menu takes; a longer regex, such as one from a share code, counts as broken.
     */
    public static final int MAX_LENGTH = 256;
    // Characters one match may read. A name pattern needs a few hundred, one that backtracks without end runs out.
    private static final int MATCH_BUDGET = 100_000;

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
    public boolean isName() {
        return kind() != null && kind().name().equals("NAME");
    }

    public Pattern pattern() {
        String from = value;
        Compiled current = compiled;
        if (current == null || !current.from.equals(from)) {
            Pattern pattern;
            try {
                pattern = from.isEmpty() || from.length() > MAX_LENGTH ? null
                        : Pattern.compile(from, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
            } catch (PatternSyntaxException e) {
                pattern = null;
            }
            current = compiled = new Compiled(from, pattern);
        }
        return current.pattern;
    }

    /**
     * Whether the regex is found in {@code text}. A pattern that takes too long or recurses too deep is dropped as
     * broken, so it can't freeze the game.
     */
    public boolean find(String text) {
        Pattern pattern = pattern();
        if (pattern == null) return false;
        try {
            return pattern.matcher(new Budgeted(text)).find();
        } catch (OutOfBudget | StackOverflowError e) {
            Compiled current = compiled;
            if (current != null && current.pattern == pattern) compiled = new Compiled(current.from, null);
            ScaleMe.LOGGER.warn("Scale Me turned off the regex '{}' because it takes too long to match", pattern.pattern());
            return false;
        }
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

    /**
     * Whether the entry is made of its text; one without text (My Party) matches by itself.
     */
    public boolean hasText() {
        return true;
    }

    public boolean isBroken() {
        return isName() && regex && !value.isEmpty() && pattern() == null;
    }

    public boolean sameAs(OverrideEntry other) {
        return kind() == other.kind() && regex == other.regex && value.trim().equalsIgnoreCase(other.value.trim());
    }

    // Text that throws once a match has read too many characters.
    private static final class Budgeted implements CharSequence {
        private final String text;
        private int reads;

        Budgeted(String text) {
            this.text = text;
        }

        @Override
        public char charAt(int index) {
            if (++reads > MATCH_BUDGET) throw new OutOfBudget();
            return text.charAt(index);
        }

        @Override
        public int length() {
            return text.length();
        }

        @Override
        public @NonNull CharSequence subSequence(int start, int end) {
            return text.subSequence(start, end);
        }

        @Override
        public @NonNull String toString() {
            return text;
        }
    }

    private static final class OutOfBudget extends RuntimeException {
        OutOfBudget() {
            super(null, null, false, false);
        }
    }
}
