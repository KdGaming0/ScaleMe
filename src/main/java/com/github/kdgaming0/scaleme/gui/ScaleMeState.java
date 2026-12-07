package com.github.kdgaming0.scaleme.gui;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.config.override.ItemOverride;
import com.github.kdgaming0.scaleme.config.override.MobOverride;
import com.github.kdgaming0.scaleme.config.override.PlayerOverride;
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
    public @Nullable OverrideKind<?, ?> openList;
    public double pageScroll;
    public boolean presetTip;
    public MobOverride openMobOverride;
    public PlayerOverride openPlayerOverride;
    public boolean groupPickerOpen;
    public boolean islandsOpen;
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
        islandsOpen = false;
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
