package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.duck.MobFactsHolder;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Mob.class)
public abstract class MobMixin implements MobFactsHolder {
    @Unique
    private MobFactsHolder.Facts scaleme$mobFacts;

    @Override
    public MobFactsHolder.Facts scaleme$mobFacts() {
        if (scaleme$mobFacts == null) scaleme$mobFacts = new MobFactsHolder.Facts();
        return scaleme$mobFacts;
    }
}
