package com.github.kdgaming0.scaleme.config;

import com.github.kdgaming0.scaleme.preset.UserHandPreset;
import com.github.kdgaming0.scaleme.preset.UserHandPresets;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import net.minecraft.network.chat.Component;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * Turns any mix of {@link SharePart}s into one line of text that can be pasted somewhere else, and back. The text is
 * {@code ScaleMe[Size,Hand]:} followed by base64 of gzipped JSON: a version, an optional name and each part under its
 * id. The bracketed label is only there for people; what a code holds is read from the JSON. A tab part holds only
 * the values changed from their defaults, and pasting it sets the rest of that tab to its defaults.
 */
public final class ShareCode {
    private static final Pattern CODE = Pattern.compile("ScaleMe\\[[A-Za-z,]*]:(.+)");
    private static final int VERSION = 1;
    private static final int MAX_CODE_LENGTH = 200_000;
    private static final int MAX_JSON_BYTES = 1024 * 1024;
    private static final String KEY = "scaleme.share.code.";
    private static final Gson GSON = new Gson();
    private static final Type PRESETS = new TypeToken<List<UserHandPreset>>() {
    }.getType();

    private ShareCode() {
    }

    public static String encode(String name, Collection<SharePart> parts) {
        JsonObject content = new JsonObject();
        for (SharePart part : SharePart.values()) {
            if (!parts.contains(part)) continue;
            if (part.isTab()) content.add(part.id, part.toJson(true));
            else if (part.currentCount() > 0) content.add(part.id, part.overrides() != null ? listJson(part.overrides()) : GSON.toJsonTree(UserHandPresets.all(), PRESETS));
        }
        return pack(UserHandPreset.cleanName(name), content);
    }

    public static <T extends OverrideList.Listed<E>, E extends OverrideEntry> String encode(OverrideLists.Kind<T, E> kind, List<T> overrides) {
        JsonObject content = new JsonObject();
        content.add(SharePart.of(kind).id, kind.list().toJson(overrides));
        return pack("", content);
    }

    private static <T extends OverrideList.Listed<E>, E extends OverrideEntry> JsonElement listJson(OverrideLists.Kind<T, E> kind) {
        return kind.list().toJson(kind.list().all());
    }

    private static String pack(String name, JsonObject content) {
        JsonObject root = new JsonObject();
        root.addProperty("version", VERSION);
        if (!name.isEmpty()) root.addProperty("name", name);
        root.add("parts", content);
        StringJoiner label = new StringJoiner(",", "ScaleMe[", "]:");
        for (String id : content.keySet()) label.add(Objects.requireNonNull(SharePart.byId(id)).label);

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(bytes)) {
            gzip.write(GSON.toJson(root).getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Writing to memory failed", e);
        }
        return label + Base64.getEncoder().encodeToString(bytes.toByteArray());
    }

    public static Contents read(String text) throws InvalidCodeException {
        String code = text == null ? "" : text.replaceAll("\\s+", "");
        Matcher matcher = CODE.matcher(code);
        if (!matcher.matches()) throw new InvalidCodeException(KEY + "not_a_code");
        if (code.length() > MAX_CODE_LENGTH) throw new InvalidCodeException(KEY + "too_long");
        JsonObject root;
        try {
            byte[] bytes = Base64.getDecoder().decode(matcher.group(1));
            root = JsonParser.parseString(readLimited(new GZIPInputStream(new ByteArrayInputStream(bytes)))).getAsJsonObject();
        } catch (Exception e) {
            throw new InvalidCodeException(KEY + "damaged");
        }
        try {
            if (root.get("version").getAsInt() > VERSION) throw new InvalidCodeException(KEY + "newer");
            String name = root.has("name") ? UserHandPreset.cleanName(root.get("name").getAsString()) : "";
            Map<SharePart, JsonElement> parts = new EnumMap<>(SharePart.class);
            Map<SharePart, Integer> counts = new EnumMap<>(SharePart.class);
            boolean unknown = false;
            for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject("parts").entrySet()) {
                SharePart part = SharePart.byId(entry.getKey());
                if (part == null) {
                    unknown = true;
                    continue;
                }
                int count = count(part, entry.getValue());
                if (count == 0 && !part.isTab()) continue;
                parts.put(part, entry.getValue());
                counts.put(part, count);
            }
            if (parts.isEmpty()) throw new InvalidCodeException(KEY + (unknown ? "newer" : "empty"));
            return new Contents(name, parts, counts);
        } catch (InvalidCodeException e) {
            throw e;
        } catch (Exception e) {
            throw new InvalidCodeException(KEY + "damaged");
        }
    }

    private static int count(SharePart part, JsonElement json) {
        if (part.isTab()) return part.fromJson(json.getAsJsonObject()).size();
        if (part.overrides() != null) return part.overrides().read(json).size();
        return presets(json).size();
    }

    private static List<UserHandPreset> presets(JsonElement json) {
        List<UserHandPreset> presets = new ArrayList<>();
        for (JsonElement element : json.getAsJsonArray()) {
            UserHandPreset preset = GSON.fromJson(element, UserHandPreset.class);
            if (preset == null) continue;
            preset.repair();
            if (preset.name.isEmpty()) preset.name = unnamed();
            presets.add(preset);
        }
        return presets;
    }

    private static String unnamed() {
        return Component.translatable(KEY + "unnamed").getString();
    }

    public static int apply(Contents contents, SharePart part, PasteBackup backup) {
        JsonElement json = contents.parts.get(part);
        if (json == null) return 0;
        backup.remember(part);
        if (part.isTab()) {
            part.write(part.fromJson(json.getAsJsonObject()), true);
            if (part == SharePart.HAND) {
                String name = contents.name.isEmpty() ? unnamed() : contents.name;
                addPreset(UserHandPreset.of(name, new HandSettings().loadFromConfig()), part, backup);
            }
            return 0;
        }
        if (part.overrides() != null) return addOverrides(part.overrides(), json);
        for (UserHandPreset preset : presets(json)) addPreset(preset, part, backup);
        return 0;
    }

    private static <T extends OverrideList.Listed<E>, E extends OverrideEntry> int addOverrides(OverrideLists.Kind<T, E> kind, JsonElement json) {
        return kind.list().addAll(kind.read(json));
    }

    private static void addPreset(UserHandPreset preset, SharePart part, PasteBackup backup) {
        if (UserHandPresets.addShared(preset) == preset) backup.addedPreset(part, preset.name);
    }

    private static String readLimited(InputStream in) throws IOException {
        try (in) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            while ((read = in.read(buffer)) > 0) {
                out.write(buffer, 0, read);
                if (out.size() > MAX_JSON_BYTES) throw new IOException("Too large");
            }
            return out.toString(StandardCharsets.UTF_8);
        }
    }

    public static final class Contents {
        private final String name;
        private final Map<SharePart, JsonElement> parts;
        private final Map<SharePart, Integer> counts;

        private Contents(String name, Map<SharePart, JsonElement> parts, Map<SharePart, Integer> counts) {
            this.name = name;
            this.parts = parts;
            this.counts = counts;
        }

        public String name() {
            return name;
        }

        public Set<SharePart> parts() {
            return parts.keySet();
        }

        public int count(SharePart part) {
            return counts.getOrDefault(part, 0);
        }
    }

    public static final class InvalidCodeException extends Exception {
        private final String key;

        InvalidCodeException(String key) {
            super(key);
            this.key = key;
        }

        public Component message() {
            return Component.translatable(key);
        }
    }
}
