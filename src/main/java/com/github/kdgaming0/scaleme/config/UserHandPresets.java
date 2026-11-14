package com.github.kdgaming0.scaleme.config;

import com.github.kdgaming0.scaleme.ScaleMe;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * The player's own hand presets, saved to their own file as soon as they change. Names are unique, ignoring case.
 */
public final class UserHandPresets {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type LIST_TYPE = new TypeToken<List<UserHandPreset>>() {
    }.getType();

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
        return GSON.toJson(a.settings).equals(GSON.toJson(b.settings)) && a.handFov == b.handFov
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
        try (Writer writer = Files.newBufferedWriter(file(), StandardCharsets.UTF_8)) {
            GSON.toJson(all(), LIST_TYPE, writer);
        } catch (IOException e) {
            ScaleMe.LOGGER.error("Couldn't save hand presets", e);
        }
    }

    private static void load() {
        presets = new ArrayList<>();
        Path file = file();
        if (!Files.exists(file)) return;
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            List<UserHandPreset> loaded = GSON.fromJson(reader, LIST_TYPE);
            if (loaded == null) return;
            loaded.removeIf(Objects::isNull);
            for (UserHandPreset preset : loaded) {
                preset.repair();
                if (!preset.name.isEmpty() && find(preset.name) == null) presets.add(preset);
            }
        } catch (IOException | JsonParseException e) {
            ScaleMe.LOGGER.error("Couldn't read hand presets, keeping the file as {}.broken", file.getFileName(), e);
            try {
                Files.move(file, file.resolveSibling(file.getFileName() + ".broken"), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException moveError) {
                ScaleMe.LOGGER.error("Couldn't move the broken hand presets file", moveError);
            }
        }
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve(ScaleMe.MOD_ID + "-hand-presets.json");
    }
}
