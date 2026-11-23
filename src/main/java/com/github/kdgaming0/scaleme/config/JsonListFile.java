package com.github.kdgaming0.scaleme.config;

import com.github.kdgaming0.scaleme.ScaleMe;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

public final class JsonListFile<T> {
    public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final String name;
    private final Type listType;

    /**
     * @param name names the file
     */
    public JsonListFile(String name, Type listType) {
        this.name = name;
        this.listType = listType;
    }

    /**
     * @return the list as written, which a hand-edited file can leave with nulls in it, or null when there is no file
     * or it can't be read
     */
    public List<T> read() {
        Path file = file();
        if (!Files.exists(file)) return null;
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            return GSON.fromJson(reader, listType);
        } catch (IOException | JsonParseException e) {
            keepBroken(file, what(), e);
            return null;
        }
    }

    // Keeps an unreadable file as .broken, so the next save doesn't overwrite what the player may want back.
    static void keepBroken(Path file, String what, Exception error) {
        ScaleMe.LOGGER.error("Couldn't read {}, keeping the file as {}.broken", what, file.getFileName(), error);
        try {
            Files.move(file, file.resolveSibling(file.getFileName() + ".broken"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException moveError) {
            ScaleMe.LOGGER.error("Couldn't move the broken {} file", what, moveError);
        }
    }

    public void write(List<T> list) {
        try (Writer writer = Files.newBufferedWriter(file(), StandardCharsets.UTF_8)) {
            GSON.toJson(list, listType, writer);
        } catch (IOException e) {
            ScaleMe.LOGGER.error("Couldn't save {}", what(), e);
        }
    }

    private String what() {
        return name.replace('-', ' ');
    }

    private Path file() {
        return ConfigFiles.file(name);
    }
}
