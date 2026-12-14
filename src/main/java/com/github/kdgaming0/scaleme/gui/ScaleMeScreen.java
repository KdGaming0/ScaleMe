package com.github.kdgaming0.scaleme.gui;

//? if >=1.21.10 {
import com.daqem.uilib.gui.AbstractScreen;
import com.github.kdgaming0.scaleme.compat.OptionalHooks;
import com.github.kdgaming0.scaleme.config.override.ItemOverride;
import com.github.kdgaming0.scaleme.config.override.ItemOverrides;
import com.github.kdgaming0.scaleme.config.override.MobOverride;
import com.github.kdgaming0.scaleme.config.override.OverrideList;
import com.github.kdgaming0.scaleme.config.override.OverrideVisibility;
import com.github.kdgaming0.scaleme.config.override.MobOverrides;
import com.github.kdgaming0.scaleme.config.override.PlayerOverride;
import com.github.kdgaming0.scaleme.config.override.PlayerOverrides;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.config.SharePart;
import com.github.kdgaming0.scaleme.gui.component.preview.HandPreview;
import com.github.kdgaming0.scaleme.gui.component.preview.HintComponent;
import com.github.kdgaming0.scaleme.gui.component.preview.HookWarningComponent;
import com.github.kdgaming0.scaleme.gui.component.preview.ItemPickerComponent;
import com.github.kdgaming0.scaleme.gui.component.preview.LineupGroup;
import com.github.kdgaming0.scaleme.gui.component.preview.LineupPreviewComponent;
import com.github.kdgaming0.scaleme.gui.component.preview.LineupSlot;
import com.github.kdgaming0.scaleme.gui.component.preview.PreviewButtonsComponent;
import com.github.kdgaming0.scaleme.gui.component.preview.PreviewFrameComponent;
import com.github.kdgaming0.scaleme.gui.component.settings.SettingsList;
import com.github.kdgaming0.scaleme.gui.component.settings.SettingsPanelComponent;
import com.github.kdgaming0.scaleme.gui.settings.Page;
import com.github.kdgaming0.scaleme.gui.settings.PreviewTarget;
import com.github.kdgaming0.scaleme.gui.settings.SettingRow;
import com.github.kdgaming0.scaleme.gui.settings.SettingsPages;
import com.github.kdgaming0.scaleme.gui.settings.SettingsSnapshot;
import com.github.kdgaming0.scaleme.preview.MenuPreview;
import com.github.kdgaming0.scaleme.preview.PreviewHeldItem;
import com.github.kdgaming0.scaleme.preview.PreviewViewport;
import com.github.kdgaming0.scaleme.util.HandOverrides;
import com.github.kdgaming0.scaleme.util.Screens;
import com.github.kdgaming0.scaleme.util.ThirdPersonCamera;
import com.github.kdgaming0.scaleme.util.WelcomeNotice;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

/**
 * The live settings menu: the settings panel on one side and the current page's preview in the rest of the screen.
 * Settings are written to the config as they change, so the world behind the menu and the preview show them straight
 * away; Cancel puts the opening values back.
 * <p>
 * While open, the menu hides the HUD behind the lineup, switches the camera to suit each page, and fits the 3D view
 * into the preview area beside the panel. All of it is client-only and goes back to how it was when the menu closes,
 * through {@link MenuPreview#clear()}. The game isn't paused, so the hands can animate.
 * <p>
 * Sections, in order: opening, lifecycle, the preview pane, the game view and camera, navigation.
 */
public class ScaleMeScreen extends AbstractScreen {
    private static final Component TITLE = Component.translatable("scaleme.screen.title");
    private static final Component UNSAVED_TITLE = Component.translatable("scaleme.screen.unsaved.title");
    private static final Component UNSAVED_MESSAGE = Component.translatable("scaleme.screen.unsaved.message");
    private static final Component DISCARD = Component.translatable("scaleme.screen.unsaved.discard");
    private static final Component KEEP_EDITING = Component.translatable("scaleme.screen.unsaved.keep_editing");
    private static final Component AUTO_SWING = Component.translatable("scaleme.screen.swing.auto");
    private static final Component SWING_MAIN = Component.translatable("scaleme.screen.swing.main");
    private static final Component SWING_OFF = Component.translatable("scaleme.screen.swing.off");
    private static final Component ITEMS = Component.translatable("scaleme.screen.items");
    private static final Component PRESET_ITEMS = Component.translatable("scaleme.screen.items.preset");
    private static final Component OWN_ITEMS = Component.translatable("scaleme.screen.items.own");
    private static final Component GIVE_OVERRIDE = Component.translatable("scaleme.screen.override.give");
    private static final Component FIRST_PERSON_VIEW = Component.translatable("scaleme.screen.camera.first_person");
    private static final Component THIRD_PERSON_VIEW = Component.translatable("scaleme.screen.view.third_person");
    private static final Component PEACEFUL_MOBS = Component.translatable("scaleme.screen.hint.peaceful_mobs");
    private static final Component SAVED = Component.translatable("scaleme.screen.saved");
    private static final Component HELD_ITEMS_NEED_CUSTOM_HAND = Component.translatable("scaleme.screen.hint.held_items_custom_hand");
    private static final int OVERRIDE_BUTTON_WIDTH = 200;
    private static final int MOB_OVERRIDE_LINEUP_SIZE = 4;
    private static final int PLAYER_OVERRIDE_LINEUP_SIZE = 3;

