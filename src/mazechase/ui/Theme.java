package mazechase.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Shared colours and fonts, so every screen looks consistent and the look can be changed in
 * one place.
 */
public final class Theme {

    public static final Color BACKGROUND_TOP = new Color(0x1A1640);
    public static final Color BACKGROUND_BOTTOM = new Color(0x08071A);
    public static final Color TITLE = new Color(0xFFD166);
    public static final Color TEXT = new Color(0xE8E6FF);
    public static final Color MUTED_TEXT = new Color(0x9A98C2);
    public static final Color HIGHLIGHT = new Color(0x3DDC97);
    public static final Color OVERLAY = new Color(8, 7, 26, 190);

    public static final Color BUTTON_GREEN = new Color(0x3DDC97);
    public static final Color BUTTON_BLUE = new Color(0x5B8CFF);
    public static final Color BUTTON_YELLOW = new Color(0xFFD166);
    public static final Color BUTTON_RED = new Color(0xFF5D73);
    public static final Color BUTTON_GRAY = new Color(0x8A8FB3);
    public static final Color BUTTON_TEXT = new Color(0x14102E);

    public static final Font TITLE_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 54);
    public static final Font HEADING_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 30);
    public static final Font BUTTON_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 18);
    public static final Font BODY_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 15);
    public static final Font HUD_LABEL_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 11);
    public static final Font HUD_VALUE_FONT = new Font(Font.MONOSPACED, Font.BOLD, 18);
    public static final Font OVERLAY_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 34);

    private Theme() {
    }

    /** Blends two colours: {@code ratio} 0 gives {@code from}, 1 gives {@code to}. */
    public static Color mix(Color from, Color to, double ratio) {
        double keep = 1 - ratio;
        return new Color(
                (int) (from.getRed() * keep + to.getRed() * ratio),
                (int) (from.getGreen() * keep + to.getGreen() * ratio),
                (int) (from.getBlue() * keep + to.getBlue() * ratio),
                from.getAlpha());
    }

    public static void enableSmoothRendering(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }
}
