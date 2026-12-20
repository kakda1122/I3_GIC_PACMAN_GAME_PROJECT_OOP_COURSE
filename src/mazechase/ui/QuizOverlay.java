package mazechase.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

import mazechase.game.GameWorld;
import mazechase.quiz.Question;

/**
 * Draws the OOP question card on top of the maze and works out which answer is under the mouse.
 *
 * <p>Before the answer: four options, the selected one highlighted.
 * After the answer: the right option in green, a wrong pick in red, and an explanation.
 */
final class QuizOverlay {

    private static final int CARD_WIDTH = 548;
    private static final int PADDING = 22;
    private static final int OPTION_HEIGHT = 42;
    private static final int OPTION_GAP = 10;
    private static final int LINE_GAP = 4;
    private static final int CORNER_ARC = 18;

    private static final Font TITLE_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 20);
    private static final Font QUESTION_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 17);
    private static final Font OPTION_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 16);
    private static final Font NUMBER_FONT = new Font(Font.MONOSPACED, Font.BOLD, 16);
    private static final Font HINT_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 13);

    private static final Color CARD = new Color(0x1A1640);
    private static final Color CARD_BORDER = new Color(0x6C72FF);
    private static final Color OPTION = new Color(0x2A2660);
    private static final Color OPTION_SELECTED = new Color(0x4A44A8);
    private static final Color RIGHT = new Color(0x2E9E6E);
    private static final Color WRONG = new Color(0xC23B52);

    /** Option rectangles from the last draw, in board coordinates, for mouse hit-testing. */
    private final List<Rectangle> optionBounds = new ArrayList<>();

    /**
     * @param selected     the highlighted option (before answering)
     * @param chosenAnswer the option the player picked, or -1 while still answering
     */
    void draw(Graphics2D g, int boardWidth, int boardHeight, Question question,
              int selected, int chosenAnswer, int livesLeft) {
        boolean answered = chosenAnswer >= 0;
        int textWidth = CARD_WIDTH - 2 * PADDING;

        List<String> questionLines = wrap(g, question.text(), QUESTION_FONT, textWidth);
        List<String> feedbackLines = answered
                ? wrap(g, question.explanation(), HINT_FONT, textWidth)
                : List.of();

        int cardHeight = PADDING + 28
                + lineBlockHeight(g, QUESTION_FONT, questionLines.size()) + 14
                + Question.CHOICE_COUNT * (OPTION_HEIGHT + OPTION_GAP) + 6
                + (answered ? 26 + lineBlockHeight(g, HINT_FONT, feedbackLines.size()) + 10 : 0)
                + 22 + PADDING;
        int left = (boardWidth - CARD_WIDTH) / 2;
        int top = Math.max(8, (boardHeight - cardHeight) / 2);

        g.setColor(Theme.OVERLAY);
        g.fillRect(0, 0, boardWidth, boardHeight);
        g.setColor(CARD);
        g.fillRoundRect(left, top, CARD_WIDTH, cardHeight, CORNER_ARC, CORNER_ARC);
        g.setColor(CARD_BORDER);
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(left, top, CARD_WIDTH, cardHeight, CORNER_ARC, CORNER_ARC);

        int x = left + PADDING;
        int y = top + PADDING + 18;
        drawText(g, "CAUGHT!  Answer correctly to keep your life", TITLE_FONT, Theme.TITLE, x, y);
        y += 28;
        y = drawLines(g, questionLines, QUESTION_FONT, Theme.TEXT, x, y);
        y += 14;

        optionBounds.clear();
        for (int i = 0; i < Question.CHOICE_COUNT; i++) {
            Rectangle bounds = new Rectangle(x, y, textWidth, OPTION_HEIGHT);
            optionBounds.add(bounds);
            drawOption(g, bounds, i, question, selected, chosenAnswer);
            y += OPTION_HEIGHT + OPTION_GAP;
        }
        y += 6;

        if (answered) {
            boolean correct = question.isCorrect(chosenAnswer);
            String verdict = correct
                    ? "Correct!  You keep your life.  +" + GameWorld.POINTS_PER_CORRECT_ANSWER + " points"
                    : "Wrong!  You lose a life.  " + livesLeftText(livesLeft);
            drawText(g, verdict, QUESTION_FONT, correct ? Theme.HIGHLIGHT : Theme.BUTTON_RED, x, y + 16);
            y += 26;
            y = drawLines(g, feedbackLines, HINT_FONT, Theme.TEXT, x, y);
            y += 10;
        }

        String hint = answered
                ? "Press Enter or click to continue"
                : "Up/Down + Enter, press 1-4, or click an answer";
        drawText(g, hint, HINT_FONT, Theme.MUTED_TEXT, x, y + 16);
    }

    private void drawOption(Graphics2D g, Rectangle bounds, int index, Question question,
                            int selected, int chosenAnswer) {
        boolean answered = chosenAnswer >= 0;
        Color fill;
        if (answered && question.isCorrect(index)) {
            fill = RIGHT;
        } else if (answered && index == chosenAnswer) {
            fill = WRONG;
        } else if (!answered && index == selected) {
            fill = OPTION_SELECTED;
        } else {
            fill = OPTION;
        }

        g.setColor(fill);
        g.fillRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 12, 12);
        if (!answered && index == selected) {
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(2f));
            g.drawRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 12, 12);
        }

        int baseline = bounds.y + bounds.height / 2 + 6;
        drawText(g, String.valueOf(index + 1), NUMBER_FONT, Theme.TITLE, bounds.x + 14, baseline);
        drawText(g, question.choices().get(index), OPTION_FONT, Color.WHITE, bounds.x + 42, baseline);
    }

    /** @return the option index at this board position, or -1 if none */
    int optionAt(double boardX, double boardY) {
        for (int i = 0; i < optionBounds.size(); i++) {
            if (optionBounds.get(i).contains(boardX, boardY)) {
                return i;
            }
        }
        return -1;
    }

    private static String livesLeftText(int lives) {
        return switch (lives) {
            case 0 -> "No lives left.";
            case 1 -> "1 life left.";
            default -> lives + " lives left.";
        };
    }

    // --------------------------------------------------------- text helpers

    private static void drawText(Graphics2D g, String text, Font font, Color color, int x, int baseline) {
        g.setFont(font);
        g.setColor(color);
        g.drawString(text, x, baseline);
    }

    /** Draws wrapped lines and returns the y position below the last one. */
    private static int drawLines(Graphics2D g, List<String> lines, Font font, Color color, int x, int top) {
        FontMetrics metrics = g.getFontMetrics(font);
        int y = top;
        for (String line : lines) {
            y += metrics.getAscent();
            drawText(g, line, font, color, x, y);
            y += metrics.getDescent() + LINE_GAP;
        }
        return y;
    }

    private static int lineBlockHeight(Graphics2D g, Font font, int lineCount) {
        FontMetrics metrics = g.getFontMetrics(font);
        return lineCount * (metrics.getAscent() + metrics.getDescent() + LINE_GAP);
    }

    /** Splits text into lines that fit the given width, breaking between words. */
    private static List<String> wrap(Graphics2D g, String text, Font font, int maxWidth) {
        FontMetrics metrics = g.getFontMetrics(font);
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String candidate = line.isEmpty() ? word : line + " " + word;
            if (metrics.stringWidth(candidate) > maxWidth && !line.isEmpty()) {
                lines.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(candidate);
            }
        }
        if (!line.isEmpty()) {
            lines.add(line.toString());
        }
        return lines;
    }
}
