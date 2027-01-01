package com.github.kdgaming0.scaleme.config;

import com.github.kdgaming0.scaleme.ScaleMe;
import com.github.kdgaming0.scaleme.config.override.OverrideList;
import com.github.kdgaming0.scaleme.config.override.OverrideLists;
import com.github.kdgaming0.scaleme.platform.Platform;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import eu.midnightdust.lib.config.MidnightConfig;
import net.minecraft.util.Mth;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

/**
 * Creates Scale Me's config directory at {@code config/scaleme/} and carries 3.x configs {@code config/scaleme.json} over to 4.0's
 */
public final class ConfigFiles {
    private static final Path CONFIG = Platform.configDir();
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
        for (OverrideList<?, ?> kind : OverrideLists.ALL) kind.save();
    }

    /**
     * Runs before the config is loaded.
     */
    public static void prepare() {
        try {
            Files.createDirectories(DIR);
        } catch (IOException e) {
            ScaleMe.LOGGER.error("Couldn't create Scale Me's config folder", e);
            return;
        }
        Path settings = file("settings");
        if (Files.exists(settings)) {
            migrateSettings(settings);
            return;
        }
        Path old = CONFIG.resolve(ScaleMe.MOD_ID + ".json");
        if (!Files.exists(old)) return;
        try {
            JsonObject json = JsonParser.parseString(Files.readString(old)).getAsJsonObject();
            if (!json.has("playerScale")) return;
            Files.writeString(settings, JsonListFile.GSON.toJson(fromVersion3(json)));
            Files.move(old, DIR.resolve("settings-3.x.json"), StandardCopyOption.REPLACE_EXISTING);
            ScaleMe.LOGGER.info("Carried the Scale Me 3 settings over, the old file is kept as settings-3.x.json");
        } catch (IOException | RuntimeException e) {
            ScaleMe.LOGGER.error("Couldn't carry Scale Me 3's settings over", e);
        }
    }

    // Upgrades a single setting value whose JSON format changed in 4.x.
    static JsonElement upgradeField(String name, JsonElement value) {
        if ("showOwnNameTag".equals(name) && value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean()) {
            return new JsonPrimitive(value.getAsBoolean() ? "THIRD_PERSON" : "OFF");
        }
        return value;
    }

    // Upgrades settings whose format changed in 4.x before MidnightLib reads the file.
    private static void migrateSettings(Path settings) {
        try {
            JsonElement parsed = JsonParser.parseString(Files.readString(settings));
            if (!parsed.isJsonObject()) return;
            JsonObject json = parsed.getAsJsonObject();
            boolean changed = false;
            for (String key : List.copyOf(json.keySet())) {
                JsonElement original = json.get(key);
                JsonElement upgraded = upgradeField(key, original);
                if (upgraded != original) {
                    json.add(key, upgraded);
                    changed = true;
                }
            }
            if (changed) Files.writeString(settings, JsonListFile.GSON.toJson(json));
        } catch (IOException | RuntimeException e) {
            ScaleMe.LOGGER.error("Couldn't upgrade Scale Me's settings", e);
        }
    }

    // 3.x settings with no 4.0 counterpart are dropped.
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
        customHand |= flag(old, "disableSwingBobbing", json, "lowerOnAttackCooldown", false);
        if (on(old, "suppressRepeatedSwingAnimation")) {
            json.addProperty("repeatedSwings", on(old, "holdRepeatedSwingsAtBottom") ? "HOLD_AT_BOTTOM" : "FIRST_SWING_ONLY");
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
        if (on(old, "showOwnNametagInThirdPerson")) json.addProperty("showOwnNameTag", "THIRD_PERSON");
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
        if (angle != null) json.addProperty("mainSwingAngle", Math.clamp(Math.round(angle), -180, 180));
        if (old.has("swingCounterRotation")) json.addProperty("mainSwingTurnBack", on(old, "swingCounterRotation"));
    }

    private static void percent(JsonObject old, String oldKey, float vanilla, JsonObject json, String key) {
        Float value = number(old, oldKey);
        if (value != null) json.addProperty(key, Math.clamp(Math.round(value / vanilla * 100), -200, 200));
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
