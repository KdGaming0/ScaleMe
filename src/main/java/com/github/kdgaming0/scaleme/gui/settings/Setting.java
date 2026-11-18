package com.github.kdgaming0.scaleme.gui.settings;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.ScaleMe;
import com.github.kdgaming0.scaleme.config.HandSettings;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.util.HandOverrides;
import com.github.kdgaming0.scaleme.preview.MenuPreview;
import eu.midnightdust.lib.config.MidnightConfig;
import eu.midnightdust.lib.config.MidnightConfig.Entry;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Objects;

/**
 * One {@link ScaleMeConfig} field. Range, precision and label come from its {@code @Entry} and lang key, so the
 * config class stays the only place they are defined. Hand fields that item overrides also have edit the override whose
 * page is open, see {@link HandOverrides#edited()}. A setting can also edit a field of one object, such as a mob
 * override's scale, see {@link #ofObject}.
 */
public final class Setting {
    private static final String KEY_PREFIX = "scaleme.midnightconfig.";

    private final Field field;
    private final @Nullable Field overrideField;
    private final Entry entry;
    private final PreviewTarget target;
    private final String key;
    private final @Nullable Object fixedOwner;
    private final @Nullable Object fixedDefault;

    private Setting(Field field, @Nullable Field overrideField, Entry entry, PreviewTarget target) {
        this(field, overrideField, entry, target, KEY_PREFIX + field.getName(), null, null);
    }

    private Setting(Field field, @Nullable Field overrideField, Entry entry, PreviewTarget target, String key,
                    @Nullable Object fixedOwner, @Nullable Object fixedDefault) {
        this.field = field;
        this.overrideField = overrideField;
        this.entry = entry;
        this.target = target;
        this.key = key;
        this.fixedOwner = fixedOwner;
        this.fixedDefault = fixedDefault;
    }

    /**
     * A field of {@code owner} with its own {@code @Entry}, labelled by {@code key}. It isn't part of the config, so
     * Cancel doesn't restore it; whatever owns the object does.
     */
    public static Setting ofObject(Object owner, String fieldName, String key, Object defaultValue, PreviewTarget target) {
        try {
            Field field = owner.getClass().getField(fieldName);
            return new Setting(field, field, Objects.requireNonNull(field.getAnnotation(Entry.class)), target, key, owner, defaultValue);
        } catch (NoSuchFieldException e) {
            throw new IllegalArgumentException(e);
        }
    }

    /**
     * Null when the field doesn't exist, so settings that only some Minecraft versions have can be listed everywhere.
     */
    static @Nullable Setting of(String fieldName, PreviewTarget target) {
        try {
            Field field = ScaleMeConfig.class.getField(fieldName);
            Entry entry = field.getAnnotation(Entry.class);
            return entry == null ? null : new Setting(field, overrideField(fieldName), entry, target);
        } catch (NoSuchFieldException e) {
            return null;
        }
    }

    private static @Nullable Field overrideField(String fieldName) {
        try {
            return HandSettings.class.getField(fieldName);
        } catch (NoSuchFieldException e) {
            return null;
        }
    }

    public Field field() {
        return field;
    }

    private @Nullable Object owner() {
        if (fixedOwner != null) return fixedOwner;
        if (overrideField == null || MenuPreview.edited() == null) return null;
        return MenuPreview.edited().settings;
    }

    public PreviewTarget target() {
        return target;
    }

    public Class<?> type() {
        return field.getType();
    }

    public Object value() {
        return read(owner());
    }

    public Object configValue() {
        return read(fixedOwner);
    }

    private Object read(@Nullable Object owner) {
        try {
            return owner != null && overrideField != null ? overrideField.get(owner) : field.get(null);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    // Writes the static field directly, so the mixins reading it show the change on the next frame.
    public void set(Object value) {
        write(owner(), value);
    }

    public void setConfigValue(Object value) {
        write(fixedOwner, value);
    }

    private void write(@Nullable Object owner, Object value) {
        try {
            if (owner != null && overrideField != null) overrideField.set(owner, value);
            else {
                field.set(null, value);
                HandOverrides.mainChanged();
            }
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * The value the field has in the config class, as MidnightLib recorded it; null if it never did.
     */
    public @Nullable Object defaultValue() {
        if (fixedOwner != null) return fixedDefault;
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
        return Component.translatable(key);
    }

    public @Nullable Tooltip tooltip() {
        String tooltipKey = key + ".tooltip";
        return Language.getInstance().has(tooltipKey) ? Tooltip.create(Component.translatable(tooltipKey)) : null;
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
        return String.format(Locale.ROOT, BigDecimal.valueOf(value.doubleValue()).setScale(decimals, RoundingMode.HALF_UP).toPlainString());
    }
}
//?}
