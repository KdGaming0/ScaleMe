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
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(bytes)) {
            gzip.write(GSON.toJson(root).getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Writing to memory failed", e);
        }
        return PREFIX + Base64.getEncoder().encodeToString(bytes.toByteArray());
    }

    /**
     * Reads a code. Missing settings get their defaults and every value is kept within the menu's range, so an edited
     * code can't produce settings the menu couldn't.
     *
     * @throws InvalidCodeException with a message that can be shown to the player
     */
    public static UserHandPreset decode(String text) throws InvalidCodeException {
        // Chat apps can wrap long lines, so whitespace anywhere is ignored.
        String code = text == null ? "" : text.replaceAll("\\s+", "");
        if (!code.startsWith(PREFIX)) {
            throw new InvalidCodeException(code.matches("SM\\d+:.*") ? "newer" : "not_a_code");
        }
        if (code.length() > MAX_CODE_LENGTH) throw new InvalidCodeException("too_long");

        JsonObject root;
        try {
            byte[] bytes = Base64.getDecoder().decode(code.substring(PREFIX.length()));
            root = JsonParser.parseString(readLimited(new GZIPInputStream(new ByteArrayInputStream(bytes)))).getAsJsonObject();
        } catch (Exception e) {
            throw new InvalidCodeException("damaged");
        }
        UserHandPreset preset;
        try {
            if (root.has(VERSION_KEY) && root.get(VERSION_KEY).getAsInt() > VERSION) throw new InvalidCodeException("newer");
            preset = GSON.fromJson(root, UserHandPreset.class);
        } catch (InvalidCodeException e) {
            throw e;
        } catch (Exception e) {
            throw new InvalidCodeException("damaged");
        }
        if (preset == null) throw new InvalidCodeException("damaged");
        preset.repair();
        if (preset.name.isEmpty()) preset.name = Component.translatable(KEY + "unnamed").getString();
        return preset;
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

    public static final class InvalidCodeException extends Exception {
        private final String reason;

        InvalidCodeException(String reason) {
            super(reason);
            this.reason = reason;
        }

        public Component message() {
            return Component.translatable(KEY + reason);
        }
    }
}
