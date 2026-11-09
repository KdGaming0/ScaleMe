package com.github.kdgaming0.scaleme.gui;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.gui.component.preview.LineupGroup;
import com.github.kdgaming0.scaleme.gui.settings.PreviewTarget;
import net.minecraft.client.CameraType;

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
