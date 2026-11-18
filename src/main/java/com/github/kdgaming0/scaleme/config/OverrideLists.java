package com.github.kdgaming0.scaleme.config;

import com.google.gson.JsonElement;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class OverrideLists {
    public static final Kind<ItemOverride, ItemOverride.Entry> ITEMS = new Kind<>(ItemOverrides::list, override -> override.settings.repair());
    public static final Kind<MobOverride, MobOverride.Entry> MOBS = new Kind<>(MobOverrides::list, override -> {
    });
    public static final Kind<PlayerOverride, PlayerOverride.Entry> PLAYERS = new Kind<>(PlayerOverrides::list, override -> {
    });
    public static final List<Kind<?, ?>> ALL = List.of(ITEMS, MOBS, PLAYERS);

    private OverrideLists() {
    }

    public static final class Kind<T extends OverrideList.Listed<E>, E extends OverrideEntry> {
        private final Supplier<OverrideList<T, E>> list;
        private final Consumer<T> repair;

        private Kind(Supplier<OverrideList<T, E>> list, Consumer<T> repair) {
            this.list = list;
            this.repair = repair;
        }

        public OverrideList<T, E> list() {
            return list.get();
        }

        List<T> read(JsonElement json) {
            List<T> overrides = list().fromJson(json);
            for (T override : overrides) {
                repair.accept(override);
                override.entries().removeIf(entry -> entry.value.trim().isEmpty());
            }
            return overrides;
        }
    }
}
