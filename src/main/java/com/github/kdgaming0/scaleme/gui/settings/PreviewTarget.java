package com.github.kdgaming0.scaleme.gui.settings;

//? if >=1.21.10 {
/**
 * What a setting changes, so the preview can point at it: a lineup entity, a hand, or nothing in particular.
 */
public enum PreviewTarget {
    NONE,
    /**
     * Every entity in the lineup, for settings that apply to all name tags.
     */
    ALL,
    OWN_PLAYER,
    OTHER_PLAYER,
    NPC,
    MOB,
    ARMOR_STAND,
    ITEM,
    MAIN_HAND,
    OFF_HAND,
    BOTH_HANDS,
    /**
     * The main hand while it holds nothing.
     */
    EMPTY_HAND;

    public boolean highlights(PreviewTarget slot) {
        return this == slot || this == ALL;
    }
}
//?}
