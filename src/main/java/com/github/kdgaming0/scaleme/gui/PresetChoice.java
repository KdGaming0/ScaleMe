package com.github.kdgaming0.scaleme.gui;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.config.HandPresetCode;
import com.github.kdgaming0.scaleme.config.HandSettings;
import com.github.kdgaming0.scaleme.config.ItemOverride;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.config.UserHandPreset;
import com.github.kdgaming0.scaleme.config.UserHandPresets;
import com.github.kdgaming0.scaleme.util.HandOverrides;
import com.github.kdgaming0.scaleme.util.HandPreset;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

public final class PresetChoice {
    private static final String KEY = "scaleme.screen.preset.";

    public boolean open;
    public Action action = Action.NONE;
    public String draftName = "";
    public @Nullable AbstractWidget nameBox;
    private boolean focusNameBox;
    private @Nullable HandPreset loaded;
    private @Nullable Saved before;
    private @Nullable Component actionHint;

    public @Nullable HandPreset loaded() {
        if (loaded instanceof UserHandPreset own && !UserHandPresets.all().contains(own))
            loaded = UserHandPresets.find(own.name);
        return loaded;
    }

    public void load(HandPreset preset) {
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

    public boolean takeFocusRequest() {
        boolean wanted = focusNameBox;
        focusNameBox = false;
        return wanted;
    }

    public void close() {
        open = false;
        startAction(Action.NONE);
        forgetLoaded();
    }

    public void startAction(Action next) {
        action = next;
        focusNameBox = next == Action.SAVE || next == Action.EXPORT;
        draftName = next == Action.EXPORT && loaded() instanceof UserHandPreset own ? own.name : "";
        nameTaken(draftName);
    }

    public boolean nameTaken(String name) {
        UserHandPreset existing = action == Action.SAVE ? UserHandPresets.find(name) : null;
        Component hint = existing != null ? Component.translatable(KEY + "name_taken", existing.name)
                : action == Action.EXPORT ? Component.translatable(KEY + "export_hint") : null;
        ScaleMeState state = ScaleMeState.session();
        if (state.notice == actionHint) state.notice = null;
        actionHint = hint;
        if (hint != null) state.notice = hint;
        return existing != null;
    }

    public void saveCurrent() {
        String name = UserHandPreset.cleanName(draftName);
        if (name.isEmpty()) return;
        UserHandPreset preset = current(name);
        boolean replaced = UserHandPresets.put(preset);
        startAction(Action.NONE);
        notice(Component.translatable(KEY + (replaced ? "replaced" : "saved"), name));
    }

    public void delete(UserHandPreset preset) {
        UserHandPresets.delete(preset);
        notice(Component.translatable(KEY + "deleted", preset.name));
    }

    public void exportCode() {
        String name = UserHandPreset.cleanName(draftName);
        if (name.isEmpty()) return;
        Minecraft.getInstance().keyboardHandler.setClipboard(HandPresetCode.encode(current(name)));
        startAction(Action.NONE);
        notice(Component.translatable(KEY + "copied", name));
    }

    public void importCode() {
        startAction(Action.NONE);
        UserHandPreset preset;
        try {
            preset = HandPresetCode.decode(Minecraft.getInstance().keyboardHandler.getClipboard());
        } catch (HandPresetCode.InvalidCodeException e) {
            notice(Component.translatable(KEY + "paste_failed", e.message()));
            return;
        }
        UserHandPreset kept = UserHandPresets.addShared(preset);
        load(kept);
        notice(Component.translatable(KEY + "pasted", kept.name));
    }

    private static UserHandPreset current(String name) {
        ItemOverride override = HandOverrides.edited();
        return UserHandPreset.of(name, override != null ? override.settings : new HandSettings().loadFromConfig());
    }

    private static void notice(Component text) {
        ScaleMeState.session().notice = text;
    }

    public enum Action {
        NONE,
        SHARE,
        SAVE,
        EXPORT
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
