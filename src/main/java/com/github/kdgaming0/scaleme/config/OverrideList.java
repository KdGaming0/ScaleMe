package com.github.kdgaming0.scaleme.config;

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
     * What every override has, read through methods so Gson keeps the fields as the file format.
     */
    public interface Listed<E extends OverrideEntry> {
        String name();

        void setName(String name);

        boolean enabled();

        void setEnabled(boolean enabled);

        List<E> entries();
    }

    private final String kind;
    private final Type listType;
    private final JsonListFile<T> file;
    private final Consumer<T> fillMissing;
    private List<T> overrides;
    private int revision;

    /**
     * @param kind        names the file and the log messages, such as "item"
     * @param fillMissing repairs an override read from a hand-edited file. It must leave the entries a list, which
     *                    is cleaned after it
     */
    public OverrideList(String kind, Type listType, Consumer<T> fillMissing) {
        this.kind = kind;
        this.listType = listType;
        this.file = new JsonListFile<>(kind + "-overrides", listType);
        this.fillMissing = fillMissing;
    }

    public List<T> all() {
        if (overrides == null) load();
        return overrides;
    }

    public void changed() {
        revision++;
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

    JsonElement toJson(List<T> list) {
        return GSON.toJsonTree(list, listType);
    }

    List<T> fromJson(JsonElement json) {
        return repair(GSON.fromJson(json, listType));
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
        changed();
        overrides = repair(file.read());
    }
}
