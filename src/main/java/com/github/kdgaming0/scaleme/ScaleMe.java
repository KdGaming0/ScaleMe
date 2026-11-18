package com.github.kdgaming0.scaleme;

import com.github.kdgaming0.scaleme.config.ConfigFiles;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import eu.midnightdust.lib.config.MidnightConfig;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ScaleMe implements ModInitializer {
    public static final String MOD_ID = "scaleme";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ConfigFiles.prepare();
        // MidnightLib 1.9.3, the newest build for 1.20.1, only has init.
        //? if >=1.21 {
        MidnightConfig.register(MOD_ID, ScaleMeConfig.class);
        //?} else
        //MidnightConfig.init(MOD_ID, ScaleMeConfig.class);
    }
}
