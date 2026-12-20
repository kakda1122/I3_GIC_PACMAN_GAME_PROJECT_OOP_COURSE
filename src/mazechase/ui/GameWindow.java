package mazechase.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;

import mazechase.audio.SoundEffects;
import mazechase.game.Difficulty;
import mazechase.game.GameResult;
import mazechase.maze.Maze;
import mazechase.storage.HighScoreStore;

/**
 * The application's one and only window. Screens are swapped inside it rather than opening a
 * new window for each, so nothing is left running hidden in the background.
 */
public final class GameWindow extends JFrame implements ScreenNavigator {

    private static final String TITLE = "Maze Chase";
    private static final Dimension MINIMUM_SIZE = new Dimension(420, 560);

    private final JPanel content = new JPanel(new BorderLayout());
    private final SoundEffects sounds = new SoundEffects();
    private final HighScoreStore highScores = new HighScoreStore();

    public GameWindow() {
        super(TITLE);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(MINIMUM_SIZE);

        content.setBackground(Theme.BACKGROUND_BOTTOM);
        content.setPreferredSize(GamePanel.screenSizeFor(new Maze(Difficulty.EASY.getMazeLayout())));
        setContentPane(content);

        showMainMenu();
        pack();
        shrinkToFitScreen();
        setLocationRelativeTo(null);
    }

    /** On small or highly scaled screens, shrink the window to fit; the game scales with it. */
    private void shrinkToFitScreen() {
        Rectangle usable = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        double ratio = Math.min(usable.getWidth() / getWidth(), usable.getHeight() / getHeight());
        if (ratio < 1.0) {
            setSize((int) (getWidth() * ratio), (int) (getHeight() * ratio));
        }
    }

    private void showScreen(JComponent screen) {
        content.removeAll();
        content.add(screen, BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    // ------------------------------------------------------ ScreenNavigator

    @Override
    public void showMainMenu() {
        showScreen(new MainMenuScreen(this, sounds, highScores));
    }

    @Override
    public void showDifficultySelection() {
        showScreen(new DifficultyScreen(this, sounds));
    }

    @Override
    public void showHowToPlay() {
        showScreen(new HowToPlayScreen(this, sounds));
    }

    @Override
    public void startGame(Difficulty difficulty) {
        showScreen(new GamePanel(difficulty, this, sounds, highScores));
    }

    @Override
    public void showGameOver(GameResult result) {
        showScreen(new GameOverScreen(this, sounds, result, highScores.getBestScore(result.difficulty())));
    }

    @Override
    public void quit() {
        dispose();
        System.exit(0);
    }
}
