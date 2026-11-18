package com.github.kdgaming0.scaleme.testmod;

import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Writes your verdicts to {@code runs/test/<version>/results.md}: Y marks the shown scene as passed, N (then the
 * note in chat, see {@link TestCommands}) as failed. Each launch adds a section headed with its time and selection,
 * so older runs stay in the file. Hand the file over as it is; each line names the scene by number, group and name.
 */
final class TestResults {
    private static final Logger LOGGER = LoggerFactory.getLogger("ScaleMe Test");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private static boolean headerWritten;
    private static int passed;
    private static int failed;

    private TestResults() {}

    static void pass(Minecraft client, Scene scene) {
        passed++;
        write(client, String.format("- PASS #%d %s: %s", scene.number, scene.group, scene.name));
    }

    static void fail(Minecraft client, Scene scene, String note) {
        failed++;
        String line = String.format("- **FAIL** #%d %s: %s", scene.number, scene.group, scene.name);
        write(client, note.isBlank() ? line : line + " — " + note.trim());
    }

    // How many verdicts this launch has written, for the panel.
    static String tally() {
        return passed + failed == 0 ? "" : passed + " passed, " + failed + " failed";
    }

    static Path file(Minecraft client) {
        return client.gameDirectory.toPath().resolve("results.md");
    }

    private static void write(Minecraft client, String line) {
        StringBuilder text = new StringBuilder();
        if (!headerWritten) {
            headerWritten = true;
            // The instance folder is named after the version, such as runs/test/26.3.
            text.append("\n## ").append(LocalDateTime.now().format(TIME)).append(", Minecraft ")
                    .append(client.gameDirectory.getName()).append(", ").append(TestRunner.selection()).append("\n\n");
        }
        text.append(line).append('\n');
        try {
            Files.writeString(file(client), text, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            LOGGER.error("Couldn't write test results", e);
        }
    }
}
