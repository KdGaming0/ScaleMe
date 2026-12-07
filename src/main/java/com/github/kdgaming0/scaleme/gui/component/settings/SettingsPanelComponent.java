package com.github.kdgaming0.scaleme.gui.component.settings;

//? if >=1.21.10 {
import com.daqem.uilib.api.widget.IWidget;
import com.daqem.uilib.gui.component.AbstractComponent;
import com.daqem.uilib.gui.component.EmptyComponent;
import com.daqem.uilib.gui.component.text.TextComponent;
import com.daqem.uilib.gui.widget.ButtonWidget;
import com.github.kdgaming0.scaleme.gui.component.RowParts;
import com.github.kdgaming0.scaleme.gui.OverrideKind;
import com.github.kdgaming0.scaleme.gui.ScaleMeScreen;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import com.github.kdgaming0.scaleme.config.override.ItemOverride;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.gui.component.overrides.NoteComponent;
import com.github.kdgaming0.scaleme.gui.ScaleMeState;
import com.github.kdgaming0.scaleme.gui.component.IconButton;
import com.github.kdgaming0.scaleme.gui.component.overrides.MobOverrideRows;
import com.github.kdgaming0.scaleme.gui.component.overrides.PlayerOverrideRows;
import com.github.kdgaming0.scaleme.gui.component.overrides.OverridePageRows;
import com.github.kdgaming0.scaleme.gui.component.overrides.OverrideRows;
import com.github.kdgaming0.scaleme.gui.component.share.ShareRows;
import com.github.kdgaming0.scaleme.gui.settings.Page;
import com.github.kdgaming0.scaleme.gui.settings.PreviewTarget;
import com.github.kdgaming0.scaleme.gui.settings.Setting;
import com.github.kdgaming0.scaleme.gui.settings.SettingRow;
import com.github.kdgaming0.scaleme.gui.settings.SettingsPages;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

/**
 * The settings side of the menu: page tabs, the settings list, and Reset Page / Share / Cancel / Done.
 */
public class SettingsPanelComponent extends AbstractComponent {
    private static final int SWAP_BUTTON_WIDTH = 20;
    private static final int SWAP_ICON_SIZE = 16;
    static final int GROUP_CAPTION_HEIGHT = 11;
    // The swap button stands this far above the tabs' bottom, clear of the separator.
    private static final int SEPARATOR_GAP = 2;
    private static final int TAB_PADDING = 10;
    private static final Component SWAP_TOOLTIP = Component.translatable("scaleme.screen.swap_side");
    private static final Component RESET_PAGE = Component.translatable("scaleme.screen.reset_page");
    private static final Component RESET_PAGE_TOOLTIP = Component.translatable("scaleme.screen.reset_page.tooltip");
    private static final Component SHARE = Component.translatable("scaleme.screen.share");
    private static final Component SHARE_TOOLTIP = Component.translatable("scaleme.screen.share.tooltip");
    private static final int RESET_ICON_SIZE = 16;
    private static final Component DONE_TOOLTIP = Component.translatable("scaleme.screen.done.tooltip");
    private static final Component PRESET_TIP = Component.translatable("scaleme.screen.preset.tip");
    private static final Component CUSTOM_HAND_OFF = Component.translatable("scaleme.screen.override.custom_hand_off");
    private static final int DONE_TEXT_ROOM = 8;
    private static final int FOOTER_TEXT_ROOM = 16;

    private final SettingsList list;
    private final int tabsY;
    // Where each tab starts, from the panel's left edge, so the separator can leave them out.
    private final int[] tabLefts;
    private final int[] tabWidths;

