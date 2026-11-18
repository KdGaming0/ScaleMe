package com.github.kdgaming0.scaleme.gui;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.config.MobOverride.Entry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class MobOverrideDisplay {
    private MobOverrideDisplay() {
    }

    /**
     * Every entity type with an icon, by name: mobs with a spawn egg, and other entities with an item of the same name,
     * like arrows, boats and minecarts.
     */
    public static List<EntityType<?>> pickableTypes() {
        List<EntityType<?>> types = new ArrayList<>();
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            // Compared by id, because 26.3 moved the type constants to EntityTypes.
            String id = BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
            if (id.equals("minecraft:player") || id.equals("minecraft:item") || id.equals("minecraft:armor_stand")) continue;
            if (!typeIcon(type).isEmpty()) types.add(type);
        }
        types.sort(Comparator.comparing(type -> type.getDescription().getString()));
        return types;
    }

    // A spawn egg, else the item named like the entity, else a stand-in for the common ones without, else nothing.
    public static ItemStack typeIcon(EntityType<?> type) {
        ItemStack egg = egg(type);
        if (!egg.isEmpty()) return egg;
        Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
        return BuiltInRegistries.ITEM.getOptional(id).map(ItemStack::new).orElseGet(() -> switch (id.toString()) {
            case "minecraft:experience_orb" -> new ItemStack(Items.EXPERIENCE_BOTTLE);
            case "minecraft:text_display" -> new ItemStack(Items.OAK_SIGN);
            case "minecraft:item_display" -> new ItemStack(Items.ITEM_FRAME);
            case "minecraft:block_display" -> new ItemStack(Items.GRASS_BLOCK);
            case "minecraft:falling_block" -> new ItemStack(Items.SAND);
            default -> ItemStack.EMPTY;
        });
    }

    private static ItemStack egg(EntityType<?> type) {
        // byId returns an item holder from 26.1.
        //? if >=26.1 {
        return SpawnEggItem.byId(type).map(item -> new ItemStack(item.value())).orElse(ItemStack.EMPTY);
        //?} else {
        /*SpawnEggItem egg = SpawnEggItem.byId(type);
        return egg == null ? ItemStack.EMPTY : new ItemStack(egg);
        *///?}
    }

    public static ItemStack icon(Entry entry) {
        EntityType<?> type = entry.entityType();
        ItemStack icon = type == null ? ItemStack.EMPTY : typeIcon(type);
        return icon.isEmpty() ? new ItemStack(Items.NAME_TAG) : icon;
    }

    // Type entries; OverrideKind describes name entries.
    public static Component describe(Entry entry) {
        EntityType<?> type = entry.entityType();
        return type == null ? Component.literal(entry.value) : type.getDescription();
    }
}
//?}
