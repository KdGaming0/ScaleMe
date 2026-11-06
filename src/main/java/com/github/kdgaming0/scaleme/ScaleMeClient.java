package com.github.kdgaming0.scaleme;

import com.github.kdgaming0.scaleme.command.ScaleMeCommands;
import net.fabricmc.api.ClientModInitializer;

//? if >=1.21.9
import com.github.kdgaming0.scaleme.util.HypixelLocation;

public class ScaleMeClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ScaleMeCommands.register();
        //? if >=1.21.9
        HypixelLocation.register();
    }
}
