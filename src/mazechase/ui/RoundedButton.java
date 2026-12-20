package mazechase.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

import javax.swing.ButtonModel;
import javax.swing.JButton;

/**
 * A pill-shaped button with hover, pressed and keyboard-focus states.
 */
public class RoundedButton extends JButton {

    private static final int CORNER_ARC = 26;
    private static final int FOCUS_RING_WIDTH = 3;
    private static final Dimension SIZE = new Dimension(260, 50);

    private final Color baseColor;

    public RoundedButton(String text, Color baseColor) {
        super(text);
        this.baseColor = baseColor;

        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setForeground(Theme.BUTTON_TEXT);
        setFont(Theme.BUTTON_FONT);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(SIZE);
        setMaximumSize(SIZE);
        setAlignmentX(CENTER_ALIGNMENT);

        getModel().addChangeListener(event -> repaint());
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent event) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent event) {
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        Theme.enableSmoothRendering(g);

        Color fill = currentFillColor();
        int width = getWidth() - FOCUS_RING_WIDTH * 2;
        int height = getHeight() - FOCUS_RING_WIDTH * 2;
        g.translate(FOCUS_RING_WIDTH, FOCUS_RING_WIDTH);

        g.setPaint(new GradientPaint(0, 0, Theme.mix(fill, Color.WHITE, 0.25), 0, height, fill));
        g.fillRoundRect(0, 0, width, height, CORNER_ARC, CORNER_ARC);

        if (isFocusOwner()) {
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(FOCUS_RING_WIDTH));
            g.drawRoundRect(-1, -1, width + 1, height + 1, CORNER_ARC, CORNER_ARC);
        }
        g.dispose();

        super.paintComponent(graphics); // draws the label on top
    }

    private Color currentFillColor() {
        ButtonModel model = getModel();
        if (model.isPressed()) {
            return Theme.mix(baseColor, Color.BLACK, 0.2);
        }
        if (model.isRollover() || isFocusOwner()) {
            return Theme.mix(baseColor, Color.WHITE, 0.15);
        }
        return baseColor;
    }
}
