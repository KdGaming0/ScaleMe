package com.github.kdgaming0.scaleme.gui.settings;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.ScaleMe;
import com.github.kdgaming0.scaleme.compat.OptionalHooks;
import com.github.kdgaming0.scaleme.config.SharePart;
import com.github.kdgaming0.scaleme.config.HandSettings;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import com.github.kdgaming0.scaleme.util.HandOverrides;
import com.github.kdgaming0.scaleme.preview.MenuPreview;
import eu.midnightdust.lib.config.MidnightConfig;
import eu.midnightdust.lib.config.MidnightConfig.Entry;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * One {@link ScaleMeConfig} field. Range, precision and label come from its {@code @Entry} and lang key, so the
 * config class stays the only place they are defined. Hand fields that item overrides also have edit the override whose
 * page is open, see {@link HandOverrides#edited()}. A setting can also edit a field of one object, such as a mob
 * override's scale, see {@link #ofObject}.
 */
public final class Setting {
    private static final String KEY_PREFIX = "scaleme.midnightconfig.";
    private static final String UNIT = "scaleme.screen.unit.";

    private final Field field;
    private final @Nullable Field overrideField;
    private final Entry entry;
    private final PreviewTarget target;
    private final String key;
    private final @Nullable Object fixedOwner;
    private final @Nullable Object fixedDefault;
    // The optional hook feature this setting works through, see HookFeatures.
    private final @Nullable String hook;
    // MidnightLib records the defaults once, when the config is registered.
    private @Nullable Object configDefault;
    private boolean configDefaultRead;

    private Setting(Field field, @Nullable Field overrideField, Entry entry, PreviewTarget target, @Nullable String hook) {
        this(field, overrideField, entry, target, KEY_PREFIX + field.getName(), null, null, hook);
    }

    private Setting(Field field, @Nullable Field overrideField, Entry entry, PreviewTarget target, String key,
                    @Nullable Object fixedOwner, @Nullable Object fixedDefault, @Nullable String hook) {
        this.field = field;
        this.overrideField = overrideField;
        this.entry = entry;
        this.target = target;
        this.key = key;
        this.fixedOwner = fixedOwner;
        this.fixedDefault = fixedDefault;
        this.hook = hook;
    }

    /**
     * A field of {@code owner} with its own {@code @Entry}, labelled by {@code key}. It isn't part of the config, so
     * Cancel doesn't restore it; whatever owns the object does.
     */
    public static Setting ofObject(Object owner, String fieldName, String key, Object defaultValue, PreviewTarget target) {
        try {
            Field field = owner.getClass().getField(fieldName);
            return new Setting(field, field, Objects.requireNonNull(field.getAnnotation(Entry.class)), target, key, owner, defaultValue, null);
        } catch (NoSuchFieldException e) {
            throw new IllegalArgumentException(e);
        }
    }

    /**
     * Null when the field doesn't exist, so settings that only some Minecraft versions have can be listed everywhere.
     * {@code hook} names the optional hook feature the setting works through, or is null.
     */
    static @Nullable Setting of(String fieldName, PreviewTarget target, @Nullable String hook) {
        try {
            Field field = ScaleMeConfig.class.getField(fieldName);
            Entry entry = field.getAnnotation(Entry.class);
            return entry == null ? null : new Setting(field, overrideField(fieldName), entry, target, hook);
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
        if (!configDefaultRead) {
            configDefault = SharePart.defaultValue(field);
            configDefaultRead = true;
        }
        return configDefault;
    }

    public boolean isDefault() {
        return isDefault(value());
    }

    // For a value just read, so it isn't read again.
    public boolean isDefault(Object value) {
        Object defaultValue = defaultValue();
        return defaultValue == null || Objects.equals(defaultValue, value);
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
        boolean hasText = Language.getInstance().has(tooltipKey);
        // Still editable, so the value applies again once the other mod is gone.
        if (hook != null && OptionalHooks.isOff(hook)) {
            MutableComponent text = Component.empty();
            if (hasText) text.append(Component.translatable(tooltipKey)).append("\n\n");
            return Tooltip.create(text.append(Component.translatable("scaleme.screen.hook_off").withColor(ScaleMeStyle.WARNING)));
        }
        return hasText ? Tooltip.create(Component.translatable(tooltipKey)) : null;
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
        String number;
        if (type() == int.class) {
            number = String.valueOf(value);
        } else {
            int decimals = Math.max((int) Math.round(Math.log10(entry.precision())), 0);
            number = BigDecimal.valueOf(value.doubleValue()).setScale(decimals, RoundingMode.HALF_UP).toPlainString();
        }
        String unit = unitKey();
        return unit == null ? number : Component.translatable(unit, number).getString();
    }

    // Read from the field's name and type, so a new slider gets its unit without a list to keep up.
    private @Nullable String unitKey() {
        String name = field.getName();
        if (name.equals("handFov") || name.endsWith("Pitch") || name.endsWith("Yaw") || name.endsWith("Roll")
                || name.endsWith("SwingAngle")) return UNIT + "degrees";
        if (name.endsWith("Distance") && !name.endsWith("TagDistanceSize")) return UNIT + "blocks";
        if (type() == int.class) return UNIT + "percent";
        if (name.endsWith("Scale") || name.endsWith("Size")) return UNIT + "times";
        // Item and hand positions run from -1 to 1 and have no unit.
        return null;
    }
}
//?}
