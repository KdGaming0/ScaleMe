package com.github.kdgaming0.scaleme.gui.component.overrides;

//? if >=1.21.10 {
import com.daqem.uilib.gui.component.EmptyComponent;
import com.github.kdgaming0.scaleme.config.PlayerOverride;
import com.github.kdgaming0.scaleme.config.PlayerOverride.Entry;
import com.github.kdgaming0.scaleme.config.PlayerOverrides;
import com.github.kdgaming0.scaleme.gui.PlayerOverrideActions;
import com.github.kdgaming0.scaleme.gui.ScaleMeState;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import com.github.kdgaming0.scaleme.gui.component.settings.SectionHeaderComponent;
import com.github.kdgaming0.scaleme.gui.settings.PreviewTarget;
import com.github.kdgaming0.scaleme.gui.settings.Setting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import static com.github.kdgaming0.scaleme.gui.component.overrides.Rows.button;

/**
 * What only a player override's page has: the buttons that add names, and its sizes.
 */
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
        rows.addBottom(override);
    }

    private static void addEntryButtons(OverrideRows<PlayerOverride, Entry> rows, PlayerOverride override) {
        int gap = ScaleMeStyle.GAP;
        int width = (rows.rowWidth - gap) / 2;
        Player targeted = PlayerOverrideActions.targetedPlayer();
        EmptyComponent row = rows.row();
        rows.place(row, button(text("add_targeted"), width, targeted == null ? text("add_targeted.none")
                : Component.translatable(KEY + "add_targeted.tooltip", PlayerOverrideActions.nameOf(targeted)), () -> {
            Player player = PlayerOverrideActions.targetedPlayer();
            if (player == null) return;
            String name = PlayerOverrideActions.nameOf(player);
            ScaleMeState.session().notice = PlayerOverrideActions.addName(override, name) ? null
                    : Component.translatable(KEY + "add_targeted.already", name);
            rows.screen.refresh();
        }), 0, targeted != null);
        rows.place(row, button(text("add_name"), rows.rowWidth - width - gap, text("add_name.tooltip"), () -> {
            override.entries.add(new Entry(""));
            PlayerOverrides.changed();
            rows.screen.refresh();
        }), width + gap, true);
        rows.list.addComponent(row);
    }

    private static Component text(String key) {
        return Component.translatable(KEY + key);
    }
}
//?}
