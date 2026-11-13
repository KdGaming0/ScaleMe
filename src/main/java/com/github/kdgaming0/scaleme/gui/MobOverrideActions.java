package com.github.kdgaming0.scaleme.gui;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.config.MobOverride;
import com.github.kdgaming0.scaleme.config.MobOverride.Entry;
import com.github.kdgaming0.scaleme.config.MobOverride.Type;
import com.github.kdgaming0.scaleme.config.MobOverrides;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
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
        override.name = uniqueName(Component.translatable(KEY + "new_name").getString());
        MobOverrides.all().add(override);
        MobOverrides.changed();
        return override;
    }

    public static Entry typeEntry(EntityType<?> type) {
        return new Entry(Type.TYPE, BuiltInRegistries.ENTITY_TYPE.getKey(type).toString());
    }

    public static boolean has(MobOverride override, Entry entry) {
        return MobOverrides.list().has(override, entry);
    }

    public static @Nullable MobOverride ownerOf(Entry entry, MobOverride except) {
        return MobOverrides.list().ownerOf(entry, except);
    }

    /**
     * Adds the entry, taking a type away from the override that had it.
     *
     * @return the override it was taken from, or null
     */
    public static @Nullable MobOverride addEntry(MobOverride override, Entry entry) {
        return MobOverrides.list().addEntry(override, entry);
    }

    public static void delete(MobOverride override) {
        MobOverrides.list().delete(override);
    }

    public static void move(MobOverride override, int direction) {
        MobOverrides.list().move(override, direction);
    }

    /**
     * The mob under the crosshair, if any.
     */
    public static @Nullable Mob targetedMob() {
        Entity entity = Minecraft.getInstance().crosshairPickEntity;
        return entity instanceof Mob mob ? mob : null;
    }

    public static Component displayName(MobOverride override) {
        return override.name.isBlank() ? Component.translatable(KEY + "unnamed") : Component.literal(override.name);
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
     * Every mob type that has a spawn egg, by name.
     */
    public static List<EntityType<?>> pickableTypes() {
        List<EntityType<?>> types = new ArrayList<>();
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            if (!egg(type).isEmpty()) types.add(type);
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

    public static ItemStack icon(Entry entry) {
        EntityType<?> type = type(entry);
        if (type == null) return new ItemStack(Items.NAME_TAG);
        ItemStack egg = egg(type);
        return egg.isEmpty() ? new ItemStack(Items.NAME_TAG) : egg;
    }

    public static Component describe(Entry entry) {
        if (entry.type == Type.TYPE) {
            EntityType<?> type = type(entry);
            return type == null ? Component.literal(entry.value) : type.getDescription();
        }
        return Component.translatable(KEY + (entry.regex ? "entry.regex" : "entry.name"), entry.value);
    }

    public static Component summary(MobOverride override) {
        if (override.entries.isEmpty()) return Component.translatable(KEY + "summary.empty");
        MutableComponent text = Component.translatable(KEY + "summary");
        for (Entry entry : override.entries) text.append(CommonComponents.NEW_LINE).append(describe(entry));
        return text;
    }

    private static String uniqueName(String base) {
        return MobOverrides.list().uniqueName(base);
    }
}
//?}
