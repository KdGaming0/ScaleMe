package com.github.kdgaming0.scaleme.config;

import com.github.kdgaming0.scaleme.util.HandOverrides;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
//? if >=1.21
import net.minecraft.core.component.DataComponents;

import java.util.ArrayList;
import java.util.List;

public final class ItemOverride implements OverrideList.Listed<ItemOverride.Entry> {
    public String name = "";
    public boolean enabled = true;
    public List<Entry> entries = new ArrayList<>();
    public HandSettings settings = new HandSettings();

    public ItemOverride() {
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public void setName(String name) {
        this.name = name;
    }

    @Override
    public boolean enabled() {
        return enabled;
    }

    @Override
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public List<Entry> entries() {
        return entries;
    }

    public ItemOverride(String name, boolean enabled, HandSettings settings, Entry... entries) {
        this.name = name;
        this.enabled = enabled;
        this.settings = settings;
        this.entries = new ArrayList<>(List.of(entries));
    }

    public static final class Entry extends OverrideEntry {
        public Type type = Type.NAME;

        public Entry() {
        }

        public Entry(Type type, String value) {
            this.type = type;
            this.value = value;
        }

        // A renamed item is matched by its name, any other by its id.
        public static Entry of(ItemStack item) {
            //? if >=1.21 {
            boolean renamed = item.has(DataComponents.CUSTOM_NAME);
            //?} else
            //boolean renamed = item.hasCustomHoverName();
            return renamed ? new Entry(Type.NAME, HandOverrides.plainName(item))
                    : new Entry(Type.ITEM, BuiltInRegistries.ITEM.getKey(item.getItem()).toString());
        }

        public static Entry regex(String value) {
            Entry entry = new Entry(Type.NAME, value);
            entry.regex = true;
            return entry;
        }

        @Override
        public Type kind() {
            return type;
        }

        @Override
        public boolean isName() {
            return type == Type.NAME;
        }
    }

    public enum Type {
        GROUP,
        ITEM,
        NAME
    }
}
