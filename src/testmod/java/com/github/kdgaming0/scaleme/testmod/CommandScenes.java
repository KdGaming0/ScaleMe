package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.ScaleMeKeys;
import com.github.kdgaming0.scaleme.config.override.ItemOverride.Entry;
import com.github.kdgaming0.scaleme.config.override.ItemOverride.Type;
import com.github.kdgaming0.scaleme.config.override.ItemOverrides;
import com.github.kdgaming0.scaleme.config.override.PlayerOverride;
import com.github.kdgaming0.scaleme.config.override.PlayerOverrides;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig.HideOtherPlayers;
import com.github.kdgaming0.scaleme.util.Screens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

import java.util.List;

import static com.github.kdgaming0.scaleme.testmod.SceneHelpers.*;
import static com.github.kdgaming0.scaleme.testmod.Steps.*;
import static com.github.kdgaming0.scaleme.testmod.TestStations.*;

// /scaleme override and Scale Me's own keys. Commands go through chat, so Fabric runs them as typed.
final class CommandScenes {
    private CommandScenes() {}

    static void add(List<Scene> s) {
        s.add(new Scene("Commands", "Override list, toggle and clear", PLAYERS,
                "Technoblade goes back to normal size and grows again, and the Swords item override is deleted on the second "
                        + "clear. Chat shows each command's answer. The log has no SMOKE PROBLEM lines.", () -> {
                    addItem("Swords", 1.6F, new Entry(Type.GROUP, "swords"));
                    addPlayer("Techno", 3.0F, 1.0F, new PlayerOverride.Entry("Technoblade"));
                }).script(
                run(40, "Type /scaleme override items list: chat lists 1. Swords [On]",
                        client -> command(client, "scaleme override items list")),
                run(40, "Type /scaleme override players toggle techno: Technoblade is normal size", client -> {
                    command(client, "scaleme override players toggle techno");
                    if (PlayerOverrides.all().get(0).enabled) TestSmoke.problem("override command: toggle by name left Techno on");
                }),
                run(40, "Type /scaleme override players toggle 1: Technoblade is three times as tall again", client -> {
                    command(client, "scaleme override players toggle 1");
                    if (!PlayerOverrides.all().get(0).enabled) TestSmoke.problem("override command: toggle by number left Techno off");
                }),
                run(40, "Type /scaleme override items clear: chat asks you to confirm", client -> {
                    command(client, "scaleme override items clear");
                    if (ItemOverrides.all().size() != 1) TestSmoke.problem("override command: clear deleted without asking");
                }),
                run(40, "Type it again: chat says 1 override was deleted", client -> {
                    command(client, "scaleme override items clear");
                    if (!ItemOverrides.all().isEmpty()) TestSmoke.problem("override command: the confirmed clear left {} overrides", ItemOverrides.all().size());
                })));

        s.add(new Scene("Commands", "Keys", PLAYERS,
                "Custom Hand turns on, the other players vanish and come back, and the settings menu opens and closes at once. The "
                        + "action bar names each change. The log has no SMOKE PROBLEM lines.", () -> {
                }).script(
                run(30, "Press Toggle Custom Hand: the action bar says Custom Hand: ON",
                        client -> press(client, "key.scaleme.toggle_custom_hand")),
                run(30, "Press Toggle Hide Other Players: the other players vanish", client -> {
                    if (!ScaleMeConfig.customHandEnabled) TestSmoke.problem("keys: Toggle Custom Hand left it off");
                    press(client, "key.scaleme.toggle_hide_players");
                }),
                run(30, "Press it again: the other players come back", client -> {
                    if (ScaleMeConfig.hideOtherPlayersMode != HideOtherPlayers.EVERYWHERE)
                        TestSmoke.problem("keys: Toggle Hide Other Players gave {}", ScaleMeConfig.hideOtherPlayersMode);
                    press(client, "key.scaleme.toggle_hide_players");
                }),
                // Scripts wait while a screen is open, so the menu is opened and closed within this step.
                run(30, "Press Open Settings Menu: the menu opens and closes again at once", client -> {
                    if (ScaleMeConfig.hideOtherPlayersMode != HideOtherPlayers.OFF)
                        TestSmoke.problem("keys: the second press left Hide Other Players at {}", ScaleMeConfig.hideOtherPlayersMode);
                    press(client, "key.scaleme.open_menu");
                    ScaleMeKeys.tick(client);
                    if (!Screens.anyOpen()) TestSmoke.problem("keys: Open Settings Menu opened nothing");
                    Screens.open(null);
                })));
    }

    private static void command(Minecraft client, String command) {
        if (client.player != null) client.player.connection.sendCommand(command);
    }

    // Scale Me's keys are unbound, so the press goes straight to the binding, as ScriptKeys does for the game's own.
    private static void press(Minecraft client, String name) {
        for (KeyMapping key : client.options.keyMappings) {
            if (key.getName().equals(name)) {
                ScriptKeys.press(key);
                return;
            }
        }
        TestSmoke.problem("keys: no key binding named {}", name);
    }
}
