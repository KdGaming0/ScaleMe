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
import com.github.kdgaming0.scaleme.util.HandPresets;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class PresetChoice {
    private static final String KEY = "scaleme.screen.preset.";
    private static final Gson GSON = new Gson();

    public boolean open;
    public Action action = Action.NONE;
    public String draftName = "";
    public @Nullable AbstractWidget nameBox;
    private boolean focusNameBox;
    private boolean captionShown;
    private int nameCursor = -1;
    private @Nullable HandPreset loaded;
    private @Nullable Saved before;

    public @Nullable HandPreset loaded() {
        if (loaded instanceof UserHandPreset own && !UserHandPresets.all().contains(own))
            loaded = UserHandPresets.find(own.name);
        return loaded;
    }

    /**
     * The preset the settings being edited are the same as: the one just loaded, or else the first preset, ready-made
     * before your own, that they happen to match. Null when they match none.
     */
    public @Nullable HandPreset matching() {
        HandPreset loaded = loaded();
        if (loaded != null) return loaded;
        ItemOverride override = HandOverrides.edited();
        JsonElement current = GSON.toJsonTree(override != null ? override.settings : new HandSettings().loadFromConfig());
        List<HandPreset> presets = new ArrayList<>(List.of(HandPresets.values()));
        presets.addAll(UserHandPresets.all());
        for (HandPreset preset : presets) {
            // An override's page loads only the hand settings, so the hand view only counts for the main settings.
            if ((override != null || preset.viewMatchesConfig()) && current.equals(GSON.toJsonTree(preset.build()))) return preset;
        }
        return null;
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

    /**
     * Records whether the name row was built with room for {@link #actionHint()}.
     */
    public void captionBuilt(boolean shown) {
        captionShown = shown;
    }

    /**
     * True when the hint came or went while typing, so the name row needs rebuilding to give it room or take it back.
     */
    public boolean captionOutdated() {
        return nameBox != null && (actionHint() != null) != captionShown;
    }

    /**
     * Keeps the name box focused, with its cursor where it is, through the next rebuild.
     */
    public void keepTyping() {
        focusNameBox = true;
        if (nameBox instanceof EditBox box) nameCursor = box.getCursorPosition();
    }

    /**
     * The cursor position {@link #keepTyping()} kept, or -1.
     */
    public int takeCursor() {
        int cursor = nameCursor;
        nameCursor = -1;
        return cursor;
    }

    public void close() {
        open = false;
        startAction(Action.NONE);
        forgetLoaded();
    }

    public void startAction(Action next) {
        action = next;
        focusNameBox = next == Action.SAVE || next == Action.EXPORT;
        draftName = next == Action.EXPORT && matching() instanceof UserHandPreset own ? own.name : "";
    }

    /**
     * The own preset that saving under the draft name would replace; null when it replaces none.
     */
    public @Nullable UserHandPreset replaced() {
        return action == Action.SAVE ? UserHandPresets.find(draftName) : null;
    }

    /**
     * The line shown above the name box; null when there is none.
     */
    public @Nullable Component actionHint() {
        UserHandPreset replaced = replaced();
        if (replaced != null) return Component.translatable(KEY + "name_taken", replaced.name);
        return action == Action.EXPORT ? Component.translatable(KEY + "export_hint") : null;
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
