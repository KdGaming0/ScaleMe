package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.duck.MobFactsHolder;
import com.github.kdgaming0.scaleme.duck.TagWidthHolder;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Entity.class)
public abstract class EntityMixin implements TagWidthHolder, MobFactsHolder {
    @Unique
    private int scaleme$tagWidth;
    @Unique
    private int scaleme$tagWidthBucket = -1;
    @Unique
    private MobFactsHolder.Facts scaleme$mobFacts;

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

    @Override
    public MobFactsHolder.Facts scaleme$mobFacts() {
        if (scaleme$mobFacts == null) scaleme$mobFacts = new MobFactsHolder.Facts();
        return scaleme$mobFacts;
    }
}
