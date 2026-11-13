package com.github.kdgaming0.scaleme.gui;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.config.HandSettings;
import com.github.kdgaming0.scaleme.config.ItemOverride;
import com.github.kdgaming0.scaleme.config.ItemOverride.Entry;
import com.github.kdgaming0.scaleme.config.ItemOverride.Type;
import com.github.kdgaming0.scaleme.config.ItemOverrides;
import com.github.kdgaming0.scaleme.util.HandOverrides;
import com.github.kdgaming0.scaleme.util.ItemGroup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;


public final class OverrideActions {
    private static final String KEY = "scaleme.screen.override.";

    private OverrideActions() {
    }

    /**
     * Adds an override that starts as a copy of the main settings, so nothing looks different until it is changed.
     *
     * @param item the item it is for, which names it and becomes its first entry; empty for a blank override
     */
    public static ItemOverride create(ItemStack item) {
        ItemOverride override = new ItemOverride();
        override.settings = new HandSettings().loadFromConfig();
        if (item.isEmpty()) {
            override.name = uniqueName(Component.translatable(KEY + "new_name").getString());
        } else {
            override.name = uniqueName(HandOverrides.plainName(item));
            override.entries.add(entryFor(item));
        }
        ItemOverrides.all().add(override);
        ItemOverrides.changed();
        return override;
    }

    public static Entry entryFor(ItemStack item) {
        if (item.has(DataComponents.CUSTOM_NAME)) return new Entry(Type.NAME, HandOverrides.plainName(item));
        return new Entry(Type.ITEM, BuiltInRegistries.ITEM.getKey(item.getItem()).toString());
    }

    public static boolean has(ItemOverride override, Entry entry) {
        return ItemOverrides.list().has(override, entry);
    }

    public static ItemOverride ownerOf(Entry entry, ItemOverride except) {
        return ItemOverrides.list().ownerOf(entry, except);
    }

    public static ItemOverride addEntry(ItemOverride override, Entry entry) {
        return ItemOverrides.list().addEntry(override, entry);
    }

    public static void delete(ItemOverride override) {
        ItemOverrides.list().delete(override);
    }

    public static void move(ItemOverride override, int direction) {
        ItemOverrides.list().move(override, direction);
    }

    public static Component displayName(ItemOverride override) {
        return override.name.isBlank() ? Component.translatable(KEY + "unnamed") : Component.literal(override.name);
    }

    public static ItemStack icon(Entry entry) {
        return switch (entry.type) {
            case GROUP -> {
                ItemGroup group = ItemGroup.byId(entry.value);
                yield group == null ? ItemStack.EMPTY : new ItemStack(group.icon());
            }
            case ITEM -> {
                Identifier id = Identifier.tryParse(entry.value);
                yield id == null ? ItemStack.EMPTY : new ItemStack(BuiltInRegistries.ITEM.getValue(id));
            }
            default -> new ItemStack(Items.NAME_TAG);
        };
    }

    public static Component describe(Entry entry) {
        return switch (entry.type) {
            case GROUP -> {
                ItemGroup group = ItemGroup.byId(entry.value);
                yield group == null ? Component.literal(entry.value) : Component.translatable(group.translationKey());
            }
            case ITEM -> {
                ItemStack icon = icon(entry);
                yield icon.isEmpty() ? Component.literal(entry.value) : icon.getHoverName();
            }
            default -> Component.translatable(KEY + (entry.regex ? "entry.regex" : "entry.name"), entry.value);
        };
    }

    public static Component summary(ItemOverride override) {
        if (override.entries.isEmpty()) return Component.translatable(KEY + "summary.empty");
        MutableComponent text = Component.translatable(KEY + "summary");
        for (Entry entry : override.entries) text.append(CommonComponents.NEW_LINE).append(describe(entry));
        return text;
    }

    private static String uniqueName(String base) {
        return ItemOverrides.list().uniqueName(base);
    }
}
//?}
