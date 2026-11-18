package com.github.kdgaming0.scaleme.gui;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.config.ItemOverride;
import com.github.kdgaming0.scaleme.config.MobOverride;
import com.github.kdgaming0.scaleme.config.PlayerOverride;
import com.github.kdgaming0.scaleme.gui.component.preview.LineupGroup;
import com.github.kdgaming0.scaleme.gui.settings.PreviewTarget;
import net.minecraft.client.CameraType;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/**
 * What the menu remembers between rebuilds, and between openings in the same session.
 */
public final class ScaleMeState {
    private static final ScaleMeState SESSION = new ScaleMeState();

    public double scroll;
    public boolean panelOnRight;
    public CameraType viewCamera = CameraType.THIRD_PERSON_BACK;
    public LineupGroup lineupGroup = LineupGroup.PLAYERS;
    public boolean autoSwing = true;
    public boolean presetItems = true;
    public boolean heldItemView;
    public ItemOverride openOverride;
    /**
     * The override list shown in place of the page's own rows, or null for the page itself.
     */
    public @Nullable OverrideKind<?, ?> openList;
    // Where the page was scrolled to when a list was opened, so going back returns there.
    public double pageScroll;
    // Custom Hand was turned on in this menu, so the Presets row suggests starting from a preset.
    public boolean presetTip;
    public MobOverride openMobOverride;
    public PlayerOverride openPlayerOverride;
    public boolean groupPickerOpen;
    public Component notice;
    public final PresetChoice presets = new PresetChoice();
    public final ShareChoice share = new ShareChoice();
    private int page;
    private PreviewTarget target = PreviewTarget.NONE;

    private ScaleMeState() {
    }

    public static ScaleMeState session() {
        return SESSION;
    }

    public int page() {
        return page;
    }

    public void showPage(int page) {
        this.page = page;
        this.scroll = 0.0D;
        this.target = PreviewTarget.NONE;
    }

    public void closeOverride() {
        openOverride = null;
        openMobOverride = null;
        openPlayerOverride = null;
    }

    public void leavePage() {
        presets.close();
        groupPickerOpen = false;
        notice = null;
    }

    public PreviewTarget target() {
        return target;
    }

    public void setTarget(PreviewTarget target) {
        this.target = target;
        LineupGroup group = LineupGroup.showing(target);
        if (group != null) lineupGroup = group;
    }
}
//?}
