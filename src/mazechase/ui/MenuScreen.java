package mazechase.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import mazechase.audio.SoundEffects;

/**
 * Base class for the menu-style screens. It provides:
 * <ul>
 *   <li>a centred column you fill with {@code addTitle}, {@code addButton} and so on,</li>
 *   <li>the shared background,</li>
 *   <li>keyboard navigation: Up/Down move between buttons, Enter presses, Esc goes back.</li>
 * </ul>
 * Subclasses only describe <em>what</em> is on the screen.
 */
public abstract class MenuScreen extends JPanel {

    private static final int BUTTON_GAP = 14;
    private static final int DOT_SPACING = 32;
    private static final Color DOT_COLOR = new Color(255, 255, 255, 14);

    private final JPanel column = new JPanel();
    private final List<RoundedButton> buttons = new ArrayList<>();
    private final SoundEffects sounds;

    protected MenuScreen(SoundEffects sounds) {
        super(new GridBagLayout());
        this.sounds = sounds;
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        add(column);
        installKeyboardNavigation();
    }

    /** Called when the player presses Esc. Does nothing by default. */
    protected void onBack() {
    }

    // ------------------------------------------------------- building blocks

    protected JLabel addTitle(String text) {
        return addLabel(text, Theme.TITLE_FONT, Theme.TITLE);
    }

    protected JLabel addHeading(String text) {
        return addLabel(text, Theme.HEADING_FONT, Theme.TEXT);
    }

    protected JLabel addText(String text) {
        return addLabel(text, Theme.BODY_FONT, Theme.MUTED_TEXT);
    }

    protected JLabel addLabel(String text, Font font, Color color) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(font);
        label.setForeground(color);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        column.add(label);
        return label;
    }

    protected RoundedButton addButton(String text, Color color, Runnable action) {
        if (!buttons.isEmpty()) {
            addSpace(BUTTON_GAP);
        }
        RoundedButton button = new RoundedButton(text, color);
        button.addActionListener(event -> {
            sounds.play(SoundEffects.Sound.CLICK);
            action.run();
        });
        buttons.add(button);
        column.add(button);
        return button;
    }

    protected void addComponent(JComponent component) {
        component.setAlignmentX(Component.CENTER_ALIGNMENT);
        column.add(component);
    }

    protected void addSpace(int pixels) {
        column.add(Box.createVerticalStrut(pixels));
    }

    // ------------------------------------------------------ keyboard support

    private void installKeyboardNavigation() {
        InputMap keys = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        keys.put(KeyStroke.getKeyStroke("UP"), "focusPrevious");
        keys.put(KeyStroke.getKeyStroke("DOWN"), "focusNext");
        keys.put(KeyStroke.getKeyStroke("ENTER"), "pressFocused");
        keys.put(KeyStroke.getKeyStroke("ESCAPE"), "back");

        getActionMap().put("focusPrevious", action(() -> moveFocus(-1)));
        getActionMap().put("focusNext", action(() -> moveFocus(1)));
        getActionMap().put("pressFocused", action(this::pressFocusedButton));
        getActionMap().put("back", action(this::onBack));
    }

    private void moveFocus(int step) {
        if (buttons.isEmpty()) {
            return;
        }
        int current = focusedButtonIndex();
        int next = current < 0 ? 0 : Math.floorMod(current + step, buttons.size());
        buttons.get(next).requestFocusInWindow();
    }

    private void pressFocusedButton() {
        int index = focusedButtonIndex();
        if (index >= 0) {
            buttons.get(index).doClick();
        }
    }

    private int focusedButtonIndex() {
        for (int i = 0; i < buttons.size(); i++) {
            if (buttons.get(i).isFocusOwner()) {
                return i;
            }
        }
        return -1;
    }

    private static AbstractAction action(Runnable runnable) {
        return new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                runnable.run();
            }
        };
    }

    /** Focuses the first button when the screen appears, so the keyboard works at once. */
    @Override
    public void addNotify() {
        super.addNotify();
        if (!buttons.isEmpty()) {
            SwingUtilities.invokeLater(() -> buttons.get(0).requestFocusInWindow());
        }
    }

    // ------------------------------------------------------------- painting

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setPaint(new GradientPaint(0, 0, Theme.BACKGROUND_TOP, 0, getHeight(), Theme.BACKGROUND_BOTTOM));
        g.fillRect(0, 0, getWidth(), getHeight());

        g.setColor(DOT_COLOR);
        for (int y = DOT_SPACING / 2; y < getHeight(); y += DOT_SPACING) {
            for (int x = DOT_SPACING / 2; x < getWidth(); x += DOT_SPACING) {
                g.fillOval(x - 2, y - 2, 4, 4);
            }
        }
        g.dispose();
    }
}
