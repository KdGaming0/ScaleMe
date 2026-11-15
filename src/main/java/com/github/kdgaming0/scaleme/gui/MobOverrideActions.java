package com.github.kdgaming0.scaleme.gui;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.config.MobOverride;
import com.github.kdgaming0.scaleme.config.MobOverride.Entry;
import com.github.kdgaming0.scaleme.config.MobOverride.Type;
import com.github.kdgaming0.scaleme.config.MobOverrides;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class MobOverrideActions {
    private static final String KEY = "scaleme.screen.mob_override.";

    private MobOverrideActions() {
    }

    public static MobOverride create() {
        MobOverride override = new MobOverride();
        override.name = MobOverrides.list().uniqueName(Component.translatable(KEY + "new_name").getString());
        MobOverrides.all().add(override);
        MobOverrides.changed();
        return override;
    }

    public static Entry typeEntry(EntityType<?> type) {
        return new Entry(Type.TYPE, BuiltInRegistries.ENTITY_TYPE.getKey(type).toString());
    }

    public static @Nullable Entity targetedEntity() {
        Entity entity = Minecraft.getInstance().crosshairPickEntity;
        return entity == null || entity instanceof Player || entity instanceof ItemEntity || entity instanceof ArmorStand ? null : entity;
    }

    public static @Nullable EntityType<?> type(Entry entry) {
        if (entry.type != Type.TYPE) return null;
        String value = entry.value.trim();
        Identifier id = Identifier.tryParse(value.indexOf(':') >= 0 ? value : "minecraft:" + value);
        if (id == null) return null;
        return BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
    }

    public static List<EntityType<?>> types(MobOverride override) {
        List<EntityType<?>> types = new ArrayList<>();
        for (Entry entry : override.entries) {
            EntityType<?> type = type(entry);
            if (type != null) types.add(type);
        }
        return types;
    }

    /**
     * Every entity type with an icon: mobs with a spawn egg, and other entities with an item of the same name, like
     * arrows, boats and minecarts. By name.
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

    public static ItemStack egg(EntityType<?> type) {
        // byId returns an item holder from 26.1.
        //? if >=26.1 {
        return SpawnEggItem.byId(type).map(item -> new ItemStack(item.value())).orElse(ItemStack.EMPTY);
        //?} else {
        /*SpawnEggItem egg = SpawnEggItem.byId(type);
        return egg == null ? ItemStack.EMPTY : new ItemStack(egg);
        *///?}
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

    public static ItemStack icon(Entry entry) {
        EntityType<?> type = type(entry);
        if (type == null) return new ItemStack(Items.NAME_TAG);
        ItemStack icon = typeIcon(type);
        return icon.isEmpty() ? new ItemStack(Items.NAME_TAG) : icon;
    }

    public static Component describe(Entry entry) {
        if (entry.type == Type.TYPE) {
            EntityType<?> type = type(entry);
            return type == null ? Component.literal(entry.value) : type.getDescription();
        }
        return Component.translatable(KEY + (entry.regex ? "entry.regex" : "entry.name"), entry.value);
    }
}
//?}
