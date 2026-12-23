package net.unfamily.another_quarries.client.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Valid-keys help overlay for the quarry destroy-filter GUI (subset of Another Dynamics filter help). */
public final class QuarryFilterHelpRenderer {
    public static final int HELP_TEXT_X = 14;
    private static final int HELP_TEXT_RIGHT = QuarryFilterGuiLayout.PANEL_WIDTH - 14;
    private static final int GAP_BELOW_TITLE = 10;
    private static final int WRAP_LINE_GAP = 1;
    private static final int BODY_COLOR = QuarryFilterGuiLayout.FILTER_ENTRY_TEXT_COLOR;
    private static final int EXAMPLE_COLOR = 0xFF0066CC;
    private static final int EXAMPLE_HOVER_COLOR = 0xFF0066FF;

    private static final String PREFIX = "gui.another_quarries.quarry.filter.help.";
    private static final String PUMP_PREFIX = "gui.another_quarries.quarry.pump.help.";

    private QuarryFilterHelpRenderer() {}

    public static final class ExampleHit {
        public final String example;
        public final int x;
        public final int y;
        public final int width;

        ExampleHit(String example, int x, int y, int width) {
            this.example = example;
            this.x = x;
            this.y = y;
            this.width = width;
        }
    }

    public static final class Frame {
        private final List<ExampleHit> examples = new ArrayList<>();

        public List<ExampleHit> examples() {
            return examples;
        }

        public void clearExamples() {
            examples.clear();
        }
    }

    private static final class DrawCursor {
        int x;
        int y;

        DrawCursor(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    public static void render(GuiGraphicsExtractor graphics, Font font, int panelMouseX, int panelMouseY, Frame frame) {
        render(graphics, font, panelMouseX, panelMouseY, frame, false);
    }

    public static void render(
            GuiGraphicsExtractor graphics, Font font, int panelMouseX, int panelMouseY, Frame frame, boolean pump) {
        frame.clearExamples();
        String prefix = pump ? PUMP_PREFIX : PREFIX;
        int titleBaseline = QuarryFilterGuiLayout.TITLE_Y;
        int lineStep = font.lineHeight + 4;
        int helpY = titleBaseline + font.lineHeight + GAP_BELOW_TITLE;
        helpY = renderLine(graphics, font, panelMouseX, panelMouseY, frame, prefix + "id", helpY);
        helpY += lineStep;
        helpY = renderLine(graphics, font, panelMouseX, panelMouseY, frame, prefix + "modid", helpY);
        helpY += lineStep;
        helpY = renderLine(graphics, font, panelMouseX, panelMouseY, frame, prefix + "tag", helpY);
        helpY += lineStep;
        helpY = renderLine(graphics, font, panelMouseX, panelMouseY, frame, prefix + "plain", helpY);
        if (pump) {
            helpY += lineStep;
            renderLine(graphics, font, panelMouseX, panelMouseY, frame, prefix + "anything_else", helpY);
        } else {
            helpY += lineStep;
            renderLine(graphics, font, panelMouseX, panelMouseY, frame, prefix + "fluids", helpY);
        }
    }

    public static void renderExampleTooltip(
            GuiGraphicsExtractor graphics,
            Font font,
            Frame frame,
            int mouseX,
            int mouseY,
            int leftPos,
            int topPos) {
        ExampleHit hit = findHit(frame, mouseX, mouseY, leftPos, topPos, font.lineHeight);
        if (hit == null) {
            return;
        }
        List<FormattedCharSequence> lines = List.of(
                Component.translatable(PREFIX + "click_to_copy").getVisualOrderText(),
                Component.translatable(PREFIX + "paste_hint").getVisualOrderText());
        graphics.setTooltipForNextFrame(font, lines, mouseX, mouseY);
    }

    public static boolean handleExampleClick(
            Frame frame,
            int mouseX,
            int mouseY,
            int leftPos,
            int topPos,
            int lineHeight,
            Consumer<String> onCopy) {
        ExampleHit hit = findHit(frame, mouseX, mouseY, leftPos, topPos, lineHeight);
        if (hit == null) {
            return false;
        }
        onCopy.accept(hit.example);
        return true;
    }

    private static ExampleHit findHit(Frame frame, int mouseX, int mouseY, int leftPos, int topPos, int lineHeight) {
        for (ExampleHit hit : frame.examples()) {
            int sx = leftPos + hit.x;
            int sy = topPos + hit.y;
            if (mouseX >= sx && mouseX <= sx + hit.width && mouseY >= sy && mouseY <= sy + lineHeight) {
                return hit;
            }
        }
        return null;
    }

    private static int renderLine(
            GuiGraphicsExtractor graphics,
            Font font,
            int panelMouseX,
            int panelMouseY,
            Frame frame,
            String keyPrefix,
            int y) {
        String beforeText = Component.translatable(keyPrefix).getString();
        String exampleText = Component.translatable(keyPrefix + ".example").getString();
        String afterText = Component.translatable(keyPrefix + ".after").getString();

        DrawCursor cursor = drawWrappedBody(graphics, font, beforeText, HELP_TEXT_X, y);
        int exampleWidth = font.width(exampleText);
        if (cursor.x > HELP_TEXT_X && cursor.x + exampleWidth > HELP_TEXT_RIGHT) {
            cursor.x = HELP_TEXT_X;
            cursor.y += font.lineHeight + WRAP_LINE_GAP;
        }
        boolean hovered = panelMouseX >= cursor.x && panelMouseX <= cursor.x + exampleWidth
                && panelMouseY >= cursor.y && panelMouseY <= cursor.y + font.lineHeight;
        int exampleColor = hovered ? EXAMPLE_HOVER_COLOR : EXAMPLE_COLOR;
        graphics.text(font, Component.literal(exampleText), cursor.x, cursor.y, exampleColor, false);
        if (hovered) {
            int underlineY = cursor.y + font.lineHeight;
            graphics.fill(cursor.x, underlineY, cursor.x + exampleWidth, underlineY + 1, exampleColor);
        }
        frame.examples().add(new ExampleHit(exampleText, cursor.x, cursor.y, exampleWidth));
        cursor.x += exampleWidth;
        if (!afterText.isEmpty()) {
            cursor = drawWrappedBody(graphics, font, afterText, cursor.x, cursor.y);
        }
        return cursor.y;
    }

    private static DrawCursor drawWrappedBody(
            GuiGraphicsExtractor graphics, Font font, String text, int startX, int startY) {
        int x = startX;
        int y = startY;
        if (text.isEmpty()) {
            return new DrawCursor(x, y);
        }
        String[] parts = text.split("(?<= )");
        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }
            String draw = part;
            int width = font.width(draw);
            if (x > HELP_TEXT_X && x + width > HELP_TEXT_RIGHT) {
                x = HELP_TEXT_X;
                y += font.lineHeight + WRAP_LINE_GAP;
                if (draw.startsWith(" ")) {
                    draw = draw.substring(1);
                    width = font.width(draw);
                }
            }
            if (!draw.isEmpty()) {
                graphics.text(font, Component.literal(draw), x, y, BODY_COLOR, false);
                x += width;
            }
        }
        return new DrawCursor(x, y);
    }
}
