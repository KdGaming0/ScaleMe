package com.github.kdgaming0.scaleme.config;

import eu.midnightdust.lib.config.MidnightConfig;
import net.minecraft.util.Mth;

import java.lang.reflect.Field;

/**
 * Every Hand setting an item override has, under the same names as in {@link ScaleMeConfig}, so the menu can edit an
 * override through the config field's {@code @Entry}. Custom Hand itself, the hand view (FOV, sway, bobbing) and the
 * empty hand stay global. Defaults match {@link ScaleMeConfig}.
 */
public final class HandSettings {
    public float mainItemSize = 1.0f;
    public float mainItemX = 0.0f;
    public float mainItemY = 0.0f;
    public float mainItemZ = 0.0f;
    public float mainItemPitch = 0.0f;
    public float mainItemYaw = 0.0f;
    public float mainItemRoll = 0.0f;
    public boolean keepItemTransformWhileUsing = false;

    public boolean offHandSamePosition = true;
    public float offItemSize = 1.0f;
    public float offItemX = 0.0f;
    public float offItemY = 0.0f;
    public float offItemZ = 0.0f;
    public float offItemPitch = 0.0f;
    public float offItemYaw = 0.0f;
    public float offItemRoll = 0.0f;

    public boolean splitHeldItemSize = false;
    public float heldItemSize = 1.0f;
    public float ownerHeldItemSize = 1.0f;
    public float othersHeldItemSize = 1.0f;
    public float npcHeldItemSize = 1.0f;
    public float mobHeldItemSize = 1.0f;

    public int mainEquipAnimation = 100;
    public boolean lowerOnAttackCooldown = true;
    public boolean mainLowerAfterUse = true;
    //? if >=1.21.11
    public ScaleMeConfig.SwingStyle mainSwingStyle = ScaleMeConfig.SwingStyle.ITEM_DEFAULT;
    public int mainSwingSpeed = 100;
    public boolean mainIgnoreHaste = false;
    public boolean mainIgnoreMiningFatigue = false;
    public int mainSwingStrength = 100;
    public boolean mainSwingFollowsSize = false;
    public int mainSwingMovement = 100;
    public boolean finishSwingBeforeRestart = false;

    public boolean offHandSameAnimation = true;
    public int offEquipAnimation = 100;
    public boolean offLowerAfterUse = true;
    //? if >=1.21.11
    public ScaleMeConfig.SwingStyle offSwingStyle = ScaleMeConfig.SwingStyle.ITEM_DEFAULT;
    public int offSwingSpeed = 100;
    public boolean offIgnoreHaste = false;
    public boolean offIgnoreMiningFatigue = false;
    public int offSwingStrength = 100;
    public boolean offSwingFollowsSize = false;
    public int offSwingMovement = 100;

    private static final HandSettings DEFAULTS = new HandSettings();
    private static final Field[] OWN = HandSettings.class.getFields();
    private static final Field[] CONFIG = configFields();

    private static Field[] configFields() {
        Field[] fields = new Field[OWN.length];
        try {
            for (int i = 0; i < OWN.length; i++) fields[i] = ScaleMeConfig.class.getField(OWN[i].getName());
        } catch (NoSuchFieldException e) {
            throw new IllegalStateException(e);
        }
        return fields;
    }

    public HandSettings loadFromConfig() {
        for (int i = 0; i < OWN.length; i++) set(OWN[i], this, get(CONFIG[i], null));
        return this;
    }

    public void writeToConfig() {
        for (int i = 0; i < OWN.length; i++) set(CONFIG[i], null, get(OWN[i], this));
    }

    public HandSettings copy() {
        HandSettings copy = new HandSettings();
        for (Field field : OWN) set(field, copy, get(field, this));
        return copy;
    }

    void fillMissing() {
        for (Field field : OWN) {
            if (get(field, this) == null) set(field, this, get(field, DEFAULTS));
        }
    }

    /**
     * Fills in missing values and keeps every slider within its {@code @Entry} range, for settings read from a share code
     * or the presets file, which may have been edited by hand.
     */
    void repair() {
        fillMissing();
        for (int i = 0; i < OWN.length; i++) {
            MidnightConfig.Entry entry = CONFIG[i].getAnnotation(MidnightConfig.Entry.class);
            if (entry == null || !entry.isSlider()) continue;
            Object value = get(OWN[i], this);
            if (value instanceof Float number) {
                float fixed = Float.isNaN(number) ? (float) get(OWN[i], DEFAULTS) : number;
                set(OWN[i], this, Mth.clamp(fixed, (float) entry.min(), (float) entry.max()));
            } else if (value instanceof Integer number) {
                set(OWN[i], this, Mth.clamp(number, (int) entry.min(), (int) entry.max()));
            }
        }
    }

    private static Object get(Field field, Object owner) {
        try {
            return field.get(owner);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void set(Field field, Object owner, Object value) {
        try {
            field.set(owner, value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