    public SettingsPanelComponent(ScaleMeScreen screen, int x, int width, int height, List<Page> pages, int selectedPage,
                                  double scroll) {
        super(x, 0, width, height);
        // The panel floats MARGIN in from the screen edges; its contents sit PADDING inside that.
        int inset = ScaleMeStyle.MARGIN + ScaleMeStyle.PADDING;
        int gap = ScaleMeStyle.GAP;
        int rowHeight = ScaleMeStyle.ROW_HEIGHT;
        int innerWidth = width - inset * 2;

        // Tabs start just inside the panel's top edge, like vanilla's tabs at the top of a screen.
        tabsY = ScaleMeStyle.MARGIN + ScaleMeStyle.PANEL_EDGE;
        tabWidths = tabWidths(pages, innerWidth - SWAP_BUTTON_WIDTH - gap * pages.size());
        tabLefts = new int[pages.size()];
        int tabX = inset;
        for (int i = 0; i < pages.size(); i++) {
            int page = i;
            tabLefts[i] = tabX;
            tabX += tabWidths[i] + gap;
            addWidget((IWidget) new TabWidget(tabLefts[i], tabsY, tabWidths[i], pages.get(i).title(),
                    screen.changed(pages.get(i)), () -> page == selectedPage, () -> screen.selectPage(page)));
        }
        // Sits on the separator under the tabs, like the unselected tabs do.
        int swapY = tabsY + TabWidget.HEIGHT - SEPARATOR_GAP - rowHeight;
        addWidget((IWidget) new IconButton(inset + innerWidth - SWAP_BUTTON_WIDTH, swapY, SWAP_BUTTON_WIDTH, rowHeight,
                SWAP_TOOLTIP, ScaleMeStyle.ICON_SWAP, SWAP_ICON_SIZE, false, screen::swapSide));

        int footerY = height - inset - rowHeight;
        Font font = Minecraft.getInstance().font;
        int shareWidth = font.width(SHARE) + FOOTER_TEXT_ROOM;
        int cancelWidth = font.width(CommonComponents.GUI_CANCEL) + FOOTER_TEXT_ROOM;
        int doneMinWidth = font.width(Component.translatable("scaleme.screen.done.count", 99)) + DONE_TEXT_ROOM;
        int resetWidth = font.width(RESET_PAGE) + FOOTER_TEXT_ROOM;
        boolean resetIcon = innerWidth - resetWidth - shareWidth - cancelWidth - gap * 3 < doneMinWidth;
        if (resetIcon) resetWidth = rowHeight;
        Page page = pages.get(selectedPage);
        ScaleMeState state = ScaleMeState.session();
        OverrideKind<?, ?> openList = screen.openList();
        ItemOverride openOverride = openList == OverrideKind.ITEMS ? state.openOverride : null;
        Runnable reset = () -> {
            (openOverride != null ? SettingsPages.overridePage() : page).reset();
            screen.commit(PreviewTarget.NONE);
        };
        AbstractWidget resetPage = resetIcon
                ? new IconButton(inset, footerY, resetWidth, rowHeight, RESET_PAGE, ScaleMeStyle.ICON_RESET, RESET_ICON_SIZE, false, reset)
                : new ButtonWidget(inset, footerY, resetWidth, rowHeight, RESET_PAGE, button -> reset.run());
        resetPage.setTooltip(Tooltip.create(RESET_PAGE_TOOLTIP));
        resetPage.active = !state.share.open && (openList == null || openOverride != null);
        addWidget((IWidget) resetPage);
        int shareX = resetWidth + gap;
        ButtonWidget share = new ButtonWidget(inset + shareX, footerY, shareWidth, rowHeight, SHARE, button -> {
            if (state.share.open) screen.closeShare();
            else screen.openShare();
        });
        share.setTooltip(Tooltip.create(SHARE_TOOLTIP));
        addWidget(share);
        int cancelX = shareX + shareWidth + gap;
        addWidget(new ButtonWidget(inset + cancelX, footerY, cancelWidth, rowHeight, CommonComponents.GUI_CANCEL,
                button -> screen.onClose()));
        int doneX = cancelX + cancelWidth + gap;
        int doneWidth = innerWidth - doneX;
        int changes = screen.changeCount();
        ButtonWidget done = new ButtonWidget(inset + doneX, footerY, doneWidth, rowHeight,
                doneLabel(changes, doneWidth), button -> screen.done());
        done.setTooltip(Tooltip.create(changes == 0 ? DONE_TOOLTIP : Component.translatable("scaleme.screen.done.tooltip.changes", changes)));
        addWidget(done);

        int listY = tabsY + TabWidget.HEIGHT + gap;
        list = new SettingsList(innerWidth, footerY - gap - listY);
        list.setX(inset);
        list.setY(listY);
        if (state.share.open) ShareRows.add(list, screen, list.rowWidth());
        else if (openList != null) addOverrideList(openList, screen);
        else addRows(page.rows(), screen);
        list.setScrollAmount(scroll);
        addWidget(list);
    }

