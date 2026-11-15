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
import net.minecraft.network.chat.Component;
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
            override.name = ItemOverrides.list().uniqueName(Component.translatable(KEY + "new_name").getString());
        } else {
            override.name = ItemOverrides.list().uniqueName(HandOverrides.plainName(item));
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
}
//?}