    private final List<Page> pages = SettingsPages.all();
    private final SettingsSnapshot snapshot = new SettingsSnapshot(pages);
    private final ScaleMeState state = ScaleMeState.session();
    private final HandPreview handPreview = new HandPreview();
    private final Map<LineupGroup, List<LineupSlot>> lineup;
    private @Nullable List<LineupSlot> heldItemLineup;
    private final CameraType openedCamera;
    private final boolean openedHudHidden;
    private @Nullable SettingsList list;
    private @Nullable ItemPickerComponent itemPicker;
    private @Nullable PreviewTarget lastHovered;
    private ScaleMeConfig.ThirdPersonCrosshair viewShownForCrosshair;
    private boolean viewSwitchPending;
    // This build opened the name box, so a click that caused it gives the box the focus once the click is over.
    private boolean focusNameBox;
    private boolean shownItemEmpty;
    private boolean customHandShown = ScaleMeConfig.customHandEnabled;
    // The unsaved-changes prompt is open, and the menu comes back when it is answered with Keep Editing.
    private boolean confirming;
    // Done or Cancel was pressed, so the changes were already saved or put back.
    private boolean finished;

    // ---- Opening ----

    /**
     * Reopens where the menu was last left: the same page, scroll position and highlighted setting.
     */
    public ScaleMeScreen() {
        this(ScaleMeState.session().page(), false);
    }

    /**
     * Opens a page at the top, with nothing highlighted.
     */
    public ScaleMeScreen(int page) {
        this(page, true);
    }

    private ScaleMeScreen(int page, boolean fromTop) {
        super(TITLE);
        Minecraft minecraft = Minecraft.getInstance();
        if (fromTop) state.showPage(Math.clamp(page, 0, pages.size() - 1));
        lineup = LineupSlot.create(minecraft);
        openedCamera = minecraft.options.getCameraType();
        openedHudHidden = Screens.hudHidden();
        ThirdPersonCamera.resetZoom();
        WelcomeNotice.menuOpened();
    }

    /**
     * A rectangle on screen.
     */
    private record Frame(int x, int y, int width, int height) {
        /**
         * The part inside the frame sprite's edge.
         */
        Frame inner() {
            int edge = ScaleMeStyle.FRAME_EDGE;
            return new Frame(x + edge, y + edge, width - edge * 2, height - edge * 2);
        }
    }

    // ---- Lifecycle ----

    @Override
    protected void init() {
        ScaleMeStyle.clearTextCache();
        confirming = false;
        snapshot.refresh();
        forgetRemovedOverrides();
        itemPicker = null;
        applyGameView();
        shownItemEmpty = HandPreview.shownItem().isEmpty();
        Frame frame = previewFrame();
        MenuPreview.clearEntities();
        switch (mode()) {
            case LINEUP -> {
                OverrideKind<?, ?> list = openList();
                if (list == OverrideKind.MOBS) addMobOverrideLineup(frame);
                else if (list == OverrideKind.PLAYERS) addPlayerOverrideLineup(frame);
                else addLineup(frame);
            }
            case FIRST_PERSON -> addHandPreview(frame);
            case HELD_ITEMS -> addHeldItemPreview(frame);
            case CAMERA -> addCameraPreview(frame);
        }
        // In the bottom corner, which no preview puts buttons in.
        if (previewHookOff()) {
            Frame inner = frame.inner();
            addComponent(new HookWarningComponent(inner.x() + inner.width() - ScaleMeStyle.PADDING,
                    inner.y() + inner.height() - ScaleMeStyle.PADDING - font.lineHeight));
        }

        state.presets.nameBox = null;
        int panelWidth = panelWidth();
        SettingsPanelComponent panel = new SettingsPanelComponent(this, state.panelOnRight ? width - panelWidth : 0,
                panelWidth, height, pages, state.page(), state.scroll);
        addComponent(panel);
        list = panel.getList();

        super.init();
        focusNameBox = state.presets.takeFocusRequest();
        focusNameBox();
    }

