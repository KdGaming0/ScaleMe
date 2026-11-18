package com.github.kdgaming0.scaleme.gui;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.config.PasteBackup;
import com.github.kdgaming0.scaleme.config.ShareCode;
import com.github.kdgaming0.scaleme.config.SharePart;
import com.github.kdgaming0.scaleme.preset.UserHandPreset;
import com.github.kdgaming0.scaleme.preset.UserHandPresets;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * The Share page: which parts Copy Code takes, the code being pasted and which of its parts are applied, and the
 * backups. A paste applies at once, so the preview shows it; Discard, unticking a part or the menu's Cancel puts it
 * back. A kept paste becomes the one saved backup when the menu closes with Done, and Undo Last Paste restores it.
 */
public final class ShareChoice {
    private static final String KEY = "scaleme.screen.share.";

    public boolean open;
    public String draftName = "";
    public final Set<SharePart> chosen = EnumSet.noneOf(SharePart.class);
    public final Set<SharePart> pasteChosen = EnumSet.noneOf(SharePart.class);
    public @Nullable SharePart hovered;
    private ShareCode.@Nullable Contents pasting;
    private @Nullable PasteBackup pasteBackup;
    private @Nullable PasteBackup kept;
    private @Nullable PasteBackup saved;
    private boolean undone;
    private final List<String> pastedPresets = new ArrayList<>();

    public void openPage() {
        open = true;
        draftName = "";
        chosen.clear();
        for (SharePart part : SharePart.values()) {
            if (part.currentCount() > 0) chosen.add(part);
        }
        if (kept == null && !undone) saved = PasteBackup.load();
    }

    public void closePage() {
        if (pasting != null) keep();
        open = false;
        hovered = null;
    }

    public ShareCode.@Nullable Contents pasting() {
        return pasting;
    }

    public void toggle(SharePart part) {
        if (!chosen.remove(part)) chosen.add(part);
    }

    public boolean canCopy() {
        return chosen.stream().anyMatch(part -> part.isTab() || part.currentCount() > 0);
    }

    public void copy() {
        Minecraft.getInstance().keyboardHandler.setClipboard(ShareCode.encode(draftName, chosen));
        Set<SharePart> copied = EnumSet.copyOf(chosen);
        copied.removeIf(part -> !part.isTab() && part.currentCount() == 0);
        notice(Component.translatable(KEY + "copied", SharePart.titles(copied)));
    }

    public void paste() {
        ShareCode.Contents contents;
        try {
            contents = ShareCode.read(Minecraft.getInstance().keyboardHandler.getClipboard());
        } catch (ShareCode.InvalidCodeException e) {
            notice(Component.translatable(KEY + "paste_failed", e.message()));
            return;
        }
        pasting = contents;
        pasteBackup = new PasteBackup();
        pasteChosen.clear();
        int dropped = 0;
        for (SharePart part : contents.parts()) {
            dropped += ShareCode.apply(contents, part, pasteBackup);
            pasteChosen.add(part);
        }
        notice(dropped == 0 ? null : Component.translatable("scaleme.share.dropped", dropped));
    }

    public void togglePasted(SharePart part) {
        if (pasting == null || pasteBackup == null) return;
        if (pasteChosen.remove(part)) {
            pasteBackup.restore(part);
        } else {
            ShareCode.apply(pasting, part, pasteBackup);
            pasteChosen.add(part);
        }
    }

    public void keep() {
        if (pasting == null || pasteBackup == null) return;
        pasteBackup.keepOnly(pasteChosen);
        if (!pasteBackup.isEmpty()) {
            pastedPresets.addAll(pasteBackup.addedPresets());
            kept = pasteBackup;
            saved = null;
            undone = false;
            notice(Component.translatable(KEY + "kept", SharePart.titles(pasteBackup.parts())));
        }
        pasting = null;
        pasteBackup = null;
    }

    public void discard() {
        if (pasteBackup != null) pasteBackup.restoreAll();
        pasting = null;
        pasteBackup = null;
        notice(null);
    }

    public @Nullable PasteBackup undoable() {
        return kept != null ? kept : saved;
    }

    public void undo() {
        PasteBackup backup = undoable();
        if (backup == null) return;
        Component parts = SharePart.titles(backup.parts());
        pastedPresets.removeAll(backup.addedPresets());
        backup.restoreAll();
        kept = null;
        saved = null;
        undone = true;
        notice(Component.translatable(KEY + "undone", parts));
    }

    public void finish(boolean done) {
        if (done) {
            if (pasting != null) keep();
            if (kept != null) kept.save();
            else if (undone) PasteBackup.delete();
        } else {
            if (pasting != null) discard();
            for (String name : pastedPresets) {
                UserHandPreset preset = UserHandPresets.find(name);
                if (preset != null) UserHandPresets.delete(preset);
            }
        }
        pastedPresets.clear();
        kept = null;
        saved = null;
        undone = false;
        open = false;
        hovered = null;
    }

    private static void notice(@Nullable Component text) {
        ScaleMeState.session().notice = text;
    }
}
//?}
