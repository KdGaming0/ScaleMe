package com.github.kdgaming0.scaleme.gui;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.config.override.ItemOverride.Entry;
import com.github.kdgaming0.scaleme.config.override.ItemOverride.Type;
import com.github.kdgaming0.scaleme.util.ItemGroup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ItemOverrideDisplay {
    private ItemOverrideDisplay() {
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
            case NAME -> new ItemStack(Items.NAME_TAG);
        };
    }

    // Group and item entries; OverrideKind describes name entries.
    public static Component describe(Entry entry) {
        if (entry.type == Type.GROUP) {
            ItemGroup group = ItemGroup.byId(entry.value);
            return group == null ? Component.literal(entry.value) : Component.translatable(group.translationKey());
        }
        ItemStack icon = icon(entry);
        return icon.isEmpty() ? Component.literal(entry.value) : icon.getHoverName();
    }
}
//?}
