package com.github.kdgaming0.scaleme.config;

import com.github.kdgaming0.scaleme.ScaleMe;
import com.github.kdgaming0.scaleme.config.override.OverrideList;
import com.github.kdgaming0.scaleme.config.override.OverrideLists;
import com.github.kdgaming0.scaleme.preset.UserHandPresets;
import com.github.kdgaming0.scaleme.util.HandOverrides;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import eu.midnightdust.lib.config.MidnightConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.*;

/**
 * What a share code can hold: the settings of one menu tab, one override list or the player's own hand presets. A tab's
 * fields come from the config's categories, so commands work on versions without the menu: Hand and View are their
 * categories, and Scale is split into Size and Name Tags by field name. The Other category (notices) is never shared.
 */
public enum SharePart {
    SIZE("size", "Size", null),
    NAME_TAGS("nametags", "NameTags", null),
    HAND("hand", "Hand", null),
    VIEW("view", "View", null),
    ITEMS("items", "Items", OverrideLists.ITEMS),
    ENTITIES("entities", "Entities", OverrideLists.MOBS),
    PLAYERS("players", "Players", OverrideLists.PLAYERS),
    PRESETS("presets", "Presets", null);

    private static final Gson GSON = new Gson();
    // MidnightLib skips @Hidden fields when recording defaults; capture their initial values before loading config.
    private static final Map<Field, Object> HIDDEN_DEFAULTS = new HashMap<>();

    public final String id;
    final String label;
    private final OverrideList<?, ?> overrides;
    private List<Field> fields;

    SharePart(String id, String label, OverrideList<?, ?> overrides) {
        this.id = id;
        this.label = label;
        this.overrides = overrides;
    }

    public Component title() {
        return Component.translatable("scaleme.share.part." + id);
    }

    public static Component titles(Collection<SharePart> parts) {
        MutableComponent titles = Component.empty();
        for (SharePart part : values()) {
            if (!parts.contains(part)) continue;
            if (!titles.getSiblings().isEmpty()) titles.append(", ");
            titles.append(part.title());
        }
        return titles;
    }

    // What sharing starts with: every part that holds something.
    public static Set<SharePart> defaultSelection() {
        Set<SharePart> parts = EnumSet.noneOf(SharePart.class);
        for (SharePart part : values()) {
            if (part.currentCount() > 0) parts.add(part);
        }
        return parts;
    }

    // The parts a code really holds: a tab always counts, an empty list or preset part doesn't.
    public static Set<SharePart> withContent(Collection<SharePart> parts) {
        Set<SharePart> kept = EnumSet.noneOf(SharePart.class);
        for (SharePart part : parts) {
            if (part.isTab() || part.currentCount() > 0) kept.add(part);
        }
        return kept;
    }

    public boolean isTab() {
        return ordinal() <= VIEW.ordinal();
    }

    public OverrideList<?, ?> overrides() {
        return overrides;
    }

    public List<Field> fields() {
        if (fields == null) {
            List<Field> own = new ArrayList<>();
            for (Field field : ScaleMeConfig.class.getFields()) {
                if (of(field) == this) own.add(field);
            }
            fields = List.copyOf(own);
        }
        return fields;
    }

    public static SharePart of(Field field) {
        MidnightConfig.Entry entry = field.getAnnotation(MidnightConfig.Entry.class);
        if (entry == null || !Modifier.isStatic(field.getModifiers())) return null;
        return switch (entry.category()) {
            case ScaleMeConfig.HAND -> HAND;
            case ScaleMeConfig.VIEW -> VIEW;
            case ScaleMeConfig.SCALE -> isNameTagField(field.getName()) ? NAME_TAGS : SIZE;
            default -> null;
        };
    }

    private static boolean isNameTagField(String name) {
        return name.startsWith("nameTag") || name.contains("NameTag") || name.contains("TagDistance");
    }

    public static SharePart of(OverrideList<?, ?> kind) {
        for (SharePart part : values()) {
            if (part.overrides == kind) return part;
        }
        throw new IllegalArgumentException("No part holds that list");
    }

    public static SharePart byId(String id) {
        for (SharePart part : values()) {
            if (part.id.equals(id)) return part;
        }
        return null;
    }

    public int currentCount() {
        if (isTab()) {
            int changed = 0;
            for (Field field : fields()) {
                if (!Objects.equals(value(field), defaultValue(field))) changed++;
            }
            return changed;
        }
        if (overrides != null) return overrides.all().size();
        return UserHandPresets.all().size();
    }

    JsonObject toJson(boolean changedOnly) {
        JsonObject json = new JsonObject();
        for (Field field : fields()) {
            Object value = value(field);
            if (!changedOnly || !Objects.equals(value, defaultValue(field)))
                json.add(field.getName(), GSON.toJsonTree(value));
        }
        return json;
    }

    Map<Field, Object> fromJson(JsonObject json) {
        Map<Field, Object> values = new LinkedHashMap<>();
        for (Field field : fields()) {
            JsonElement element = json.get(field.getName());
            if (element == null) continue;
            element = ConfigFiles.upgradeField(field.getName(), element);
            Object value;
            try {
                value = GSON.fromJson(element, field.getGenericType());
            } catch (RuntimeException e) {
                continue;
            }
            if (value == null) continue;
            values.put(field, clamp(field, value));
        }
        return values;
    }

    void write(Map<Field, Object> values, boolean othersToDefault) {
        try {
            for (Field field : fields()) {
                if (values.containsKey(field)) field.set(null, values.get(field));
                else if (othersToDefault) field.set(null, defaultValue(field));
            }
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
        if (this == HAND) HandOverrides.mainChanged();
    }

    private static Object clamp(Field field, Object value) {
        MidnightConfig.Entry entry = field.getAnnotation(MidnightConfig.Entry.class);
        if (!entry.isSlider()) return value;
        if (value instanceof Float number) {
            return Float.isNaN(number) ? defaultValue(field) : Math.clamp(number, (float) entry.min(), (float) entry.max());
        }
        if (value instanceof Integer number) return Math.clamp(number, (int) entry.min(), (int) entry.max());
        return value;
    }

    static Object value(Field field) {
        try {
            return field.get(null);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    public static void recordDefaults() {
        for (Field field : ScaleMeConfig.class.getFields()) {
            if (field.getAnnotation(MidnightConfig.Entry.class) == null
                    || field.getAnnotation(MidnightConfig.Hidden.class) == null
                    || !Modifier.isStatic(field.getModifiers())) continue;
            Object initial = value(field);
            HIDDEN_DEFAULTS.put(field, initial instanceof List<?> list ? List.copyOf(list) : initial);
        }
    }

    public static Object defaultValue(Field field) {
        Object value = MidnightConfig.getDefaultValue(ScaleMe.MOD_ID, field.getName());
        if (value != null) return value;
        Object fallback = HIDDEN_DEFAULTS.get(field);
        return fallback instanceof List<?> list ? new ArrayList<>(list) : fallback;
    }
}
