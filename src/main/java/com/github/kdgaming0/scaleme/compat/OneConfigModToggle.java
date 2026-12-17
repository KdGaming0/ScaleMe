package com.github.kdgaming0.scaleme.compat;

//? if fabric {
import com.github.kdgaming0.scaleme.ScaleMe;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.util.ScaleGates;
import com.github.kdgaming0.scaleme.util.ThirdPersonCamera;
import org.polyfrost.oneconfig.api.toggle.v1.ModToggle;

public final class OneConfigModToggle implements ModToggle {

    @Override
    public boolean isEnabled() {
        return ScaleMeConfig.modEnabled;
    }

    @Override
    public void setEnabled(boolean enabled) {
        ScaleMeConfig.modEnabled = enabled;
        ScaleMeConfig.write(ScaleMe.MOD_ID);
        ScaleGates.refresh();
        if (!enabled) ThirdPersonCamera.resetZoom();
    }
}
//?}
