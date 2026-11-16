package com.github.kdgaming0.scaleme.gui.component.settings;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import com.github.kdgaming0.scaleme.gui.component.IconButton;
import com.github.kdgaming0.scaleme.gui.settings.PreviewTarget;
import com.github.kdgaming0.scaleme.gui.settings.Setting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.function.Consumer;

public class ResetWidget extends IconButton {
    @SuppressWarnings("SuspiciousNameCombination")
    public static final int WIDTH = ScaleMeStyle.ROW_HEIGHT;
    private static final Component LABEL = Component.translatable("scaleme.screen.reset");
    private static final int ICON_SIZE = 16;

    private final List<Setting> settings;
    private final boolean enabled;

    public ResetWidget(List<Setting> settings, boolean enabled, Consumer<PreviewTarget> onCommit) {
        super(0, 0, WIDTH, ScaleMeStyle.ROW_HEIGHT, LABEL, ScaleMeStyle.ICON_RESET, ICON_SIZE, false, () -> {
            settings.forEach(Setting::reset);
            onCommit.accept(settings.getFirst().target());
        });
        this.settings = settings;
        this.enabled = enabled;
    }

    private boolean anyChanged() {
        for (Setting setting : settings) {
            if (!setting.isDefault()) return true;
        }
        return false;
    }

    @Override
    protected void extractContents(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        active = enabled && anyChanged();
        super.extractContents(graphics, mouseX, mouseY, partialTick);
    }
}
//?}
