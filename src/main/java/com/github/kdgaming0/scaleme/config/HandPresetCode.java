package com.github.kdgaming0.scaleme.config;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.network.chat.Component;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * Turns a hand preset into a line of text that can be pasted somewhere else, and back. The text is {@link #PREFIX}
 * followed by base64 of gzipped JSON, in the same format as the presets file plus a version.
 */
public final class HandPresetCode {
    public static final String PREFIX = "SM1:";
    private static final int VERSION = 1;
    private static final String VERSION_KEY = "version";
    private static final int MAX_CODE_LENGTH = 20_000;
    private static final int MAX_JSON_BYTES = 64 * 1024;
    private static final String KEY = "scaleme.preset.code.";
    private static final Gson GSON = new Gson();

    private HandPresetCode() {
    }

    public static String encode(UserHandPreset preset) {
        JsonObject root = GSON.toJsonTree(preset).getAsJsonObject();
        root.addProperty(VERSION_KEY, VERSION);
        return pack(PREFIX, root);
    }

    static String pack(String prefix, JsonObject root) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(bytes)) {
            gzip.write(GSON.toJson(root).getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Writing to memory failed", e);
        }
        return prefix + Base64.getEncoder().encodeToString(bytes.toByteArray());
    }

    /**
     * Reads the JSON object out of a code that has already been checked to start with {@code prefix}.
     *
     * @throws InvalidCodeException with the {@code keyPrefix} reason "too_long" or "damaged"
     */
    static JsonObject unpack(String code, String prefix, String keyPrefix, int maxCodeLength, int maxJsonBytes) throws InvalidCodeException {
        if (code.length() > maxCodeLength) throw new InvalidCodeException(keyPrefix + "too_long");
        try {
            byte[] bytes = Base64.getDecoder().decode(code.substring(prefix.length()));
            return JsonParser.parseString(readLimited(new GZIPInputStream(new ByteArrayInputStream(bytes)), maxJsonBytes)).getAsJsonObject();
        } catch (Exception e) {
            throw new InvalidCodeException(keyPrefix + "damaged");
        }
    }

    // Chat apps can wrap long lines, so whitespace anywhere is ignored.
    static String clean(String text) {
        return text == null ? "" : text.replaceAll("\\s+", "");
    }

    /**
     * Reads a code. Missing settings get their defaults and every value is kept within the menu's range, so an edited
     * code can't produce settings the menu couldn't.
     *
     * @throws InvalidCodeException with a message that can be shown to the player
     */
    public static UserHandPreset decode(String text) throws InvalidCodeException {
        String code = clean(text);
        if (!code.startsWith(PREFIX)) {
            if (code.startsWith(OverrideCode.PREFIX)) throw new InvalidCodeException(KEY + "override_code");
            throw new InvalidCodeException(KEY + (code.matches("SM\\d+:.*") ? "newer" : "not_a_code"));
        }
        JsonObject root = unpack(code, PREFIX, KEY, MAX_CODE_LENGTH, MAX_JSON_BYTES);
        UserHandPreset preset;
        try {
            if (root.has(VERSION_KEY) && root.get(VERSION_KEY).getAsInt() > VERSION) throw new InvalidCodeException(KEY + "newer");
            preset = GSON.fromJson(root, UserHandPreset.class);
        } catch (InvalidCodeException e) {
            throw e;
        } catch (Exception e) {
            throw new InvalidCodeException(KEY + "damaged");
        }
        if (preset == null) throw new InvalidCodeException(KEY + "damaged");
        preset.repair();
        if (preset.name.isEmpty()) preset.name = Component.translatable(KEY + "unnamed").getString();
        return preset;
    }

    private static String readLimited(InputStream in, int maxBytes) throws IOException {
        try (in) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            while ((read = in.read(buffer)) > 0) {
                out.write(buffer, 0, read);
                if (out.size() > maxBytes) throw new IOException("Too large");
            }
            return out.toString(StandardCharsets.UTF_8);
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
