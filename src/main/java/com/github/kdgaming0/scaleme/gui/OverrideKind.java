package com.github.kdgaming0.scaleme.gui;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.config.ItemOverride;
import com.github.kdgaming0.scaleme.config.MobOverride;
import com.github.kdgaming0.scaleme.config.OverrideCode;
import com.github.kdgaming0.scaleme.config.OverrideEntry;
import com.github.kdgaming0.scaleme.config.OverrideList;
import com.github.kdgaming0.scaleme.config.PlayerOverride;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * What the menu needs to know about item, entity or player overrides to list and edit them with the same rows. Each
 * kind keeps its own lang keys under {@link #key}.
 */
public final class OverrideKind<T extends OverrideList.Listed<E>, E extends OverrideEntry> {
    public static final OverrideKind<ItemOverride, ItemOverride.Entry> ITEMS = new OverrideKind<>(OverrideCode.Kind.ITEMS,
            "scaleme.screen.override.", OverrideActions::icon, OverrideActions::describe,
            () -> OverrideActions.create(ItemStack.EMPTY), ScaleMeScreen::openOverride);
    public static final OverrideKind<MobOverride, MobOverride.Entry> MOBS = new OverrideKind<>(OverrideCode.Kind.MOBS,
            "scaleme.screen.mob_override.", MobOverrideActions::icon, MobOverrideActions::describe,
            MobOverrideActions::create, ScaleMeScreen::openMobOverride);
    public static final OverrideKind<PlayerOverride, PlayerOverride.Entry> PLAYERS = new OverrideKind<>(OverrideCode.Kind.PLAYERS,
            "scaleme.screen.player_override.", PlayerOverrideActions::icon, PlayerOverrideActions::describe,
            PlayerOverrideActions::create, ScaleMeScreen::openPlayerOverride);

    public final OverrideCode.Kind<T, E> code;
    public final String key;
    private final Function<E, ItemStack> icon;
    private final Function<E, Component> describe;
    private final Supplier<T> create;
    private final BiConsumer<ScaleMeScreen, T> open;

    private OverrideKind(OverrideCode.Kind<T, E> code, String key, Function<E, ItemStack> icon, Function<E, Component> describe,
                         Supplier<T> create, BiConsumer<ScaleMeScreen, T> open) {
        this.code = code;
        this.key = key;
        this.icon = icon;
        this.describe = describe;
        this.create = create;
        this.open = open;
    }

    public OverrideList<T, E> list() {
        return code.list();
    }

    public Component text(String name) {
        return Component.translatable(key + name);
    }

    public ItemStack icon(E entry) {
        return icon.apply(entry);
    }

    public Component describe(E entry) {
        return describe.apply(entry);
    }

    public T create() {
        return create.get();
    }

    public void open(ScaleMeScreen screen, T override) {
        open.accept(screen, override);
    }

    public Component displayName(T override) {
        return override.name().isBlank() ? text("unnamed") : Component.literal(override.name());
    }

    public Component summary(T override) {
        if (override.entries().isEmpty()) return text("summary.empty");
        MutableComponent text = Component.translatable(key + "summary");
        for (E entry : override.entries()) text.append(CommonComponents.NEW_LINE).append(describe(entry));
        return text;
    }
}
//?}
