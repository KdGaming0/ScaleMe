package com.github.kdgaming0.scaleme.config.override;

import com.github.kdgaming0.scaleme.config.JsonListFile;
import com.github.kdgaming0.scaleme.util.ScaleGates;
import com.google.gson.Gson;
import com.google.gson.JsonElement;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * A list of overrides saved to its own file, with the edits every kind of override shares. Call {@link #changed()}
 * after editing entries, order or the on/off switch.
 */
public final class OverrideList<T extends OverrideList.Listed<E>, E extends OverrideEntry> {
    private static final Gson GSON = JsonListFile.GSON;

    /**
     * What every override has. Gson reads and writes these fields with each override's own, so they are the file format.
     */
    public abstract static class Listed<E extends OverrideEntry> {
        public String name = "";
        public boolean enabled = true;
        public List<E> entries = new ArrayList<>();

        public String name() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public boolean enabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public List<E> entries() {
            return entries;
        }
    }

    private final String kind;
    private final Type listType;
    private final JsonListFile<T> file;
    private final Consumer<T> fillMissing;
    private final Consumer<T> shareRepair;
    private List<T> overrides;
    private int revision;

    /**
     * @param kind        names the file and the log messages, such as "item"
     * @param fillMissing repairs an override read from a hand-edited file. It must leave the entries a list, which
     *                    is cleaned after it
     */
    public OverrideList(String kind, Type listType, Consumer<T> fillMissing) {
        this(kind, listType, fillMissing, override -> {
        });
    }

    /**
     * @param shareRepair further repairs an override read from a share code, which may come from another version
     */
    public OverrideList(String kind, Type listType, Consumer<T> fillMissing, Consumer<T> shareRepair) {
        this.kind = kind;
        this.listType = listType;
        this.file = new JsonListFile<>(kind + "-overrides", listType);
        this.fillMissing = fillMissing;
        this.shareRepair = shareRepair;
    }

    public List<T> all() {
        if (overrides == null) load();
        return overrides;
    }

    public void changed() {
        revision++;
        ScaleGates.refresh();
    }

    public int revision() {
        return revision;
    }

    public String snapshot() {
        return GSON.toJson(all(), listType);
    }

    public void restore(String snapshot) {
        overrides = GSON.fromJson(snapshot, listType);
        changed();
    }

    public String kind() {
        return kind;
    }

    public JsonElement toJson(List<T> list) {
        return GSON.toJsonTree(list, listType);
    }

    List<T> fromJson(JsonElement json) {
        return repair(GSON.fromJson(json, listType));
    }

    public List<T> read(JsonElement json) {
        List<T> overrides = fromJson(json);
        for (T override : overrides) {
            shareRepair.accept(override);
            override.entries().removeIf(entry -> entry.hasText() && entry.value.trim().isEmpty());
        }
        return overrides;
    }

    private List<T> repair(List<T> list) {
        if (list == null) return new ArrayList<>();
        list.removeIf(Objects::isNull);
        for (T override : list) {
            fillMissing.accept(override);
            // Gson reads an entry type it doesn't know as null.
            override.entries().removeIf(entry -> entry == null || entry.kind() == null);
            for (E entry : override.entries()) {
                if (entry.value == null) entry.value = "";
            }
        }
        return list;
    }

    public int addAll(List<T> added) {
        int dropped = 0;
        for (T override : added) {
            int before = override.entries().size();
            override.entries().removeIf(entry -> ownerOf(entry, override) != null);
            dropped += before - override.entries().size();
            all().add(override);
        }
        changed();
        return dropped;
    }

    public void save() {
        file.write(all());
    }

    public boolean has(T override, OverrideEntry entry) {
        for (OverrideEntry existing : override.entries()) {
            if (existing.sameAs(entry)) return true;
        }
        return false;
    }

    /**
     * The other override holding this entry. Name entries can be shared, so they have no owner.
     */
    public T ownerOf(OverrideEntry entry, T except) {
        if (entry.isName()) return null;
        for (T override : all()) {
            if (override != except && has(override, entry)) return override;
        }
        return null;
    }

    /**
     * Adds the entry, taking it away from the override that had it.
     *
     * @return the override it was taken from, or null
     */
    public T addEntry(T override, E entry) {
        if (has(override, entry)) return null;
        T owner = ownerOf(entry, override);
        if (owner != null) owner.entries().removeIf(existing -> existing.sameAs(entry));
        override.entries().add(entry);
        changed();
        return owner;
    }

    public T add(T override, String name) {
        override.setName(uniqueName(name));
        all().add(override);
        changed();
        return override;
    }

    public void delete(T override) {
        all().remove(override);
        changed();
    }

    public void move(T override, int direction) {
        List<T> list = all();
        int from = list.indexOf(override);
        int to = from + direction;
        if (from < 0 || to < 0 || to >= list.size()) return;
        list.set(from, list.get(to));
        list.set(to, override);
        changed();
    }

    public String uniqueName(String base) {
        String name = base;
        for (int i = 2; nameTaken(name); i++) name = base + " " + i;
        return name;
    }

    private boolean nameTaken(String name) {
        for (T override : all()) {
            if (override.name().equals(name)) return true;
        }
        return false;
    }

    private void load() {
        overrides = new ArrayList<>();
        revision++;
        overrides = repair(file.read());
    }
}
