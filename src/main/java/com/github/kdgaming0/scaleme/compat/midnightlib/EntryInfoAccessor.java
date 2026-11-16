package com.github.kdgaming0.scaleme.compat.midnightlib;

import eu.midnightdust.lib.config.EntryInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = EntryInfo.class, remap = false)
public interface EntryInfoAccessor {
    // The value shown in MidnightLib's menu before it is saved, as text. Conditions are checked against it.
    @Accessor(value = "tempValue", remap = false)
    String scaleme$getTempValue();
}
