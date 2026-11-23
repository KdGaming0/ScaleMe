package com.github.kdgaming0.scaleme.config.override;

import java.util.List;

public final class OverrideLists {
    public static final OverrideList<ItemOverride, ItemOverride.Entry> ITEMS = ItemOverrides.list();
    public static final OverrideList<MobOverride, MobOverride.Entry> MOBS = MobOverrides.list();
    public static final OverrideList<PlayerOverride, PlayerOverride.Entry> PLAYERS = PlayerOverrides.list();
    public static final List<OverrideList<?, ?>> ALL = List.of(ITEMS, MOBS, PLAYERS);

    private OverrideLists() {
    }
}
