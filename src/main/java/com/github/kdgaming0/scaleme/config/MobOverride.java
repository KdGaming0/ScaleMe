package com.github.kdgaming0.scaleme.config;

import eu.midnightdust.lib.config.MidnightConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;

import java.util.ArrayList;
import java.util.List;

/**
 * A scale for the mobs its entries match. Saved with Gson, so the fields are the file format.
 */
public final class MobOverride implements OverrideList.Listed<MobOverride.Entry> {
    public String name = "";
    public boolean enabled = true;
    public List<Entry> entries = new ArrayList<>();
    // The menu's slider takes its range from this.
    @MidnightConfig.Entry(isSlider = true, min = 0.1f, max = 5.0f)
    public float scale = 1.0f;
    @MidnightConfig.Entry(isSlider = true, min = 0.1f, max = 3.0f)
    public float heldItemScale = 1.0f;
    public OverrideVisibility visibility = OverrideVisibility.DEFAULT;

    public MobOverride() {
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

    public List<EntityType<?>> entityTypes() {
        List<EntityType<?>> types = new ArrayList<>();
        for (Entry entry : entries) {
            EntityType<?> type = entry.entityType();
            if (type != null) types.add(type);
        }
        return types;
    }

    public MobOverride(String name, float scale, Entry... entries) {
        this.name = name;
        this.scale = scale;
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

        public static Entry of(EntityType<?> type) {
            return new Entry(Type.TYPE, BuiltInRegistries.ENTITY_TYPE.getKey(type).toString());
        }

        // Null for a name entry or an unknown id.
        public EntityType<?> entityType() {
            Identifier id = type == Type.TYPE ? Identifier.tryParse(id()) : null;
            return id == null ? null : BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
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
        /**
         * An entity type id, such as minecraft:zombie.
         */
        TYPE,
        /**
         * Text in the mob's custom name or in a floating label above it.
         */
        NAME
    }
}
