package com.github.kdgaming0.scaleme.platform;

import java.nio.file.Path;
//? if fabric {
import net.fabricmc.loader.api.FabricLoader;
//?} else {
/*import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
*///?}

// What Scale Me asks the mod loader. Each loader's events are wired in platform/fabric and platform/neoforge.
public final class Platform {
    private Platform() {
    }

    public static Path configDir() {
        //? if fabric {
        return FabricLoader.getInstance().getConfigDir();
        //?} else {
        /*return FMLPaths.CONFIGDIR.get();
        *///?}
    }

    public static boolean isModLoaded(String id) {
        //? if fabric {
        return FabricLoader.getInstance().isModLoaded(id);
        //?} else {
        /*return ModList.get().isLoaded(id);
        *///?}
    }

    public static boolean isDevelopment() {
        //? if fabric {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
        //?} else {
        /*return !FMLEnvironment.isProduction();
        *///?}
    }
}
