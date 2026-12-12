package com.github.kdgaming0.scaleme.config.override;

import eu.midnightdust.lib.config.MidnightConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;

import java.util.ArrayList;
import java.util.List;

/**
 * A scale for the mobs its entries match. Saved with Gson, so the fields are the file format.
 */
public final class MobOverride extends OverrideList.Listed<MobOverride.Entry> {
    // The menu's slider takes its range from this.
    @MidnightConfig.Entry(isSlider = true, min = 0.1f, max = 5.0f)
    public float scale = 1.0f;
    @MidnightConfig.Entry(isSlider = true, min = 0.1f, max = 3.0f)
    public float heldItemScale = 1.0f;
    public OverrideVisibility visibility = OverrideVisibility.DEFAULT;
    public boolean highlight = false;
    public String highlightColor = HighlightColors.DEFAULT;
    public boolean highlightThroughWalls = false;

    public MobOverride() {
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
