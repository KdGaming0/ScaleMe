package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.config.ConfigFiles;
import com.github.kdgaming0.scaleme.config.HandSettings;
import com.github.kdgaming0.scaleme.config.override.ItemOverride;
import com.github.kdgaming0.scaleme.config.override.ItemOverride.Entry;
import com.github.kdgaming0.scaleme.config.override.ItemOverrides;
import com.github.kdgaming0.scaleme.config.override.MobOverride;
import com.github.kdgaming0.scaleme.config.override.MobOverrides;
import com.github.kdgaming0.scaleme.config.override.PlayerOverride;
import com.github.kdgaming0.scaleme.config.PasteBackup;
import com.github.kdgaming0.scaleme.config.override.PlayerOverrides;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.config.ShareCode;
import com.github.kdgaming0.scaleme.config.SharePart;
import com.github.kdgaming0.scaleme.util.ThirdPersonCamera;
import net.minecraft.client.CameraType;
import net.minecraft.network.chat.Component;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Base64;
import java.util.zip.GZIPOutputStream;

import static com.github.kdgaming0.scaleme.testmod.TestStations.*;

// Helpers several scene groups share. Scenes import them statically.
final class SceneHelpers {
    private SceneHelpers() {}

    static final CameraType BACK = CameraType.THIRD_PERSON_BACK;

    static final CameraType FRONT = CameraType.THIRD_PERSON_FRONT;

    static final Logger LOGGER = LoggerFactory.getLogger("ScaleMe Test");

    // A code holding this JSON, for codes the mod itself would never write.
    static String code(String json) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (GZIPOutputStream out = new GZIPOutputStream(bytes)) {
            out.write(json.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        return "ScaleMe[Test]:" + Base64.getEncoder().encodeToString(bytes.toByteArray());
    }

    static void allMobs(float scale) {
        ScaleMeConfig.hostileMobScale = scale;
        ScaleMeConfig.neutralMobScale = scale;
        ScaleMeConfig.passiveMobScale = scale;
        ScaleMeConfig.bossMobScale = scale;
    }

    // Added below the mob overrides already there.
    static MobOverride addMob(String name, float scale, MobOverride.Entry... entries) {
        MobOverride override = new MobOverride(name, scale, entries);
        MobOverrides.all().add(override);
        MobOverrides.changed();
        return override;
    }

    // Scrolls with Alt held, positive towards you, as a player would.
    static void zoom(int notches) {
        for (int i = 0; i < Math.abs(notches); i++) ThirdPersonCamera.scroll(Math.signum(notches));
    }

    // Applies every part of a code, as /scaleme import does but without saving. Null if the code was refused.
    static PasteBackup pasteAll(String code) {
        try {
            ShareCode.Contents contents = ShareCode.read(code);
            PasteBackup backup = new PasteBackup();
            for (SharePart part : contents.parts()) ShareCode.apply(contents, part, backup);
            return backup;
        } catch (ShareCode.InvalidCodeException e) {
            TestSmoke.problem("share code: {}", e.message().getString());
            return null;
        }
    }

    // Returns how many entries were dropped as already covered, or -1 if the code was refused.
    static int pasteCode(String code) {
        try {
            ShareCode.Contents contents = ShareCode.read(code);
            PasteBackup backup = new PasteBackup();
            int dropped = 0;
            for (SharePart part : contents.parts()) dropped += ShareCode.apply(contents, part, backup);
            return dropped;
        } catch (ShareCode.InvalidCodeException e) {
            TestSmoke.problem("share code: {}", e.message().getString());
            return -1;
        }
    }

    static void expectCodeError(String code, String reason, String what) {
        try {
            ShareCode.read(code);
            TestSmoke.problem("share code: {} was accepted", what);
        } catch (ShareCode.InvalidCodeException e) {
            String expected = Component.translatable("scaleme.share.code." + reason).getString();
            if (!e.message().getString().equals(expected)) {
                TestSmoke.problem("share code: {} was refused with \"{}\", expected \"{}\"", what, e.message().getString(), expected);
            } else {
                LOGGER.info("Share code rejected as expected ({}): {}", what, expected);
            }
        }
    }

    static Path configFile(String name) {
        return ConfigFiles.file(name);
    }

    static PlayerOverride addPlayer(String name, float scale, float tagScale, PlayerOverride.Entry... entries) {
        PlayerOverride override = new PlayerOverride(name, scale, tagScale, entries);
        PlayerOverrides.all().add(override);
        PlayerOverrides.changed();
        return override;
    }

    // Added below the overrides already there, with only the main-hand item size changed.
    static ItemOverride addItem(String name, float size, Entry... entries) {
        HandSettings settings = new HandSettings();
        settings.mainItemSize = size;
        ItemOverride override = new ItemOverride(name, true, settings, entries);
        ItemOverrides.all().add(override);
        ItemOverrides.changed();
        return override;
    }
}
