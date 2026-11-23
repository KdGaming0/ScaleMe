package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.duck.EntityFactsHolder;
import com.github.kdgaming0.scaleme.util.EntityFacts;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityInLevelCallback;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Entity.class)
public abstract class EntityMixin implements EntityFactsHolder {
    @Shadow
    private EntityInLevelCallback levelCallback;

    @Unique
    private EntityFacts<?> scaleme$facts;

    @Override
    @SuppressWarnings("unchecked")
    public <T> EntityFacts<T> scaleme$facts() {
        if (scaleme$facts == null) scaleme$facts = new EntityFacts<>();
        return (EntityFacts<T>) scaleme$facts;
    }

    // Reads the entity's own state instead of looking it up in the level, since this runs per entity every frame.
    @SuppressWarnings("ConstantValue")
    @Override
    public boolean scaleme$isInLevel() {
        return levelCallback != EntityInLevelCallback.NULL && !((Entity) (Object) this).isRemoved();
    }
}