    // An open list or override that was deleted, or put back by a paste, closes.
    private void forgetRemovedOverrides() {
        if (state.openList != null && !page().links(state.openList)) {
            state.openList = null;
            state.closeOverride();
        }
        if (state.openOverride != null && !ItemOverrides.all().contains(state.openOverride)) state.openOverride = null;
        if (state.openMobOverride != null && !MobOverrides.all().contains(state.openMobOverride))
            state.openMobOverride = null;
        if (state.openPlayerOverride != null && !PlayerOverrides.all().contains(state.openPlayerOverride))
            state.openPlayerOverride = null;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (viewSwitchPending) {
            viewSwitchPending = false;
            Boolean held = heldItemViewFor(state.target());
            if (held != null) showHeldItemView(held);
        }
        if (state.autoSwing && mode() == Page.PreviewMode.FIRST_PERSON) handPreview.tick(state.target());
        if (state.openOverride != null && HandPreview.shownItem().isEmpty() != shownItemEmpty) rebuild();
        if (state.presets.captionOutdated()) {
            state.presets.keepTyping();
            rebuild();
        }
        showSharedPart();
        MenuPreview.tick();
    }

    // 26.4 moved mouse coordinates and partial ticks onto GuiGraphicsExtractor.
    @Override
    //? if >=26.4 {
    public void extractRenderState(@NonNull GuiGraphicsExtractor graphics) {
        int mouseX = graphics.mouseX(), mouseY = graphics.mouseY();
    //?} else {
    /*public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
    *///?}
        PreviewTarget hovered = list != null ? list.hoveredTarget(mouseX, mouseY) : null;
        if (hovered != null) state.setTarget(hovered);
        showViewPreview(hovered);
        //? if >=26.4 {
        super.extractRenderState(graphics);
        //?} else {
        /*super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        *///?}
    }

    @Override
    //? if >=26.4 {
    public void extractBackground(@NonNull GuiGraphicsExtractor graphics) {
    //?} else {
    /*public void extractBackground(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
    *///?}
        // The lineup stands in front of the world, so the world behind it gets the game's menu blur.
        Page.PreviewMode mode = mode();
        if (mode != Page.PreviewMode.LINEUP && mode != Page.PreviewMode.HELD_ITEMS) return;
        //? if >=26.1 {
        extractBlurredBackground(graphics);
        //?} else
        //renderBlurredBackground(graphics);
    }

    @Override
    public boolean mouseClicked(@NonNull MouseButtonEvent event, boolean doubleClick) {
        focusNameBox = false;
        boolean handled = super.mouseClicked(event, doubleClick);
        focusNameBox();
        return handled;
    }

    private void focusNameBox() {
        if (!focusNameBox || state.presets.nameBox == null || list == null) return;
        setFocused(list);
        list.setFocused(state.presets.nameBox);
    }

