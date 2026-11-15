package com.github.kdgaming0.scaleme.config;

import com.google.gson.JsonObject;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Turns item, entity or player overrides into a line of text that can be pasted somewhere else, and back. The text is
 * {@link #PREFIX} followed by base64 of gzipped JSON: the overrides in the same format as their file, their kind and a
 * version. One code holds a whole list or a single override.
 */
public final class OverrideCode {
    public static final String PREFIX = "SMO1:";
    private static final int VERSION = 1;
    private static final int MAX_CODE_LENGTH = 200_000;
    private static final int MAX_JSON_BYTES = 1024 * 1024;
    private static final String KEY = "scaleme.override_code.";

    private OverrideCode() {
    }

    public static final class Kind<T extends OverrideList.Listed<E>, E extends OverrideEntry> {
        public static final Kind<ItemOverride, ItemOverride.Entry> ITEMS = new Kind<>(ItemOverrides::list, override -> override.settings.repair());
        public static final Kind<MobOverride, MobOverride.Entry> MOBS = new Kind<>(MobOverrides::list, override -> {
        });
        public static final Kind<PlayerOverride, PlayerOverride.Entry> PLAYERS = new Kind<>(PlayerOverrides::list, override -> {
        });
        public static final List<Kind<?, ?>> ALL = List.of(ITEMS, MOBS, PLAYERS);

        private final Supplier<OverrideList<T, E>> list;
        private final Consumer<T> repair;

        private Kind(Supplier<OverrideList<T, E>> list, Consumer<T> repair) {
            this.list = list;
            this.repair = repair;
        }

        public OverrideList<T, E> list() {
            return list.get();
        }

        String id() {
            return list().kind();
        }
    }

    public static <T extends OverrideList.Listed<E>, E extends OverrideEntry> String encode(Kind<T, E> kind, List<T> overrides) {
        JsonObject root = new JsonObject();
        root.addProperty("version", VERSION);
        root.addProperty("kind", kind.id());
        root.add("overrides", kind.list().toJson(overrides));
        return HandPresetCode.pack(PREFIX, root);
    }

    /**
     * Reads a code. Missing settings get their defaults, every value is kept within the menu's range and blank entries
     * are dropped, so an edited code can't produce overrides the menu couldn't.
     *
     * @throws HandPresetCode.InvalidCodeException with a message that can be shown to the player
     */
    public static <T extends OverrideList.Listed<E>, E extends OverrideEntry> List<T> decode(Kind<T, E> kind, String text) throws HandPresetCode.InvalidCodeException {
        String code = HandPresetCode.clean(text);
        if (!code.startsWith(PREFIX)) {
            if (code.startsWith(HandPresetCode.PREFIX)) throw new HandPresetCode.InvalidCodeException(KEY + "preset_code");
            throw new HandPresetCode.InvalidCodeException(KEY + (code.matches("SMO\\d+:.*") ? "newer" : "not_a_code"));
        }
        JsonObject root = HandPresetCode.unpack(code, PREFIX, KEY, MAX_CODE_LENGTH, MAX_JSON_BYTES);
        List<T> overrides;
        try {
            if (root.get("version").getAsInt() > VERSION) throw new HandPresetCode.InvalidCodeException(KEY + "newer");
            String id = root.get("kind").getAsString();
            if (!id.equals(kind.id())) {
                boolean known = Kind.ALL.stream().anyMatch(other -> other.id().equals(id));
                throw new HandPresetCode.InvalidCodeException(KEY + (known ? "wrong_kind." + id : "damaged"));
            }
            overrides = kind.list().fromJson(root.get("overrides"));
        } catch (HandPresetCode.InvalidCodeException e) {
            throw e;
        } catch (Exception e) {
            throw new HandPresetCode.InvalidCodeException(KEY + "damaged");
        }
        for (T override : overrides) {
            kind.repair.accept(override);
            override.entries().removeIf(entry -> entry.value.trim().isEmpty());
        }
        if (overrides.isEmpty()) throw new HandPresetCode.InvalidCodeException(KEY + "empty");
        return overrides;
    }
}
