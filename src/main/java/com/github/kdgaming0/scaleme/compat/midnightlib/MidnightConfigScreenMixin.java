package com.github.kdgaming0.scaleme.compat.midnightlib;

import com.github.kdgaming0.scaleme.ScaleMe;
import com.github.kdgaming0.scaleme.compat.CompatHook;
import com.github.kdgaming0.scaleme.compat.HookFeatures;
import com.github.kdgaming0.scaleme.compat.ClassicMenuConditions;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import eu.midnightdust.lib.config.EntryInfo;
import eu.midnightdust.lib.config.MidnightConfigScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = MidnightConfigScreen.class, remap = false)
public abstract class MidnightConfigScreenMixin {

    // MidnightLib shows a row greyed out when any of its conditions has visibleButLocked, even if the condition that
    // failed is one meant to hide it. For Scale Me's rows, only the failing conditions decide: hidden if one of them
    // hides, greyed out if all of them lock. Other mods' menus are left alone.
    @CompatHook(HookFeatures.CLASSIC_MENU_HIDING)
    @ModifyExpressionValue(
            method = "updateList",
            at = @At(value = "INVOKE", target = "Leu/midnightdust/lib/config/MidnightConfig$Condition;visibleButLocked()Z", remap = false),
            remap = false
    )
    private boolean scaleme$lockOnlyWhenNothingHides(boolean visibleButLocked, @Local EntryInfo info) {
        if (!visibleButLocked || !ScaleMe.MOD_ID.equals(info.modid)) return visibleButLocked;
        return !ClassicMenuConditions.hiddenByFailingCondition(info);
    }
}
