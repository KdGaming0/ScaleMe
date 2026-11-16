package com.github.kdgaming0.scaleme.gui.settings;

//? if >=1.21.10 {
/**
 * What a setting changes, so the preview can point at it: a lineup entity, a hand, or nothing in particular.
 */
public enum PreviewTarget {
    NONE,
    ALL,
    OWN_PLAYER,
    OTHER_PLAYER,
    NPC,
    MOB,
    HOSTILE_MOB,
    NEUTRAL_MOB,
    PASSIVE_MOB,
    BOSS_MOB,
    MOB_OVERRIDE,
    PLAYER_OVERRIDE,
    ARMOR_STAND,
    ITEM,
    ITEM_BOBBING,
    OTHER_ENTITY,
    MAIN_HAND,
    OFF_HAND,
    BOTH_HANDS,
    EMPTY_HAND,
    HELD_ITEMS,
    SWORD_BLOCKING,
    CAMERA_DISTANCE,
    THIRD_PERSON_CROSSHAIR,
    OWN_NAME_TAG,
    FIRE_OVERLAY,
    PUMPKIN_OVERLAY,
    POWDER_SNOW_OVERLAY,
    PORTAL_OVERLAY,
    UNDERWATER_OVERLAY,
    SPYGLASS_OVERLAY,
    TOTEM_ANIMATION;

    public boolean highlights(PreviewTarget slot) {
        return this == slot || this == ALL || this == ITEM_BOBBING && slot == ITEM || this == SWORD_BLOCKING && slot == OWN_PLAYER;
    }
}
//?}