    // The narrowest panel whose tabs show their whole titles.
    public static int minWidth(List<Page> pages) {
        Font font = Minecraft.getInstance().font;
        int tabs = 0;
        for (Page page : pages) tabs += font.width(page.title()) + TAB_PADDING + TabWidget.DOT_ROOM + ScaleMeStyle.GAP;
        return tabs + SWAP_BUTTON_WIDTH + (ScaleMeStyle.MARGIN + ScaleMeStyle.PADDING) * 2;
    }

    // Each tab is as wide as its title plus an equal share of the room left over, so a long title isn't cut short
    // while a short one has space to spare. With too little room, every tab gives up the same share.
    private static int[] tabWidths(List<Page> pages, int available) {
        Font font = Minecraft.getInstance().font;
        int[] widths = new int[pages.size()];
        int titles = 0;
        for (int i = 0; i < widths.length; i++) {
            widths[i] = font.width(pages.get(i).title());
            titles += widths[i];
        }
        int used = 0;
        for (int i = 0; i < widths.length; i++) {
            widths[i] += (available - titles) / widths.length;
            used += widths[i];
        }
        widths[widths.length - 1] += available - used;
        return widths;
    }

    // Done shows how many changes it saves, shortened to the number when the button is narrow.
    private static Component doneLabel(int changes, int width) {
        if (changes == 0) return CommonComponents.GUI_DONE;
        Component full = Component.translatable("scaleme.screen.done.changes", changes);
        if (Minecraft.getInstance().font.width(full) <= width - DONE_TEXT_ROOM) return full;
        return Component.translatable("scaleme.screen.done.count", changes);
    }

    public SettingsList getList() {
        return list;
    }

    private void addRows(List<SettingRow> rows, ScaleMeScreen screen) {
        Consumer<PreviewTarget> commit = screen::commit;
        int rowWidth = list.rowWidth();
        // Room for the ↺ button at the end of every row.
        int contentWidth = rowWidth - ResetWidget.WIDTH - ScaleMeStyle.GAP;
        for (SettingRow row : rows) {
            if (!row.visible().getAsBoolean()) continue;
            boolean enabled = row.enabled().getAsBoolean();

            switch (row) {
                case SettingRow.Header header ->
                        list.addComponent(new SectionHeaderComponent(rowWidth, header.title(), enabled));
                case SettingRow.Single single ->
                        list.addComponent(singleRow(rowWidth, contentWidth, single, enabled, commit));
                case SettingRow.Group group ->
                        list.addComponent(groupRow(rowWidth, contentWidth, group, enabled, commit));
                case SettingRow.Preset preset -> {
                    if (enabled && ScaleMeState.session().presetTip)
                        list.addComponent(new NoteComponent(rowWidth, PRESET_TIP));
                    list.addComponent(new PresetDropdownComponent(rowWidth, enabled, screen::refresh));
                    PresetDropdownComponent.addActions(list, rowWidth, enabled, screen::refresh);
                }
                case SettingRow.OverrideLink link -> list.addComponent(linkRow(screen, rowWidth, link.kind(), enabled));
                case SettingRow.AreaToggles areas -> addAreaRows(rowWidth, contentWidth, areas, enabled, commit);
            }
        }
    }

    private void addOverrideList(OverrideKind<?, ?> kind, ScaleMeScreen screen) {
        ScaleMeState state = ScaleMeState.session();
        int rowWidth = list.rowWidth();
        if (kind == OverrideKind.PLAYERS) {
            var players = new OverrideRows<>(list, screen, rowWidth, OverrideKind.PLAYERS, true);
            if (state.openPlayerOverride == null) players.addList();
            else PlayerOverrideRows.addPage(players, state.openPlayerOverride);
        } else if (kind == OverrideKind.MOBS) {
            var mobs = new OverrideRows<>(list, screen, rowWidth, OverrideKind.MOBS, true);
            if (state.openMobOverride == null) mobs.addList();
            else MobOverrideRows.addPage(mobs, state.openMobOverride);
        } else {
            // Only item overrides are greyed out while Custom Hand is off.
            var items = new OverrideRows<>(list, screen, rowWidth, OverrideKind.ITEMS, ScaleMeConfig.customHandEnabled);
            ItemOverride open = state.openOverride;
            if (open == null) {
                items.addList();
            } else {
                OverridePageRows.addTop(items, open);
                addRows(SettingsPages.overridePage().rows(), screen);
                items.addBottom(open);
            }
        }
    }

