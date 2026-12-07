package com.github.kdgaming0.scaleme.gui;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.config.override.ItemOverride;
import com.github.kdgaming0.scaleme.config.override.ItemOverrides;
import com.github.kdgaming0.scaleme.config.override.MobOverride;
import com.github.kdgaming0.scaleme.config.override.OverrideLists;
import com.github.kdgaming0.scaleme.config.override.OverrideEntry;
import com.github.kdgaming0.scaleme.config.override.OverrideList;
import com.github.kdgaming0.scaleme.config.override.PlayerOverride;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * What the menu needs to know about item, entity or player overrides to list and edit them with the same rows. Each
 * kind keeps its own lang keys under {@link #key}.
 */
public final class OverrideKind<T extends OverrideList.Listed<E>, E extends OverrideEntry> {
    public static final OverrideKind<ItemOverride, ItemOverride.Entry> ITEMS = new OverrideKind<>(OverrideLists.ITEMS,
            "scaleme.screen.override.", ItemOverrideDisplay::icon, ItemOverrideDisplay::describe,
            ItemOverrides::fromMain, ScaleMeScreen::openOverride);
    public static final OverrideKind<MobOverride, MobOverride.Entry> MOBS = new OverrideKind<>(OverrideLists.MOBS,
            "scaleme.screen.mob_override.", MobOverrideDisplay::icon, MobOverrideDisplay::describe,
            MobOverride::new, ScaleMeScreen::openMobOverride);
    public static final OverrideKind<PlayerOverride, PlayerOverride.Entry> PLAYERS = new OverrideKind<>(OverrideLists.PLAYERS,
            "scaleme.screen.player_override.", entry -> new ItemStack(entry.type == PlayerOverride.Type.PARTY ? Items.CAKE
                    : entry.regex ? Items.NAME_TAG : Items.PLAYER_HEAD),
            entry -> Component.translatable("scaleme.screen.player_override.entry.party"), PlayerOverride::new,
            ScaleMeScreen::openPlayerOverride);

    public final OverrideList<T, E> code;
    public final String key;
    private final Function<E, ItemStack> icon;
    // Entries other than names, which every kind describes alike.
    private final Function<E, Component> describe;
    private final Supplier<T> blank;
    private final BiConsumer<ScaleMeScreen, T> open;

    private OverrideKind(OverrideList<T, E> code, String key, Function<E, ItemStack> icon, Function<E, Component> describe,
                         Supplier<T> blank, BiConsumer<ScaleMeScreen, T> open) {
        this.code = code;
        this.key = key;
        this.icon = icon;
        this.describe = describe;
        this.blank = blank;
        this.open = open;
    }

    public OverrideList<T, E> list() {
        return code;
    }

    public Component text(String name) {
        return Component.translatable(key + name);
    }

    public ItemStack icon(E entry) {
        return icon.apply(entry);
    }

    public Component describe(E entry) {
        if (!entry.isName()) return describe.apply(entry);
        return Component.translatable(key + (entry.regex ? "entry.regex" : "entry.name"), entry.value);
    }

    public T create() {
        return list().add(blank.get(), text("new_name").getString());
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
