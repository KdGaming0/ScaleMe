package com.github.kdgaming0.scaleme.compat.midnightlib;

import eu.midnightdust.lib.config.EntryInfo;
import eu.midnightdust.lib.config.MidnightConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

//? if >=1.21 {
import java.util.Map;
//?} else
//import java.util.LinkedHashMap;

@Mixin(value = MidnightConfig.class, remap = false)
public interface MidnightConfigAccessor {
    @Accessor(value = "entries", remap = false)
            //? if >=1.21 {
    static Map<String, EntryInfo> scaleme$getEntries() {
        //?} else
        //static LinkedHashMap<String, EntryInfo> scaleme$getEntries() {
        throw new AssertionError();
    }
}
