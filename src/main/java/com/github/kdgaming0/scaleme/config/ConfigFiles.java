package com.github.kdgaming0.scaleme.config;

import com.github.kdgaming0.scaleme.ScaleMe;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import eu.midnightdust.lib.config.MidnightConfig;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Mth;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

/**
 * Keeps Scale Me's files in {@code config/scaleme/}, moves them there from {@code config/}, and carries a 3.x config
 * over to 4.0's setting names.
 */
public final class ConfigFiles {
    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir();
    private static final Path DIR = CONFIG.resolve(ScaleMe.MOD_ID);

    private ConfigFiles() {
    }

    public static Path file(String name) {
        return DIR.resolve(name + ".json");
    }

    /**
     * Writes the settings and the override lists. Hand presets save themselves as they change.
     */
    public static void saveAll() {
        MidnightConfig.write(ScaleMe.MOD_ID);
        for (OverrideLists.Kind<?, ?> kind : OverrideLists.ALL) kind.list().save();
    }

    /** Runs before the config is loaded. Never replaces a file already in the folder. */
    public static void prepare() {
        try {
            Files.createDirectories(DIR);
            for (String name : List.of("item-overrides", "mob-overrides", "player-overrides", "hand-presets")) {
                Path old = CONFIG.resolve(ScaleMe.MOD_ID + "-" + name + ".json");
                if (Files.exists(old) && !Files.exists(file(name))) Files.move(old, file(name));
            }

            Path old = CONFIG.resolve(ScaleMe.MOD_ID + ".json");
            Path settings = file("settings");
            if (!Files.exists(old) || Files.exists(settings)) return;
            JsonObject json = JsonParser.parseString(Files.readString(old)).getAsJsonObject();
            if (json.has("playerScale")) {
                Files.writeString(settings, JsonListFile.GSON.toJson(fromVersion3(json)));
                Files.move(old, DIR.resolve("settings-3.x.json"), StandardCopyOption.REPLACE_EXISTING);
                ScaleMe.LOGGER.info("Carried the Scale Me 3 settings over, the old file is kept as settings-3.x.json");
            } else {
                Files.move(old, settings);
            }
        } catch (IOException | RuntimeException e) {
            ScaleMe.LOGGER.error("Couldn't move or update Scale Me's config files", e);
        }
    }

    // 3.x settings with no 4.0 counterpart (arm base position) are dropped.
    private static JsonObject fromVersion3(JsonObject old) {
        JsonObject json = new JsonObject();
        copy(old, "playerScale", json, "ownerScale", 1);
        copy(old, "otherPlayersScale", json, "othersScale", 1);
        Float hypixelNpcScale = number(old, "hypixelNpcScale");
        boolean hypixelNpc = hypixelNpcScale != null && hypixelNpcScale != 1.0F;
        copy(old, hypixelNpc ? "hypixelNpcScale" : "villagerNpcScale", json, "npcScale", 1);
        copy(old, "groundItemScale", json, "droppedItemScale", 1);

        boolean customHand = false;
        if (on(old, "enableItemTransformOverride")) {
            customHand = true;
            item(old, "", json, "main", 1);
            if (on(old, "enableSeparateHandTransforms")) {
                json.addProperty("offHandSamePosition", false);
                item(old, "Offhand", json, "off", -1);
            }
        }
        Float speedValue = number(old, "swingAnimationSpeed");
        float speed = speedValue != null ? speedValue : 1.0F;
        int swingSpeed = on(old, "disableSwingAnimation") ? 0 : Math.round(speed * 100);
        if (swingSpeed != 100) {
            json.addProperty("mainSwingSpeed", swingSpeed);
            customHand = true;
        }
        if (on(old, "ignoreSwingSpeedEffects")) {
            json.addProperty("mainIgnoreHaste", true);
            json.addProperty("mainIgnoreMiningFatigue", true);
            customHand = true;
        }
        // 3.x's "swing bobbing" was the dip after an attack.
        customHand |= flag(old, "disableSwingBobbing", json, "lowerOnAttackCooldown", false);
        // 3.x only held swings at the bottom while repeated swings were suppressed.
        if (on(old, "suppressRepeatedSwingAnimation")) {
            json.addProperty("repeatedSwings", on(old, "holdRepeatedSwingsAtBottom") ? "HOLD_AT_BOTTOM" : "FINISH_FIRST");
            customHand = true;
        }
        if (on(old, "enableSwingOverride")) {
            advancedSwing(old, json);
            customHand = true;
        }
        customHand |= flag(old, "enableSwordBlock", json, "swordBlocking", true);
        json.addProperty("customHandEnabled", customHand);

        boolean back = on(old, "enableCrosshairInThirdPerson");
        boolean front = on(old, "enableCrosshairInThirdPersonFront");
        if (back || front) json.addProperty("thirdPersonCrosshair", back && front ? "BOTH" : back ? "BACK" : "FRONT");
        if (on(old, "disableSelfieCam")) json.addProperty("perspectiveCycle", "SKIP_FRONT");
        flag(old, "showOwnNametagInThirdPerson", json, "showOwnNameTag", true);
        // Hiding everywhere would be a bigger surprise than losing the SkyBlock-only option.
        if (on(old, "hidePlayers") && !on(old, "hidePlayersOnlyOnSkyblock")) {
            json.addProperty("hideOtherPlayersMode", "EVERYWHERE");
        }
        json.addProperty("showUpdateNotice", true);
        return json;
    }