    // The mouse wheel over the Hand page's preview switches the item shown in your hand, like the hotbar; over the
    // item picker's off-hand line it switches the off-hand instead.
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (super.mouseScrolled(mouseX, mouseY, scrollX, scrollY)) return true;
        int panelWidth = panelWidth();
        boolean overPreview = state.panelOnRight ? mouseX < width - panelWidth : mouseX >= panelWidth;
        if (!handPageShown() || !overPreview || scrollY == 0.0D) return false;
        int step = scrollY < 0.0D ? 1 : -1;
        if (itemPicker != null && itemPicker.isOverOffHandLine(mouseX, mouseY))
            PreviewHeldItem.showNextOffHandItem(step);
        else PreviewHeldItem.showNextItem(step);
        return true;
    }

    @Override
    public void onClose() {
        if (!snapshot.hasChanges()) {
            close();
            return;
        }

        confirming = true;
        boolean[] answered = {false};
        Screens.open(new ConfirmScreen(discard -> {
            answered[0] = true;
            if (discard) cancel();
            else Screens.open(this);
        }, UNSAVED_TITLE, UNSAVED_MESSAGE, DISCARD, KEEP_EDITING) {
            @Override
            public void removed() {
                super.removed();
                if (!answered[0]) leaveUnconfirmed();
            }
        });
    }

    @Override
    public void removed() {
        super.removed();
        rememberScroll();
        minecraft.options.setCameraType(openedCamera);
        Screens.setHudHidden(openedHudHidden);
        MenuPreview.clear();
        ScaleMeStyle.clearTextCache();
        if (!confirming && !finished) leaveUnconfirmed();
    }

    // Closed some other way than Done or Cancel, such as by another screen: the changes are put back.
    private void leaveUnconfirmed() {
        state.share.finish(false);
        snapshot.discard();
        endPreview();
    }

    private void endPreview() {
        state.presetTip = false;
        PreviewHeldItem.clear();
        state.leavePage();
    }

    public void cancel() {
        finished = true;
        state.share.finish(false);
        snapshot.discard();
        close();
    }

    public void done() {
        boolean changed = snapshot.hasChanges();
        finished = true;
        state.share.finish(true);
        snapshot.save();
        close();
        if (changed) Screens.overlay(SAVED);
    }

    private void close() {
        endPreview();
        Screens.open(null);
    }

    private void rebuild() {
        rememberScroll();
        clearAndInit();
    }

    private void clearAndInit() {
        clear();
        init();
    }

    private void rememberScroll() {
        if (list != null) state.scroll = list.scrollAmount();
    }

    // ---- The preview pane ----

    /**
     * Where the preview frame goes: beside the panel, MARGIN in from the screen edges. The panel keeps its own margin,
     * so the side next to it needs none.
     */
    private Frame previewFrame() {
        int margin = ScaleMeStyle.MARGIN;
        int left = state.panelOnRight ? margin : panelWidth();
        int right = state.panelOnRight ? width - panelWidth() : width - margin;
        return new Frame(left, margin, right - left, height - margin * 2);
    }

    private int panelWidth() {
        int usual = ScaleMeStyle.panelWidth(width);
        return Math.clamp(SettingsPanelComponent.minWidth(pages), usual, Math.max(usual, width / 2));
    }

    // Whether a hook the preview needs was turned off, so the preview may look different from the game.
    private static boolean previewHookOff() {
        return OptionalHooks.isOff(MenuPreview.VIEW_HOOK) || OptionalHooks.isOff(MenuPreview.HUD_HOOK)
                || OptionalHooks.isOff(MenuPreview.OVERLAY_HOOK);
    }

    // The lineup has no single frame to hang its buttons from, so they get a box of their own at the top.
    private void addLineup(Frame frame) {
        // The Labels group is about name tags, so its mob keeps its own size.
        for (LineupSlot slot : lineup.get(LineupGroup.LABELS)) {
            if (slot.entity() instanceof Mob mob) MenuPreview.show(mob, () -> 1.0D, null, null);
        }
        dropPreviewItems();
        List<LineupGroup> shownGroups = page().lineupGroups();
        if (!shownGroups.contains(state.lineupGroup) && page().lineupGroup() != null)
            state.lineupGroup = page().lineupGroup();
        PreviewButtonsComponent groups = new PreviewButtonsComponent(frame.x(), frame.width(), frame.y(), false);
        for (LineupGroup group : shownGroups) {
            groups.add(group.title(), () -> state.lineupGroup == group, () -> state.lineupGroup = group);
        }
        int lineupY = groups.bottom() + ScaleMeStyle.GAP;
        // Items only bob while Bob Dropped Items is hovered, so they otherwise sit still on the floor line.
        addComponent(new LineupPreviewComponent(frame.x(), lineupY, frame.width(), frame.y() + frame.height() - lineupY,
                () -> lineup.get(state.lineupGroup), state::target, slot -> false,
                () -> ScaleMeConfig.droppedItemBobbing && lastHovered == PreviewTarget.ITEM_BOBBING));
        addComponent(groups);
        addComponent(new HintComponent(frame.x(), lineupY + ScaleMeStyle.FRAME_EDGE, frame.width(),
                () -> state.lineupGroup == LineupGroup.MOBS ? peacefulMobsHint() : null));
    }

    private void addMobOverrideLineup(Frame frame) {
        MobOverride open = state.openMobOverride;
        List<LineupSlot> slots = open == null ? List.of()
                : LineupSlot.forTypes(minecraft, open.entityTypes(), MOB_OVERRIDE_LINEUP_SIZE);
        // A name-only override could match any mob, so it shows the usual mobs.
        addOverrideLineup(frame, slots.isEmpty() ? lineup.get(LineupGroup.MOBS) : slots, PreviewTarget.MOB_OVERRIDE,
                open == null ? null : new OpenOverride(() -> open.scale, null, () -> open.heldItemScale,
                        () -> open.visibility == OverrideVisibility.HIDE), this::peacefulMobsHint);
    }

    private void addPlayerOverrideLineup(Frame frame) {
        PlayerOverride open = state.openPlayerOverride;
        List<LineupSlot> slots = open == null ? List.of()
                : LineupSlot.forNames(minecraft, open.names(), PLAYER_OVERRIDE_LINEUP_SIZE);
        addOverrideLineup(frame, slots.isEmpty() ? lineup.get(LineupGroup.PLAYERS).subList(1, 3) : slots, PreviewTarget.PLAYER_OVERRIDE,
                open == null ? null : new OpenOverride(() -> open.scale, () -> open.nameTagScale, () -> open.heldItemScale,
                        () -> open.visibility == OverrideVisibility.HIDE), () -> null);
    }

    // The sizes of the player or entity override whose page is open, read live so its sliders show at once.
    private record OpenOverride(DoubleSupplier scale, @Nullable DoubleSupplier tag, DoubleSupplier heldItem,
                                BooleanSupplier hidden) {
    }

    // Its entities show its sizes, holding a sword and shield, even while it is off or another override would win.
    private void addOverrideLineup(Frame frame, List<LineupSlot> shown, PreviewTarget target, @Nullable OpenOverride open,
                                   Supplier<@Nullable Component> fallbackHint) {
        dropPreviewItems();
        if (open != null) {
            for (LineupSlot slot : shown) {
                MenuPreview.show(slot.entity(), open.scale(), open.tag(), open.heldItem());
                slot.hold(new ItemStack(Items.IRON_SWORD), new ItemStack(Items.SHIELD));
            }
        }
        addComponent(new LineupPreviewComponent(frame.x(), frame.y(), frame.width(), frame.height(), () -> shown,
                () -> open == null ? PreviewTarget.NONE : target,
                slot -> open != null && open.hidden().getAsBoolean(), () -> false));
        addComponent(new HintComponent(frame.x(), frame.y() + ScaleMeStyle.FRAME_EDGE, frame.width(), () -> {
            // A notice first, then why its Held Item Size doesn't show, then the fallback.
            if (state.notice != null) return state.notice;
            boolean heldItemHidden = open != null && open.heldItem().getAsDouble() != 1.0D && !ScaleMeConfig.customHandEnabled;
            return heldItemHidden ? HELD_ITEMS_NEED_CUSTOM_HAND : fallbackHint.get();
        }));
    }

    // An override's preview hands the shared lineup entities items, so every lineup takes them back first.
    private void dropPreviewItems() {
        for (List<LineupSlot> slots : lineup.values()) {
            for (LineupSlot slot : slots) slot.hold(ItemStack.EMPTY, ItemStack.EMPTY);
        }
    }

    // Peaceful stops hostile mobs from being created, so the lineup can't show them.
    private @Nullable Component peacefulMobsHint() {
        return minecraft.level != null && minecraft.level.getDifficulty() == Difficulty.PEACEFUL ? PEACEFUL_MOBS : null;
    }

    private void addHeldItemPreview(Frame frame) {
        if (heldItemLineup == null) heldItemLineup = LineupSlot.heldItems(minecraft);
        List<LineupSlot> slots = heldItemLineup;
        // The first holder stands in for you.
        MenuPreview.setOwnerStandIn(slots.getFirst().entity());
        PreviewButtonsComponent views = viewButtons(frame.y(), false, frame.x(), frame.width());
        addComponent(views);
        int lineupY = addItemControls(frame, views.bottom() + ScaleMeStyle.GAP);
        addComponent(new LineupPreviewComponent(frame.x(), lineupY, frame.width(), frame.y() + frame.height() - lineupY,
                () -> {
                    Player self = minecraft.player;
                    if (self != null) {
                        ItemStack main = PreviewHeldItem.mainHand(self, self.getMainHandItem());
                        ItemStack off = PreviewHeldItem.offHand(self, self.getOffhandItem());
                        for (LineupSlot slot : slots) slot.hold(main, off);
                    }
                    return slots;
                }, state::target));
        addComponent(new HintComponent(frame.x(), lineupY + ScaleMeStyle.FRAME_EDGE, frame.width(),
                () -> state.notice != null ? state.notice : peacefulMobsHint()));
    }

    private void addHandPreview(Frame frame) {
        PreviewButtonsComponent views = viewButtons(frame.inner().y(), true, frame.x(), frame.width());
        PreviewButtonsComponent swings = new PreviewButtonsComponent(frame.x(), frame.width(), views.bottom() + ScaleMeStyle.GAP, false)
                .add(() -> Component.translatable("options.generic_value", AUTO_SWING,
                                state.autoSwing ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF),
                        () -> false, () -> state.autoSwing = !state.autoSwing)
                .add(SWING_MAIN, () -> false, () -> HandPreview.swing(InteractionHand.MAIN_HAND))
                .add(SWING_OFF, () -> false, () -> HandPreview.swing(InteractionHand.OFF_HAND));

        addComponent(new PreviewFrameComponent(frame.x(), frame.y(), frame.width(), frame.height()));
        addComponent(views);
        addComponent(swings);
        int hintY = addItemControls(frame, swings.bottom() + ScaleMeStyle.GAP);
        addComponent(new HintComponent(frame.x(), hintY, frame.width(),
                () -> state.notice != null ? state.notice : HandPreview.hint(state.target())));
    }

    private PreviewButtonsComponent viewButtons(int top, boolean hanging, int x, int width) {
        return new PreviewButtonsComponent(x, width, top, hanging)
                .add(FIRST_PERSON_VIEW, () -> !state.heldItemView, () -> showHeldItemView(false))
                .add(THIRD_PERSON_VIEW, () -> state.heldItemView, () -> showHeldItemView(true));
    }

    private void showHeldItemView(boolean shown) {
        if (state.heldItemView == shown) return;
        state.heldItemView = shown;
        rebuild();
    }

    // The item source, the item picker and the override button, shared by the first- and third-person Hand previews.
    private int addItemControls(Frame frame, int top) {
        PreviewButtonsComponent source = new PreviewButtonsComponent(frame.x(), frame.width(), top, false)
                .add(() -> Component.translatable("options.generic_value", ITEMS, state.presetItems ? PRESET_ITEMS : OWN_ITEMS),
                        () -> false, () -> PreviewHeldItem.show(state.presetItems = !state.presetItems));
        ItemPickerComponent items = new ItemPickerComponent(frame.x(), frame.width(), source.bottom() + ScaleMeStyle.GAP);
        itemPicker = items;
        addComponent(source);
        addComponent(items);
        int bottom = items.bottom() + ScaleMeStyle.GAP;
        if (state.openOverride == null && ScaleMeConfig.customHandEnabled && !state.heldItemView) {
            PreviewButtonsComponent override = overrideButton(frame, bottom);
            addComponent(override);
            bottom = override.bottom() + ScaleMeStyle.GAP;
        }
        return bottom;
    }

    private PreviewButtonsComponent overrideButton(Frame frame, int top) {
        return new PreviewButtonsComponent(frame.x(), frame.width(), top, false, OVERRIDE_BUTTON_WIDTH)
                .add(() -> {
                    ItemOverride override = HandOverrides.anyOverrideFor(HandPreview.shownItem());
                    return override == null ? GIVE_OVERRIDE
                            : Component.translatable("scaleme.screen.override.open", OverrideKind.ITEMS.displayName(override));
                }, () -> HandPreview.shownItem().isEmpty(), () -> {
                    ItemStack item = HandPreview.shownItem();
                    ItemOverride override = HandOverrides.anyOverrideFor(item);
                    openOverride(override != null ? override : ItemOverrides.create(item));
                });
    }

    private void addCameraPreview(Frame frame) {
        PreviewButtonsComponent cameras = new PreviewButtonsComponent(frame.x(), frame.width(), frame.inner().y(), true);
        for (CameraType camera : CameraType.values()) {
            Component label = Component.translatable("scaleme.screen.camera." + camera.name().toLowerCase(Locale.ROOT));
            cameras.add(label, () -> minecraft.options.getCameraType() == camera, () -> setCamera(camera));
        }
        addComponent(new PreviewFrameComponent(frame.x(), frame.y(), frame.width(), frame.height()));
        addComponent(cameras);
    }

    // ---- The game view and camera ----

    private Page.PreviewMode mode() {
        OverrideKind<?, ?> list = openList();
        if (list == OverrideKind.MOBS || list == OverrideKind.PLAYERS) return Page.PreviewMode.LINEUP;
        Page.PreviewMode mode = page().mode();
        return mode == Page.PreviewMode.FIRST_PERSON && state.heldItemView ? Page.PreviewMode.HELD_ITEMS : mode;
    }

    private boolean handPageShown() {
        Page.PreviewMode mode = mode();
        return mode == Page.PreviewMode.FIRST_PERSON || mode == Page.PreviewMode.HELD_ITEMS;
    }

    // The HUD, shown items, edited override, viewport and camera for the page shown, set on every build.
    private void applyGameView() {
        Page.PreviewMode mode = mode();
        boolean lineupShown = mode == Page.PreviewMode.LINEUP || mode == Page.PreviewMode.HELD_ITEMS;
        Screens.setHudHidden(lineupShown || openedHudHidden);
        if (handPageShown()) PreviewHeldItem.show(state.presetItems);
        else PreviewHeldItem.clear();
        MenuPreview.setEdited(openList() == OverrideKind.ITEMS ? state.openOverride : null);
        if (lineupShown) {
            PreviewViewport.clear();
        } else {
            Frame inner = previewFrame().inner();
            PreviewViewport.set(width, inner.x(), inner.width(), inner.y(), inner.height());
        }
        minecraft.options.setCameraType(switch (mode) {
            case LINEUP, HELD_ITEMS -> openedCamera;
            case FIRST_PERSON -> CameraType.FIRST_PERSON;
            case CAMERA -> state.viewCamera;
        });
    }

    // What the hovered row affects: the block pose, an overlay, and the camera, switched only when the mouse enters it.
    private void showViewPreview(@Nullable PreviewTarget hovered) {
        boolean entered = hovered != null && hovered != lastHovered;
        lastHovered = hovered;
        if (entered && handPageShown()) {
            Boolean held = heldItemViewFor(hovered);
            if (held != null && held != state.heldItemView) viewSwitchPending = true;
        }
        MenuPreview.setBlockPose(handPageShown() && state.target() == PreviewTarget.SWORD_BLOCKING);
        PreviewTarget target = mode() == Page.PreviewMode.CAMERA ? state.target() : PreviewTarget.NONE;
        //? if >=26.1
        MenuPreview.setOverlay(overlayFor(target));
        boolean crosshairChanged = target == PreviewTarget.THIRD_PERSON_CROSSHAIR
                && ScaleMeConfig.thirdPersonCrosshair != viewShownForCrosshair;
        viewShownForCrosshair = ScaleMeConfig.thirdPersonCrosshair;
        if (!entered && !crosshairChanged) return;

        CameraType camera = viewFor(target);
        if (camera != null) setCamera(camera);
    }

    // Third-person item rows show the lineup and first-person hand rows the hands; other rows leave the view as it is.
    private static @Nullable Boolean heldItemViewFor(PreviewTarget target) {
        return switch (target) {
            case HELD_ITEMS, OWN_PLAYER, OTHER_PLAYER, NPC, HOSTILE_MOB -> true;
            case MAIN_HAND, OFF_HAND, BOTH_HANDS, EMPTY_HAND -> false;
            default -> null;
        };
    }

    // The camera that shows a row best, or null to keep the current one.
    private @Nullable CameraType viewFor(PreviewTarget target) {
        boolean firstPerson = minecraft.options.getCameraType().isFirstPerson();
        return switch (target) {
            //? if >=26.1
            case FIRE_OVERLAY, PUMPKIN_OVERLAY, UNDERWATER_OVERLAY, SPYGLASS_OVERLAY -> CameraType.FIRST_PERSON;
            case CAMERA_DISTANCE -> firstPerson ? CameraType.THIRD_PERSON_BACK : null;
            case THIRD_PERSON_CROSSHAIR -> switch (ScaleMeConfig.thirdPersonCrosshair) {
                case OFF, BACK -> CameraType.THIRD_PERSON_BACK;
                case FRONT -> CameraType.THIRD_PERSON_FRONT;
                case BOTH -> firstPerson ? CameraType.THIRD_PERSON_BACK : null;
            };
            default -> null;
        };
    }

    //? if >=26.1 {
    private static MenuPreview.Overlay overlayFor(PreviewTarget target) {
        return switch (target) {
            case FIRE_OVERLAY -> MenuPreview.Overlay.FIRE;
            case PUMPKIN_OVERLAY -> MenuPreview.Overlay.PUMPKIN;
            case POWDER_SNOW_OVERLAY -> MenuPreview.Overlay.POWDER_SNOW;
            case PORTAL_OVERLAY -> MenuPreview.Overlay.PORTAL;
            case UNDERWATER_OVERLAY -> MenuPreview.Overlay.UNDERWATER;
            case SPYGLASS_OVERLAY -> MenuPreview.Overlay.SPYGLASS;
            case TOTEM_ANIMATION -> MenuPreview.Overlay.TOTEM;
            default -> MenuPreview.Overlay.NONE;
        };
    }
    //?}

    private void setCamera(CameraType camera) {
        state.viewCamera = camera;
        minecraft.options.setCameraType(camera);
    }

    private boolean isOpen() {
        return Screens.current() == this;
    }

    // ---- Navigation, called by the panel ----

    private Page page() {
        return pages.get(state.page());
    }

    /**
     * The override list shown in place of the current page's rows, or null when the page itself is shown.
     */
    public @Nullable OverrideKind<?, ?> openList() {
        return state.openList != null && page().links(state.openList) ? state.openList : null;
    }

    public void selectPage(int page) {
        state.share.closePage();
        state.closeOverride();
        state.openList = null;
        state.showPage(page);
        // Picking a tab that names a lineup group shows that group.
        LineupGroup group = page().lineupGroup();
        if (group != null) state.lineupGroup = group;
        showPage(page);
    }

    public void openOverride(ItemOverride override) {
        rememberPageScroll();
        state.openList = OverrideKind.ITEMS;
        state.openOverride = override;
        for (int i = 0; i < pages.size(); i++) {
            if (pages.get(i).links(OverrideKind.ITEMS)) showPage(i);
        }
        PreviewHeldItem.showMatching(item -> HandOverrides.matches(override, item));
    }

    public void openList(OverrideKind<?, ?> kind) {
        rememberPageScroll();
        state.closeOverride();
        state.openList = kind;
        showPage(state.page());
    }

    /**
     * Back from a list to the page it was opened from, scrolled to where it was.
     */
    public void closeList() {
        state.closeOverride();
        state.openList = null;
        state.leavePage();
        state.showPage(state.page());
        state.scroll = state.pageScroll;
        clearAndInit();
    }

    public void openMobOverride(MobOverride override) {
        state.openMobOverride = override;
        showPage(state.page());
    }

    public void openPlayerOverride(PlayerOverride override) {
        state.openPlayerOverride = override;
        showPage(state.page());
    }

    public void showOverrideList() {
        state.closeOverride();
        showPage(state.page());
    }

    private void rememberPageScroll() {
        if (openList() == null && !state.share.open && list != null) state.pageScroll = list.scrollAmount();
    }

    private void showPage(int page) {
        state.leavePage();
        state.showPage(page);
        clearAndInit();
    }

    public void openShare() {
        rememberPageScroll();
        state.closeOverride();
        state.openList = null;
        state.leavePage();
        state.share.openPage();
        state.scroll = 0.0D;
        clearAndInit();
    }

    public void closeShare() {
        state.share.closePage();
        state.leavePage();
        state.scroll = state.pageScroll;
        clearAndInit();
    }

    // Hovering a part on the Share page shows the tab that holds it, switched here rather than mid-render.
    private void showSharedPart() {
        SharePart part = state.share.open ? state.share.hovered : null;
        state.share.hovered = null;
        if (part == null) return;
        int page = pageFor(part);
        LineupGroup group = part == SharePart.ENTITIES ? LineupGroup.MOBS : part == SharePart.PLAYERS ? LineupGroup.PLAYERS
                : pages.get(page).lineupGroup();
        if (page == state.page() && (group == null || group == state.lineupGroup)) return;
        double scroll = list != null ? list.scrollAmount() : 0.0D;
        state.showPage(page);
        if (group != null) state.lineupGroup = group;
        state.scroll = scroll;
        clearAndInit();
    }

    private int pageFor(SharePart part) {
        for (int i = 0; i < pages.size(); i++) {
            Page page = pages.get(i);
            boolean holds = part.isTab() ? page.settings().anyMatch(setting -> part.fields().contains(setting.field()))
                    : part.overrides() != null ? page.rows().stream().anyMatch(row -> row instanceof SettingRow.OverrideLink link && link.kind().code == part.overrides())
                    : page.rows().stream().anyMatch(row -> row instanceof SettingRow.Preset);
            if (holds) return i;
        }
        return state.page();
    }

    public boolean changed(Page page) {
        return snapshot.changed(page);
    }

    public boolean changed(OverrideList<?, ?> kind) {
        return snapshot.changed(kind);
    }

    public int changeCount() {
        return snapshot.changeCount();
    }

    public void commit(PreviewTarget target) {
        if (ScaleMeConfig.customHandEnabled && !customHandShown) state.presetTip = true;
        customHandShown = ScaleMeConfig.customHandEnabled;
        state.presets.forgetLoaded();
        state.setTarget(target);
        if (isOpen()) rebuild();
    }

    public void refresh() {
        // Loading a preset is what the tip suggests, so it has done its job.
        if (state.presets.loaded() != null) state.presetTip = false;
        state.setTarget(PreviewTarget.BOTH_HANDS);
        if (isOpen()) rebuild();
    }

    public void swapSide() {
        state.panelOnRight = !state.panelOnRight;
        rebuild();
    }
}
//?}
