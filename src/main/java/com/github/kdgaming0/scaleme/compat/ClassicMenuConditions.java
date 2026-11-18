package com.github.kdgaming0.scaleme.compat;

import com.github.kdgaming0.scaleme.ScaleMe;
import com.github.kdgaming0.scaleme.compat.midnightlib.EntryInfoAccessor;
import com.github.kdgaming0.scaleme.compat.midnightlib.MidnightConfigAccessor;
import eu.midnightdust.lib.config.EntryInfo;
import eu.midnightdust.lib.config.MidnightConfig.Condition;
import net.fabricmc.loader.api.FabricLoader;
import org.spongepowered.asm.mixin.transformer.throwables.MixinTransformerError;

import java.util.List;

/**
 * Checks MidnightLib conditions one at a time, which MidnightLib itself only does all together. Used by
 * MidnightConfigScreenMixin, so a row behind both a hide condition and a lock condition hides or greys out depending
 * on which one fails.
 */
public final class ClassicMenuConditions {
    private static boolean unavailable;

    private ClassicMenuConditions() {
    }

    public static boolean hiddenByFailingCondition(EntryInfo info) {
        if (unavailable) return false;
        // The accessors live in an optional mixin config, so a MidnightLib version that renamed its internals leaves
        // them unapplied. MidnightLib's own greying then applies instead.
        try {
            for (Condition condition : info.conditions) {
                if (!condition.visibleButLocked() && !isMet(info, condition)) return true;
            }
            return false;
        } catch (RuntimeException | LinkageError | AssertionError | MixinTransformerError e) {
            // MixinTransformerError: an accessor whose config was dropped is still in a mixin package.
            unavailable = true;
            ScaleMe.LOGGER.warn("Scale Me: 'Hiding options in the classic config menu' is turned off because this "
                    + "MidnightLib version differs from the one Scale Me was built for. The rest of Scale Me still works.", e);
            return false;
        }
    }

    private static boolean isMet(EntryInfo info, Condition condition) {
        String requiredModId = condition.requiredModId();
        if (!requiredModId.isEmpty() && !FabricLoader.getInstance().isModLoaded(requiredModId)) return false;

        String option = condition.requiredOption();
        String key = option.contains(":") ? option : info.modid + ":" + option;
        EntryInfo required = MidnightConfigAccessor.scaleme$getEntries().get(key);
        if (required == null) return true;
        return List.of(condition.requiredValue()).contains(((EntryInfoAccessor) required).scaleme$getTempValue());
    }
}