    private static EmptyComponent linkRow(ScaleMeScreen screen, int rowWidth, OverrideKind<?, ?> kind, boolean enabled) {
        MutableComponent label = Component.translatable(kind.key + "link", kind.list().all().size());
        if (screen.changed(kind.code)) label.append(Component.literal(" •").withColor(ScaleMeStyle.ACCENT));
        ButtonWidget button = new ButtonWidget(0, 0, rowWidth, ScaleMeStyle.ROW_HEIGHT, label, pressed -> screen.openList(kind));
        button.setTooltip(Tooltip.create(enabled ? kind.text("intro") : CUSTOM_HAND_OFF));
        EmptyComponent row = RowParts.row(rowWidth);
        RowParts.place(row, button, 0, 0, enabled);
        return row;
    }

    private static EmptyComponent singleRow(int rowWidth, int contentWidth, SettingRow.Single single, boolean enabled,
                                            Consumer<PreviewTarget> commit) {
        EmptyComponent row = RowParts.row(rowWidth);
        RowParts.place(row, widgetFor(single.setting(), contentWidth, null, commit), 0, 0, enabled);
        RowParts.place(row, new ResetWidget(single.settings(), enabled, commit), contentWidth + ScaleMeStyle.GAP, 0, true);
        return row;
    }

    // The islands field with its ↺, and under it how an island gets into the list.
    private void addAreaRows(int rowWidth, int contentWidth, SettingRow.AreaToggles areas, boolean enabled,
                             Consumer<PreviewTarget> commit) {
        IslandDropdownComponent islands = new IslandDropdownComponent(contentWidth, areas.setting(), enabled, commit);
        EmptyComponent row = new EmptyComponent(0, 0, rowWidth, islands.getHeight());
        row.addComponent(islands);
        RowParts.place(row, new ResetWidget(areas.settings(), enabled, commit), contentWidth + ScaleMeStyle.GAP, 0, true);
        list.addComponent(row);
        list.addComponent(new NoteComponent(rowWidth, Component.translatable("scaleme.screen.skyblock_area.hint")));
    }

    private static EmptyComponent groupRow(int rowWidth, int contentWidth, SettingRow.Group group, boolean enabled,
                                           Consumer<PreviewTarget> commit) {
        int count = group.settings().size();
        int gap = ScaleMeStyle.GAP;
        int sliderWidth = (contentWidth - gap * (count - 1)) / count;

        EmptyComponent row = new EmptyComponent(0, 0, rowWidth, GROUP_CAPTION_HEIGHT + ScaleMeStyle.ROW_HEIGHT);
        row.addComponent(new TextComponent(2, 1, group.title(), enabled ? ScaleMeStyle.SECONDARY_TEXT : ScaleMeStyle.TEXT_DISABLED));
        for (int i = 0; i < count; i++) {
            AbstractWidget slider = widgetFor(group.settings().get(i), sliderWidth, group.labels().get(i), commit);
            RowParts.place(row, slider, i * (sliderWidth + gap), GROUP_CAPTION_HEIGHT, enabled);
        }
        RowParts.place(row, new ResetWidget(group.settings(), enabled, commit), contentWidth + gap, GROUP_CAPTION_HEIGHT, true);
        return row;
    }

    private static AbstractWidget widgetFor(Setting setting, int width, @Nullable Component shortLabel, Consumer<PreviewTarget> commit) {
        Class<?> type = setting.type();
        if (type == boolean.class || type.isEnum()) return new ChoiceWidget(width, setting, commit);
        return new SliderWidget(width, setting, shortLabel, commit);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, int parentWidth, int parentHeight) {
        graphics.nextStratum();
        int left = getTotalX();
        int top = getTotalY();
        int margin = ScaleMeStyle.MARGIN;
        ScaleMeStyle.sprite(graphics, ScaleMeStyle.PANEL, left + margin, top + margin, getWidth() - margin * 2,
                getHeight() - margin * 2);

        // From the panel's inner edge to the other, but only between the tabs: unselected tabs carry the same
        // translucent line in their sprite, so drawing it under them too would double it.
        int edge = margin + ScaleMeStyle.PANEL_EDGE;
        int x = left + edge;
        for (int i = 0; i < tabLefts.length; i++) {
            int tabLeft = tabLefts[i];
            TabWidget.separator(graphics, x, left + tabLeft, top + tabsY);
            x = left + tabLeft + tabWidths[i];
        }
        TabWidget.separator(graphics, x, left + getWidth() - edge, top + tabsY);
    }
}
//?}
