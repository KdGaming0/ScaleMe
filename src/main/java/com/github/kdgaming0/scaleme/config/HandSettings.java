package com.github.kdgaming0.scaleme.config;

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

    void fillMissing() {
        for (Field field : OWN) {
            if (get(field, this) == null) set(field, this, get(field, DEFAULTS));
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
