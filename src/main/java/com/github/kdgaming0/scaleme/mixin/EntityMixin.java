package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.duck.OverrideFactsHolder;
import com.github.kdgaming0.scaleme.duck.TagWidthHolder;
import com.github.kdgaming0.scaleme.util.OverrideFacts;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Entity.class)
public abstract class EntityMixin implements TagWidthHolder, OverrideFactsHolder {
    @Unique
    private int scaleme$tagWidth;
    @Unique
    private int scaleme$tagWidthBucket = -1;
    @Unique
    private OverrideFacts<?> scaleme$overrideFacts;

    @Override
    public int scaleme$tagWidth() {
        return scaleme$tagWidth;
    }

    @Override
    public int scaleme$tagWidthBucket() {
        return scaleme$tagWidthBucket;
    }

    @Override
    public void scaleme$setTagWidth(int width, int bucket) {
        scaleme$tagWidth = width;
        scaleme$tagWidthBucket = bucket;
    }

    // The caller knows which override this entity's facts hold: see OverrideFacts.
    @Override
    @SuppressWarnings("unchecked")
    public <T> OverrideFacts<T> scaleme$overrideFacts() {
        if (scaleme$overrideFacts == null) scaleme$overrideFacts = new OverrideFacts<>();
        return (OverrideFacts<T>) scaleme$overrideFacts;
    }
}
