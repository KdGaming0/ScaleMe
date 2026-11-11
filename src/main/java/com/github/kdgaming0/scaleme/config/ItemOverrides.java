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
import java.util.Objects;

public final class ItemOverrides {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type LIST_TYPE = new TypeToken<List<ItemOverride>>() {
    }.getType();

    private static List<ItemOverride> overrides;
    private static int revision;

    private ItemOverrides() {
    }

    public static List<ItemOverride> all() {
        if (overrides == null) load();
        return overrides;
    }

    public static void changed() {
        revision++;
    }

    public static int revision() {
        return revision;
    }

    public static String snapshot() {
        return GSON.toJson(all(), LIST_TYPE);
    }

    public static void restore(String snapshot) {
        overrides = GSON.fromJson(snapshot, LIST_TYPE);
        changed();
    }

    public static void save() {
        try (Writer writer = Files.newBufferedWriter(file(), StandardCharsets.UTF_8)) {
            GSON.toJson(all(), LIST_TYPE, writer);
        } catch (IOException e) {
            ScaleMe.LOGGER.error("Couldn't save item overrides", e);
        }
    }

    private static void load() {
        overrides = new ArrayList<>();
        changed();
        Path file = file();
        if (!Files.exists(file)) return;
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            List<ItemOverride> loaded = GSON.fromJson(reader, LIST_TYPE);
            if (loaded == null) return;
            loaded.removeIf(Objects::isNull);
            loaded.forEach(ItemOverrides::fillMissing);
            overrides = loaded;
        } catch (IOException | JsonParseException e) {
            ScaleMe.LOGGER.error("Couldn't read item overrides, keeping the file as {}.broken", file.getFileName(), e);
            try {
                Files.move(file, file.resolveSibling(file.getFileName() + ".broken"), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException moveError) {
                ScaleMe.LOGGER.error("Couldn't move the broken item overrides file", moveError);
            }
        }
    }

    // Leave fields missing from a hand-edited file null.
    private static void fillMissing(ItemOverride override) {
        if (override.name == null) override.name = "";
        if (override.entries == null) override.entries = new ArrayList<>();
        override.entries.removeIf(Objects::isNull);
        override.entries.forEach(entry -> {
            if (entry.value == null) entry.value = "";
        });
        if (override.settings == null) override.settings = new HandSettings();
        override.settings.fillMissing();
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve(ScaleMe.MOD_ID + "-item-overrides.json");
    }
}
