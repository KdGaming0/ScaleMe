package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.compat.CompatHook;
import com.github.kdgaming0.scaleme.compat.HookFeatures;
import com.github.kdgaming0.scaleme.duck.EntityFactsHolder;
import com.github.kdgaming0.scaleme.util.EntityFacts;
import com.github.kdgaming0.scaleme.util.HiddenParticles;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityInLevelCallback;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if <1.21.2 {
/*import com.github.kdgaming0.scaleme.util.EntityHighlights;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
*///?}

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

    // Cancelled whole, since NeoForge lets the block spawn its own sprint particles.
    @CompatHook(HookFeatures.HIDDEN_PLAYER_PARTICLES)
    @Inject(require = 0, method = "spawnSprintParticle", at = @At("HEAD"), cancellable = true)
    private void scaleme$hideSprintParticles(CallbackInfo ci) {
        if (HiddenParticles.fromHidden((Entity) (Object) this)) ci.cancel();
    }

    //? if <1.21.2 {
    /*// Before render states (1.21.2), custom outline color comes from Entity#getTeamColor.
    @ModifyReturnValue(method = "getTeamColor", at = @At("RETURN"))
    private int scaleme$highlightColor(int color) {
        Entity self = (Entity) (Object) this;
        if (self.isCurrentlyGlowing()) return color;
        int highlight = EntityHighlights.outlineColor(self);
        return highlight != 0 ? highlight & 0xFFFFFF : color;
    }
    *///?}
}
