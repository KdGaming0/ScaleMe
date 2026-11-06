package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.duck.TagWidthHolder;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Entity.class)
public abstract class EntityMixin implements TagWidthHolder {
    @Unique
    private int scaleme$tagWidth;
    @Unique
    private int scaleme$tagWidthBucket = -1;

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
}
