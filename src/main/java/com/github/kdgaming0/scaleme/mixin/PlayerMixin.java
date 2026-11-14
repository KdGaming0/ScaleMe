package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.duck.PlayerFactsHolder;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Player.class)
public abstract class PlayerMixin implements PlayerFactsHolder {
    @Unique
    private PlayerFactsHolder.Facts scaleme$playerFacts;

    @Override
    public PlayerFactsHolder.Facts scaleme$playerFacts() {
        if (scaleme$playerFacts == null) scaleme$playerFacts = new PlayerFactsHolder.Facts();
        return scaleme$playerFacts;
    }
}
