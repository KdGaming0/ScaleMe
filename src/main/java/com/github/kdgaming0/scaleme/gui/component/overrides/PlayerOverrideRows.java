package com.github.kdgaming0.scaleme.gui.component.overrides;

//? if >=1.21.10 {
import com.daqem.uilib.gui.component.EmptyComponent;
import com.github.kdgaming0.scaleme.config.override.PlayerOverride;
import com.github.kdgaming0.scaleme.config.override.PlayerOverride.Entry;
import com.github.kdgaming0.scaleme.config.override.PlayerOverrides;
import com.github.kdgaming0.scaleme.gui.ScaleMeState;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import com.github.kdgaming0.scaleme.gui.component.settings.SectionHeaderComponent;
import com.github.kdgaming0.scaleme.gui.settings.PreviewTarget;
import com.github.kdgaming0.scaleme.gui.settings.Setting;
import com.github.kdgaming0.scaleme.util.LookedAt;
import net.minecraft.network.chat.Component;

import static com.github.kdgaming0.scaleme.gui.component.overrides.Rows.button;

public final class PlayerOverrideRows {
    private static final String KEY = "scaleme.screen.player_override.";

    private PlayerOverrideRows() {
    }

    public static void addPage(OverrideRows<PlayerOverride, Entry> rows, PlayerOverride override) {
        rows.addNameRow(override);
        rows.addEntries(override);
        addEntryButtons(rows, override);

        rows.list.addComponent(new SectionHeaderComponent(rows.rowWidth, text("size"), true));
        rows.addSlider(Setting.ofObject(override, "scale", KEY + "scale", 1.0F, PreviewTarget.PLAYER_OVERRIDE));
        rows.addSlider(Setting.ofObject(override, "nameTagScale", KEY + "name_tag_scale", 1.0F, PreviewTarget.PLAYER_OVERRIDE));
        rows.addSlider(Setting.ofObject(override, "heldItemScale", KEY + "held_item_scale", 1.0F, PreviewTarget.PLAYER_OVERRIDE));
        rows.addVisibility(() -> override.visibility, value -> override.visibility = value, true);
        rows.addHighlight(() -> override.highlight, value -> override.highlight = value,
                () -> override.highlightColor, value -> override.highlightColor = value,
                () -> override.highlightThroughWalls, value -> override.highlightThroughWalls = value, true);
        rows.addBottom(override);
    }

    private static void addEntryButtons(OverrideRows<PlayerOverride, Entry> rows, PlayerOverride override) {
        int gap = ScaleMeStyle.GAP;
        int width = (rows.rowWidth - gap) / 2;
        String targeted = LookedAt.playerName();
        EmptyComponent row = rows.row();
        rows.place(row, button(text("add_targeted"), width, targeted == null ? text("add_targeted.none")
                : Component.translatable(KEY + "add_targeted.tooltip", targeted), () -> {
            Entry entry = new Entry(targeted);
            ScaleMeState.session().notice = PlayerOverrides.list().has(override, entry)
                    ? Component.translatable(KEY + "add_targeted.already", targeted) : null;
            PlayerOverrides.list().addEntry(override, entry);
            rows.screen.refresh();
        }), 0, targeted != null);
        rows.place(row, button(text("add_name"), rows.rowWidth - width - gap, text("add_name.tooltip"), () -> {
            override.entries.add(new Entry(""));
            PlayerOverrides.changed();
            rows.screen.refresh();
        }), width + gap, true);
        rows.list.addComponent(row);

        EmptyComponent partyRow = rows.row();
        rows.place(partyRow, button(text("add_party"), rows.rowWidth, text("add_party.tooltip"), () -> {
            rows.notice(PlayerOverrides.list().addEntry(override, Entry.party()), text("entry.party"));
            rows.screen.refresh();
        }), 0, !PlayerOverrides.list().has(override, Entry.party()));
        rows.list.addComponent(partyRow);
    }

    private static Component text(String key) {
        return Component.translatable(KEY + key);
    }
}
//?}
