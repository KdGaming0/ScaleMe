package com.github.kdgaming0.scaleme.preset;

import com.github.kdgaming0.scaleme.config.JsonListFile;
import com.google.gson.reflect.TypeToken;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The player's own hand presets, saved to their own file as soon as they change. Names are unique, ignoring case.
 */
public final class UserHandPresets {
    private static final JsonListFile<UserHandPreset> FILE = new JsonListFile<>("hand-presets",
            new TypeToken<List<UserHandPreset>>() {
            }.getType());

    private static List<UserHandPreset> presets;

    private UserHandPresets() {
    }

    public static List<UserHandPreset> all() {
        if (presets == null) load();
        return presets;
    }

    public static UserHandPreset find(String name) {
        String wanted = UserHandPreset.cleanName(name).toLowerCase(Locale.ROOT);
        for (UserHandPreset preset : all()) {
            if (preset.name.toLowerCase(Locale.ROOT).equals(wanted)) return preset;
        }
        return null;
    }

    /**
     * Saves the preset, replacing the one with the same name.
     *
     * @return whether one was replaced
     */
    public static boolean put(UserHandPreset preset) {
        UserHandPreset existing = find(preset.name);
        if (existing != null) all().set(all().indexOf(existing), preset);
        else all().add(preset);
        save();
        return existing != null;
    }

    /**
     * Saves a preset from a share code. A preset with the same name and settings is kept instead, and one with the
     * same name but other settings keeps its name, so pasting never overwrites the player's own.
     */
    public static UserHandPreset addShared(UserHandPreset preset) {
        UserHandPreset existing = find(preset.name);
        if (existing != null && sameSettings(existing, preset)) return existing;
        if (existing != null) preset.name = uniqueName(preset.name);
        all().add(preset);
        save();
        return preset;
    }

    public static void delete(UserHandPreset preset) {
        if (all().remove(preset)) save();
    }

    private static boolean sameSettings(UserHandPreset a, UserHandPreset b) {
        return JsonListFile.GSON.toJson(a.settings).equals(JsonListFile.GSON.toJson(b.settings)) && a.handFov == b.handFov
                && a.handSway == b.handSway && a.handBobbing == b.handBobbing;
    }

    private static String uniqueName(String base) {
        String trimmed = base.length() > UserHandPreset.MAX_NAME_LENGTH - 3
                ? base.substring(0, UserHandPreset.MAX_NAME_LENGTH - 3).trim() : base;
        String name = trimmed;
        for (int i = 2; find(name) != null; i++) name = trimmed + " " + i;
        return name;
    }

    private static void save() {
        FILE.write(all());
    }

    private static void load() {
        presets = new ArrayList<>();
        List<UserHandPreset> loaded = FILE.read();
        if (loaded == null) return;
        for (UserHandPreset preset : loaded) {
            if (preset == null) continue;
            preset.repair();
            if (!preset.name.isEmpty() && find(preset.name) == null) presets.add(preset);
        }
    }
}
