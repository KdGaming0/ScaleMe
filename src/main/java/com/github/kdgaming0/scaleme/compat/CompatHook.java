package com.github.kdgaming0.scaleme.compat;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks an optional mixin handler, one whose injector has {@code require = 0}. If another mod changed its target so
 * it can't apply, {@link OptionalHooks} logs the feature named here as unavailable instead of the game crashing.
 */
@Retention(RetentionPolicy.CLASS)
@Target(ElementType.METHOD)
public @interface CompatHook {
    /** The feature that stops working, as a player would name it. */
    String value();
}
