package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.util.Screens;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
//? if >=1.21.9 {
import com.github.kdgaming0.scaleme.util.HypixelLocation;

import java.util.Locale;
//?}

// Commands that only exist in the test instance.
final class TestCommands {
    private static final String NOTE = "note";

    private TestCommands() {}

    // The commands never read their source, so they are built for Object and added to any loader's dispatcher.
    @SuppressWarnings("unchecked")
    static void register(CommandDispatcher<?> loaderDispatcher) {
        CommandDispatcher<Object> dispatcher = (CommandDispatcher<Object>) loaderDispatcher;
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
        LiteralArgumentBuilder<Object> testZone = literal("testzone");
        for (HypixelLocation.Zone zone : HypixelLocation.Zone.values()) {
            testZone.then(literal(zone.name().toLowerCase(Locale.ROOT)).executes(context -> {
                TestZone.set(zone, null);
                Screens.chat(Component.literal("Test zone: " + zone));
                return 1;
            }));
        }
        dispatcher.register(literal("scaleme").then(testZone));
        //?}
    }

    private static LiteralArgumentBuilder<Object> literal(String name) {
        return LiteralArgumentBuilder.literal(name);
    }

    private static <T> RequiredArgumentBuilder<Object, T> argument(String name, ArgumentType<T> type) {
        return RequiredArgumentBuilder.argument(name, type);
    }
}
