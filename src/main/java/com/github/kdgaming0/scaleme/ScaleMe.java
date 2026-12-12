package com.github.kdgaming0.scaleme;

import com.github.kdgaming0.scaleme.config.ConfigFiles;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.config.SharePart;
import eu.midnightdust.lib.config.MidnightConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ScaleMe {
    public static final String MOD_ID = "scaleme";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private ScaleMe() {
    }

    /**
     * Runs first, from each loader's entrypoint in platform/, before anything reads the settings.
     */
    public static void init() {
        ConfigFiles.prepare();
        SharePart.recordDefaults();
        // MidnightLib 1.9.3, the newest build for 1.20.1, only has init.
        //? if >=1.21 {
        MidnightConfig.register(MOD_ID, ScaleMeConfig.class);
        //?} else
        //MidnightConfig.init(MOD_ID, ScaleMeConfig.class);
    }
}
