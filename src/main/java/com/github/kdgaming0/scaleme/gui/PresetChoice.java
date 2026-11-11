package com.github.kdgaming0.scaleme.gui;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.config.HandSettings;
import com.github.kdgaming0.scaleme.config.ItemOverride;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.util.HandOverrides;
import com.github.kdgaming0.scaleme.util.HandPresets;
import org.jspecify.annotations.Nullable;

public final class PresetChoice {
    public boolean open;
    private @Nullable HandPresets loaded;
    private @Nullable Saved before;

    public @Nullable HandPresets loaded() {
        return loaded;
    }

    public void load(HandPresets preset) {
        ItemOverride override = HandOverrides.edited();
        if (before == null) before = Saved.of(override);
        if (override != null) override.settings = preset.build();
        else preset.applyToMain();
        loaded = preset;
    }

    public void restoreOwn() {
        if (before != null) before.restore();
        forgetLoaded();
    }

    public void forgetLoaded() {
        before = null;
        loaded = null;
    }

    public void close() {
        open = false;
        forgetLoaded();
    }

    private record Saved(@Nullable ItemOverride override, HandSettings settings, int handFov, int handSway,
                         boolean handBobbing) {
        static Saved of(@Nullable ItemOverride override) {
            HandSettings settings = override != null ? override.settings : new HandSettings().loadFromConfig();
            return new Saved(override, settings, ScaleMeConfig.handFov, ScaleMeConfig.handSway, ScaleMeConfig.handBobbing);
        }

        void restore() {
            if (override != null) {
                override.settings = settings;
                return;
            }
            settings.writeToConfig();
            ScaleMeConfig.handFov = handFov;
            ScaleMeConfig.handSway = handSway;
            ScaleMeConfig.handBobbing = handBobbing;
        }
    }
}
//?}
