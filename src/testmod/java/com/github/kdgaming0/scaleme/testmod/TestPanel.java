package com.github.kdgaming0.scaleme.testmod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

/**
 * The box in the top-left corner of the test world: which scene this is, what you should see, the script's current
 * step and the keys. It replaces the scene text in chat, which other messages pushed away. H hides it; F1 hides it
 * with the rest of the HUD, which isn't drawn then. Smoke screenshots include it, so each one shows which scene it is.
 */
final class TestPanel {
    private static final int MARGIN = 4;
    private static final int PADDING = 4;
    private static final int MAX_WIDTH = 240;
    private static final int LINE_GAP = 1;
    private static final int BACKGROUND = 0xB0000000;
    private static final int TITLE = 0xFFFFE066;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int STEP = 0xFF7FDBFF;
    private static final int YOUR_TURN = 0xFFFF9F43;
    private static final int KEYS = 0xFFAAAAAA;
    private static final String KEY_HELP = "←/→ scene  ↑/↓ group  P auto/you  Y pass  N fail  H hide  Home rebuild";

    private static boolean hidden;

    private TestPanel() {}

    static void toggle() {
        hidden = !hidden;
    }

    // Called by the HUD every frame.
    static void draw(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (hidden || !TestRunner.showing()) return;

        Font font = client.font;
        // At most a third of the screen, so the view stays clear.
        int width = Math.min(MAX_WIDTH, client.getWindow().getGuiScaledWidth() / 3) - PADDING * 2;
        List<Line> lines = new ArrayList<>();
        add(lines, font, TestRunner.label(), width, TITLE);
        add(lines, font, TestRunner.scene().expected, width, TEXT);
        String step = ScriptPlayer.stepText();
        if (step != null) {
            boolean yourTurn = step.contains("YOUR TURN");
            add(lines, font, step, width, yourTurn ? YOUR_TURN : STEP);
            add(lines, font, ScriptPlayer.manual() ? "Manual: each step waits for you. P lets it play." : "Auto: the test plays it. P to do it yourself.", width, KEYS);
        }
        String tally = TestResults.tally();
        if (!tally.isEmpty()) add(lines, font, tally, width, KEYS);
        add(lines, font, KEY_HELP, width, KEYS);

        int height = lines.size() * (font.lineHeight + LINE_GAP) - LINE_GAP;
        graphics.fill(MARGIN, MARGIN, MARGIN + width + PADDING * 2, MARGIN + height + PADDING * 2, BACKGROUND);
        int y = MARGIN + PADDING;
        for (Line line : lines) {
            graphics.text(font, line.text, MARGIN + PADDING, y, line.color, true);
            y += font.lineHeight + LINE_GAP;
        }
    }

    private static void add(List<Line> lines, Font font, String text, int width, int color) {
        for (FormattedCharSequence part : font.split(Component.literal(text), width)) lines.add(new Line(part, color));
    }

    private record Line(FormattedCharSequence text, int color) {
    }
}
