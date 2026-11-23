package com.github.kdgaming0.scaleme.config.override;

import com.github.kdgaming0.scaleme.config.HandSettings;
import com.github.kdgaming0.scaleme.util.HandOverrides;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

//? if >=1.21
import net.minecraft.core.component.DataComponents;

public final class ItemOverride extends OverrideList.Listed<ItemOverride.Entry> {
    public HandSettings settings = new HandSettings();

    public ItemOverride() {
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
    }

    public enum Type {
        GROUP,
        ITEM,
        NAME
    }
}
