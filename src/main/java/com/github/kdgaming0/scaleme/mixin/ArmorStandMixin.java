package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.duck.StandLayoutHolder;
import net.minecraft.world.entity.decoration.ArmorStand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ArmorStand.class)
public abstract class ArmorStandMixin implements StandLayoutHolder {
    @Unique
    private StandLayoutHolder.Layout scaleme$layout;

    @Override
    public StandLayoutHolder.Layout scaleme$layout() {
        if (scaleme$layout == null) scaleme$layout = new StandLayoutHolder.Layout();
        return scaleme$layout;
    }
}