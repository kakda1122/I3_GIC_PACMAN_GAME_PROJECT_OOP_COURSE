package mazechase;

import javax.swing.SwingUtilities;

import mazechase.ui.GameWindow;

/**
 * Application entry point.
 *
 * <p>Swing is not thread-safe, so the window is created on the Event Dispatch Thread.
 */
public final class MazeChaseApp {

    private MazeChaseApp() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameWindow().setVisible(true));
    }
}
