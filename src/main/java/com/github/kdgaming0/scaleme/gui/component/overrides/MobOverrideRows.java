package com.github.kdgaming0.scaleme.gui.component.overrides;

//? if >=1.21.10 {
import com.daqem.uilib.gui.component.EmptyComponent;
import com.github.kdgaming0.scaleme.config.MobOverride;
import com.github.kdgaming0.scaleme.config.MobOverride.Entry;
import com.github.kdgaming0.scaleme.config.MobOverride.Type;
import com.github.kdgaming0.scaleme.config.MobOverrides;
import com.github.kdgaming0.scaleme.gui.MobOverrideActions;
import com.github.kdgaming0.scaleme.gui.ScaleMeState;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import com.github.kdgaming0.scaleme.gui.component.settings.SectionHeaderComponent;
import com.github.kdgaming0.scaleme.gui.settings.PreviewTarget;
import com.github.kdgaming0.scaleme.gui.settings.Setting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import static com.github.kdgaming0.scaleme.gui.component.overrides.Rows.button;

/**
 * What only an entity override's page has: the buttons that add entity types and names, and its sizes.
 */
public final class MobOverrideRows {
    private static final String KEY = "scaleme.screen.mob_override.";

    private MobOverrideRows() {
    }

    public static void addPage(OverrideRows<MobOverride, Entry> rows, MobOverride override) {
        rows.addNameRow(override);
        rows.addEntries(override);
        addEntryButtons(rows, override);
        if (ScaleMeState.session().groupPickerOpen) addTypePicker(rows, override);

        rows.list.addComponent(new SectionHeaderComponent(rows.rowWidth, text("size"), true));
        rows.addSlider(Setting.ofObject(override, "scale", KEY + "scale", 1.0F, PreviewTarget.MOB_OVERRIDE));
        rows.addSlider(Setting.ofObject(override, "heldItemScale", KEY + "held_item_scale", 1.0F, PreviewTarget.MOB_OVERRIDE));
        rows.addVisibility(() -> override.visibility, value -> override.visibility = value, false);
        rows.addBottom(override);
    }

    private static void addEntryButtons(OverrideRows<MobOverride, Entry> rows, MobOverride override) {
        int gap = ScaleMeStyle.GAP;
        int width = (rows.rowWidth - gap * 2) / 3;
        Entity targeted = MobOverrideActions.targetedEntity();
        EmptyComponent row = rows.row();
        rows.place(row, button(text("add_targeted"), width, targeted == null ? text("add_targeted.none")
                : Component.translatable(KEY + "add_targeted.tooltip", targeted.getType().getDescription()), () -> {
            Entity entity = MobOverrideActions.targetedEntity();
            if (entity == null) return;
            rows.notice(MobOverrides.list().addEntry(override, MobOverrideActions.typeEntry(entity.getType())), entity.getType().getDescription());
            rows.screen.refresh();
        }), 0, targeted != null);
        rows.place(row, button(text("add_type"), width, text("add_type.tooltip"), () -> {
            ScaleMeState.session().groupPickerOpen = !ScaleMeState.session().groupPickerOpen;
            rows.screen.refresh();
        }), width + gap, true);
        rows.place(row, button(text("add_name"), rows.rowWidth - (width + gap) * 2, text("add_name.tooltip"), () -> {
            override.entries.add(new Entry(Type.NAME, ""));
            MobOverrides.changed();
            rows.screen.refresh();
        }), (width + gap) * 2, true);
        rows.list.addComponent(row);
    }

    private static void addTypePicker(OverrideRows<MobOverride, Entry> rows, MobOverride override) {
        GroupPickerComponent picker = new GroupPickerComponent(rows.rowWidth);
        for (EntityType<?> type : MobOverrideActions.pickableTypes()) {
            rows.addPickerOption(picker, override, MobOverrideActions.typeEntry(type), MobOverrideActions.typeIcon(type),
                    type.getDescription(), "type");
        }
        rows.list.addComponent(picker);
    }

    private static Component text(String key) {
        return Component.translatable(KEY + key);
    }
}
//?}
