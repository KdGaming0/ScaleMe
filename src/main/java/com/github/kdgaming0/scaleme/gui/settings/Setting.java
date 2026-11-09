package com.github.kdgaming0.scaleme.gui.settings;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.ScaleMe;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import eu.midnightdust.lib.config.MidnightConfig;
import eu.midnightdust.lib.config.MidnightConfig.Entry;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.Locale;
import java.util.Objects;

/**
 * One {@link ScaleMeConfig} field. Range, precision and label come from its {@code @Entry} and lang key, so the
 * config class stays the only place they are defined.
 */
public final class Setting {
    private static final String KEY_PREFIX = "scaleme.midnightconfig.";

    private final Field field;
    private final Entry entry;
    private final PreviewTarget target;

    private Setting(Field field, Entry entry, PreviewTarget target) {
        this.field = field;
        this.entry = entry;
        this.target = target;
    }

    /**
     * Null when the field doesn't exist, so settings that only some Minecraft versions have can be listed everywhere.
     */
    static @Nullable Setting of(String fieldName, PreviewTarget target) {
        try {
            Field field = ScaleMeConfig.class.getField(fieldName);
            Entry entry = field.getAnnotation(Entry.class);
            return entry == null ? null : new Setting(field, entry, target);
        } catch (NoSuchFieldException e) {
            return null;
        }
    }

    public Field field() {
        return field;
    }

    public PreviewTarget target() {
        return target;
    }

    public Class<?> type() {
        return field.getType();
    }

    public Object value() {
        try {
            return field.get(null);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    // Writes the static field directly, so the mixins reading it show the change on the next frame.
    public void set(Object value) {
        try {
            field.set(null, value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * The value the field has in the config class, as MidnightLib recorded it; null if it never did.
     */
    public @Nullable Object defaultValue() {
        return MidnightConfig.getDefaultValue(ScaleMe.MOD_ID, field.getName());
    }

    public boolean isDefault() {
        Object defaultValue = defaultValue();
        return defaultValue == null || Objects.equals(defaultValue, value());
    }

    public void reset() {
        Object defaultValue = defaultValue();
        if (defaultValue != null) set(defaultValue);
    }

    public Component label() {
        return Component.translatable(KEY_PREFIX + field.getName());
    }

    public @Nullable Tooltip tooltip() {
        String key = KEY_PREFIX + field.getName() + ".tooltip";
        return Language.getInstance().has(key) ? Tooltip.create(Component.translatable(key)) : null;
    }

    // MidnightLib's key format for enum values.
    public Component enumText(Enum<?> value) {
        return Component.translatable(KEY_PREFIX + "enum." + value.getDeclaringClass().getSimpleName() + "." + value.name());
    }

    public double sliderPosition() {
        double value = ((Number) value()).doubleValue();
        return (value - entry.min()) / (entry.max() - entry.min());
    }

    // Same rounding as MidnightLib's own sliders, so both menus save the same values.
    public Number valueAt(double position) {
        double raw = entry.min() + position * (entry.max() - entry.min());
        if (type() == int.class) return (int) raw;
        if (type() == float.class) return (float) Math.round(raw * entry.precision()) / entry.precision();
        return Math.round(raw * entry.precision()) / (double) entry.precision();
    }

    public String format(Number value) {
        if (type() == int.class) return String.valueOf(value);
        int decimals = Math.max((int) Math.round(Math.log10(entry.precision())), 0);
        return String.format(Locale.ROOT, "%." + decimals + "f", value.doubleValue());
    }
}
//?}
