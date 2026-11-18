package com.github.kdgaming0.scaleme.testmod;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
//? if >=1.21.9 {
import com.github.kdgaming0.scaleme.util.HypixelLocation;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

import java.util.Locale;
//?}
//? if >=26.1 {
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;
//?} else {
/*import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;
*///?}

// Commands that only exist in the test instance.
final class TestCommands {
    private static final String NOTE = "note";

    private TestCommands() {}

    static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            // /scenetest pass and /scenetest fail [note]: what Y and N write to results.md. N opens chat with the
            // fail command typed, so you only add the note. Both move on to the next scene.
            dispatcher.register(literal("scenetest")
                    .then(literal("pass").executes(context -> {
                        TestRunner.verdict(Minecraft.getInstance(), true, "");
                        return 1;
                    }))
                    .then(literal("fail")
                            .executes(context -> {
                                TestRunner.verdict(Minecraft.getInstance(), false, "");
                                return 1;
                            })
                            .then(argument(NOTE, StringArgumentType.greedyString()).executes(context -> {
                                TestRunner.verdict(Minecraft.getInstance(), false, StringArgumentType.getString(context, NOTE));
                                return 1;
                            }))));

            // /scaleme testzone <zone> adds to the mod's own /scaleme. Hypixel code only exists on 1.21.9 and newer.
            //? if >=1.21.9 {
            LiteralArgumentBuilder<FabricClientCommandSource> testZone = literal("testzone");
            for (HypixelLocation.Zone zone : HypixelLocation.Zone.values()) {
                testZone.then(literal(zone.name().toLowerCase(Locale.ROOT)).executes(context -> {
                    TestZone.set(zone);
                    context.getSource().sendFeedback(Component.literal("Test zone: " + zone));
                    return 1;
                }));
            }
            dispatcher.register(literal("scaleme").then(testZone));
            //?}
        });
    }
}
