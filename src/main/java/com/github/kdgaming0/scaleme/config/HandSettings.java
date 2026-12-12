package com.github.kdgaming0.scaleme.config;

import com.github.kdgaming0.scaleme.util.HandOverrides;
import eu.midnightdust.lib.config.MidnightConfig;
import net.minecraft.util.Mth;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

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
    public ScaleMeConfig.RepeatedSwings repeatedSwings = ScaleMeConfig.RepeatedSwings.RESTART;
    public boolean mainAdvancedSwing = false;
    public int mainSwingTurnX = 100;
    public int mainSwingTurnY = 100;
    public int mainSwingTurnZ = 100;
    public int mainSwingMoveX = 100;
    public int mainSwingMoveY = 100;
    public int mainSwingMoveZ = 100;
    public int mainSwingAngle = 45;
    public boolean mainSwingTurnBack = true;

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
    public boolean offAdvancedSwing = false;
    public int offSwingTurnX = 100;
    public int offSwingTurnY = 100;
    public int offSwingTurnZ = 100;
    public int offSwingMoveX = 100;
    public int offSwingMoveY = 100;
    public int offSwingMoveZ = 100;
    public int offSwingAngle = 45;
    public boolean offSwingTurnBack = true;

    public ScaleMeConfig.BlockPose blockPose = ScaleMeConfig.BlockPose.AUTO;
    public boolean swingWhileBlocking = false;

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

    private static final MethodHandle LOAD_FROM_CONFIG = loader();

    private static MethodHandle loader() {
        MethodHandles.Lookup lookup = MethodHandles.publicLookup();
        List<MethodHandle> copies = new ArrayList<>();
        try {
            for (int i = 0; i < OWN.length; i++) {
                copies.add(MethodHandles.collectArguments(lookup.unreflectSetter(OWN[i]), 1, lookup.unreflectGetter(CONFIG[i])));
            }
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
        if (copies.isEmpty()) return MethodHandles.empty(MethodType.methodType(void.class, HandSettings.class));
        // Joined in pairs, so the chain stays shallow enough for the JIT to inline.
        while (copies.size() > 1) {
            List<MethodHandle> joined = new ArrayList<>();
            for (int i = 0; i + 1 < copies.size(); i += 2)
                joined.add(MethodHandles.foldArguments(copies.get(i + 1), copies.get(i)));
            if (copies.size() % 2 != 0) joined.add(copies.get(copies.size() - 1));
            copies = joined;
        }
        return copies.get(0);
    }

    public HandSettings loadFromConfig() {
        try {
            LOAD_FROM_CONFIG.invokeExact(this);
        } catch (Throwable e) {
            throw new IllegalStateException(e);
        }
        return this;
    }

    public void writeToConfig() {
        for (int i = 0; i < OWN.length; i++) set(CONFIG[i], null, get(OWN[i], this));
        HandOverrides.mainChanged();
    }

    public HandSettings copy() {
        HandSettings copy = new HandSettings();
        for (Field field : OWN) set(field, copy, get(field, this));
        return copy;
    }

    public void fillMissing() {
        for (Field field : OWN) {
            if (get(field, this) == null) set(field, this, get(field, DEFAULTS));
        }
    }

    /**
     * Fills in missing values and keeps every slider within its {@code @Entry} range, for settings read from a share code
     * or the presets file, which may have been edited by hand.
     */
    public void repair() {
        fillMissing();
        for (int i = 0; i < OWN.length; i++) {
            MidnightConfig.Entry entry = CONFIG[i].getAnnotation(MidnightConfig.Entry.class);
            if (entry == null || !entry.isSlider()) continue;
            Object value = get(OWN[i], this);
            if (value instanceof Float number) {
                float fixed = Float.isNaN(number) ? (float) get(OWN[i], DEFAULTS) : number;
                set(OWN[i], this, Math.clamp(fixed, (float) entry.min(), (float) entry.max()));
            } else if (value instanceof Integer number) {
                set(OWN[i], this, Math.clamp(number, (int) entry.min(), (int) entry.max()));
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
