package com.github.kdgaming0.scaleme.gui.component.settings;

//? if >=1.21.10 {
import com.daqem.uilib.api.widget.IWidget;
import com.daqem.uilib.gui.component.AbstractComponent;
import com.github.kdgaming0.scaleme.gui.ScaleMeState;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import com.github.kdgaming0.scaleme.gui.component.settings.PresetDropdownComponent.Header;
import com.github.kdgaming0.scaleme.gui.component.settings.PresetDropdownComponent.Option;
import com.github.kdgaming0.scaleme.gui.settings.PreviewTarget;
import com.github.kdgaming0.scaleme.gui.settings.Setting;
import com.github.kdgaming0.scaleme.util.SkyblockAreas;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static com.github.kdgaming0.scaleme.gui.component.settings.PresetDropdownComponent.OPTION_HEIGHT;
import static com.github.kdgaming0.scaleme.gui.component.settings.PresetDropdownComponent.TRAY_PADDING;

/**
 * The SkyBlock islands where Hide Other Players works: a field naming the chosen ones, which opens a tray of every
 * island visited so far. Clicking one switches it, and the tray stays open so several can be switched.
 */
public class IslandDropdownComponent extends AbstractComponent {
    private static final String KEY = "scaleme.screen.skyblock_area";

    private final boolean open;

    @SuppressWarnings("DataFlowIssue")
    public IslandDropdownComponent(int width, Setting setting, boolean enabled, Consumer<PreviewTarget> commit) {
        super(0, 0, width, ScaleMeStyle.ROW_HEIGHT);
        ScaleMeState state = ScaleMeState.session();
        open = state.islandsOpen && enabled;
        List<String> offered = SkyblockAreas.offered();
        List<String> chosen = new ArrayList<>();
        for (String area : offered) {
            if (SkyblockAreas.chosen(area)) chosen.add(area);
        }
        Component value = chosen.isEmpty() ? Component.translatable(KEY + ".none_chosen")
                : Component.literal(String.join(", ", chosen));

        Header header = new Header(width, setting.label(), setting.tooltip(), open, value, !chosen.isEmpty(),
                this::getHeight, () -> {
            state.islandsOpen = !state.islandsOpen;
            commit.accept(setting.target());
        });
        header.active = enabled;
        addWidget((IWidget) header);
        if (!open) return;

        int y = ScaleMeStyle.ROW_HEIGHT + 1;
        int optionWidth = width - TRAY_PADDING * 2;
        if (offered.isEmpty()) {
            Option none = new Option(TRAY_PADDING, y, optionWidth, Component.translatable(KEY + ".none"),
                    Component.translatable(KEY + ".hint"), false, () -> {
            });
            none.active = false;
            addWidget((IWidget) none);
            y += OPTION_HEIGHT;
        }
        for (String area : offered) {
            addWidget((IWidget) new Option(TRAY_PADDING, y, optionWidth, Component.literal(area),
                    Component.translatable(KEY + ".tooltip", area), SkyblockAreas.chosen(area), () -> {
                setting.set(SkyblockAreas.toggled(area));
                commit.accept(setting.target());
            }));
            y += OPTION_HEIGHT;
        }
        setHeight(y + TRAY_PADDING);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, int parentWidth, int parentHeight) {
        graphics.nextStratum();
        if (open) PresetDropdownComponent.extractTray(graphics, this, List.of());
    }
}
//?}
