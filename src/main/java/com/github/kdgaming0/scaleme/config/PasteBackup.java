package com.github.kdgaming0.scaleme.config;

import com.github.kdgaming0.scaleme.ScaleMe;
import com.github.kdgaming0.scaleme.preset.UserHandPreset;
import com.github.kdgaming0.scaleme.preset.UserHandPresets;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * What a paste replaced, so it can be put back: each replaced tab's values, each changed list as it was, and the
 * presets the paste added. The last kept paste is saved to {@code config/scaleme/before-paste.json}; there is only one.
 * Undoing a list puts the whole list back, so edits made to it after the paste are lost too.
 */
public final class PasteBackup {
    private static final String FILE = "before-paste";

    private final Map<SharePart, JsonElement> before = new EnumMap<>(SharePart.class);
    private final Map<SharePart, List<String>> addedPresets = new EnumMap<>(SharePart.class);
    private long time = System.currentTimeMillis();

    void remember(SharePart part) {
        if (before.containsKey(part)) return;
        if (part.isTab()) before.put(part, part.toJson(false));
        else if (part.overrides() != null) before.put(part, JsonParser.parseString(part.overrides().list().snapshot()));
        else before.put(part, new JsonArray());
    }

    void addedPreset(SharePart part, String name) {
        addedPresets.computeIfAbsent(part, key -> new ArrayList<>()).add(name);
    }

    public Set<SharePart> parts() {
        return before.keySet();
    }

    public long time() {
        return time;
    }

    public List<String> addedPresets() {
        List<String> all = new ArrayList<>();
        addedPresets.values().forEach(all::addAll);
        return all;
    }

    public void restore(SharePart part) {
        JsonElement json = before.remove(part);
        if (json == null) return;
        if (part.isTab()) part.write(part.fromJson(json.getAsJsonObject()), false);
        else if (part.overrides() != null) part.overrides().list().restore(json.toString());
        List<String> added = addedPresets.remove(part);
        if (added == null) return;
        for (String name : added) {
            UserHandPreset preset = UserHandPresets.find(name);
            if (preset != null) UserHandPresets.delete(preset);
        }
    }

    public void restoreAll() {
        for (SharePart part : List.copyOf(before.keySet())) restore(part);
    }

    public void keepOnly(Collection<SharePart> parts) {
        before.keySet().retainAll(parts);
        addedPresets.keySet().retainAll(parts);
        time = System.currentTimeMillis();
    }

    public boolean isEmpty() {
        return before.isEmpty();
    }

    public void save() {
        JsonObject root = new JsonObject();
        root.addProperty("time", time);
        JsonObject parts = new JsonObject();
        before.forEach((part, json) -> parts.add(part.id, json));
        root.add("parts", parts);
        JsonObject presets = new JsonObject();
        addedPresets.forEach((part, names) -> presets.add(part.id, JsonListFile.GSON.toJsonTree(names)));
        root.add("addedPresets", presets);
        try {
            Files.writeString(file(), JsonListFile.GSON.toJson(root), StandardCharsets.UTF_8);
        } catch (IOException e) {
            ScaleMe.LOGGER.error("Couldn't save the backup of the last paste", e);
        }
    }

    public static PasteBackup load() {
        Path file = file();
        if (!Files.exists(file)) return null;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
            PasteBackup backup = new PasteBackup();
            backup.time = root.get("time").getAsLong();
            for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject("parts").entrySet()) {
                SharePart part = SharePart.byId(entry.getKey());
                if (part != null) backup.before.put(part, entry.getValue());
            }
            for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject("addedPresets").entrySet()) {
                SharePart part = SharePart.byId(entry.getKey());
                if (part == null) continue;
                for (JsonElement name : entry.getValue().getAsJsonArray()) backup.addedPreset(part, name.getAsString());
            }
            return backup.isEmpty() ? null : backup;
        } catch (IOException | RuntimeException e) {
            ScaleMe.LOGGER.error("Couldn't read {}, keeping the file as {}.broken", file.getFileName(), file.getFileName(), e);
            try {
                Files.move(file, file.resolveSibling(file.getFileName() + ".broken"), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException moveError) {
                ScaleMe.LOGGER.error("Couldn't move the broken paste backup", moveError);
            }
            return null;
        }
    }

    public static boolean exists() {
        return Files.exists(file());
    }

    public static void delete() {
        try {
            Files.deleteIfExists(file());
        } catch (IOException e) {
            ScaleMe.LOGGER.error("Couldn't delete the backup of the last paste", e);
        }
    }

    private static Path file() {
        return ConfigFiles.file(FILE);
    }
}