    // 3.x stored the swing's raw turn and move, 4.0 stores them as a share of vanilla's (3.x's defaults).
    private static void advancedSwing(JsonObject old, JsonObject json) {
        json.addProperty("mainAdvancedSwing", true);
        percent(old, "swingArcXAmount", -80.0F, json, "mainSwingTurnX");
        percent(old, "swingArcYAmount", -20.0F, json, "mainSwingTurnY");
        percent(old, "swingArcZAmount", -20.0F, json, "mainSwingTurnZ");
        percent(old, "swingArmXScale", -0.4F, json, "mainSwingMoveX");
        percent(old, "swingArmYScale", 0.2F, json, "mainSwingMoveY");
        percent(old, "swingArmZScale", -0.2F, json, "mainSwingMoveZ");
        Float angle = number(old, "swingPreRotationY");
        if (angle != null) json.addProperty("mainSwingAngle", Mth.clamp(Math.round(angle), -180, 180));
        if (old.has("swingCounterRotation")) json.addProperty("mainSwingTurnBack", on(old, "swingCounterRotation"));
    }

    private static void percent(JsonObject old, String oldKey, float vanilla, JsonObject json, String key) {
        Float value = number(old, oldKey);
        if (value != null) json.addProperty(key, Mth.clamp(Math.round(value / vanilla * 100), -200, 200));
    }

    // 4.0 mirrors the off-hand and points Z away from you; 3.x used the values as they were.
    private static void item(JsonObject old, String suffix, JsonObject json, String hand, float mirror) {
        copy(old, "itemScale" + suffix, json, hand + "ItemSize", 1);
        copy(old, "itemTranslationX" + suffix, json, hand + "ItemX", mirror);
        copy(old, "itemTranslationY" + suffix, json, hand + "ItemY", 1);
        copy(old, "itemTranslationZ" + suffix, json, hand + "ItemZ", -1);
        copy(old, "itemRotationX" + suffix, json, hand + "ItemPitch", 1);
        copy(old, "itemRotationY" + suffix, json, hand + "ItemYaw", mirror);
        copy(old, "itemRotationZ" + suffix, json, hand + "ItemRoll", mirror);
    }

    private static void copy(JsonObject old, String oldKey, JsonObject json, String key, float factor) {
        Float value = number(old, oldKey);
        // + 0 turns -0 into 0, so a flipped default still reads as unchanged.
        if (value != null) json.addProperty(key, value * factor + 0.0F);
    }

    // Null when missing or not a number, so one bad value only loses that setting, not the whole carry-over.
    private static Float number(JsonObject old, String key) {
        JsonElement value = old.get(key);
        if (value == null || !value.isJsonPrimitive()) return null;
        try {
            float number = value.getAsFloat();
            if (Float.isFinite(number)) return number;
        } catch (NumberFormatException e) {
            // Logged below.
        }
        ScaleMe.LOGGER.warn("Scale Me 3 setting '{}' has the value {}, which isn't a number, so it was left at its default", key, value);
        return null;
    }

    private static boolean flag(JsonObject old, String oldKey, JsonObject json, String key, boolean value) {
        if (!on(old, oldKey)) return false;
        json.addProperty(key, value);
        return true;
    }

    private static boolean on(JsonObject old, String key) {
        JsonElement value = old.get(key);
        return value != null && value.isJsonPrimitive() && value.getAsBoolean();
    }
}
