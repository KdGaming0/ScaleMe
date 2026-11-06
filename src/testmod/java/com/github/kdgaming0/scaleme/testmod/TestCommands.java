package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.util.HypixelLocation;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;
//? if >=26.1 {
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;
//?} else
//import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

import java.util.Locale;

final class TestCommands {
    private TestCommands() {}

    // /scaleme testzone <zone>. Adds to the mod's own /scaleme, and only exists in the test instance.
    static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            LiteralArgumentBuilder<FabricClientCommandSource> testZone = literal("testzone");
            for (HypixelLocation.Zone zone : HypixelLocation.Zone.values()) {
                testZone.then(literal(zone.name().toLowerCase(Locale.ROOT)).executes(context -> {
                    TestZone.set(zone);
                    context.getSource().sendFeedback(Component.literal("Test zone: " + zone));
                    return 1;
                }));
            }
            dispatcher.register(literal("scaleme").then(testZone));
        });
    }
}
