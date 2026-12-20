package mazechase.ui;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JComponent;

import mazechase.audio.SoundEffects;
import mazechase.entity.Direction;
import mazechase.entity.Player;
import mazechase.game.Difficulty;
import mazechase.storage.HighScoreStore;

/** The first screen: play, how to play, sound on/off, quit. */
public final class MainMenuScreen extends MenuScreen {

    private final SoundEffects sounds;
    private final RoundedButton soundButton;

    public MainMenuScreen(ScreenNavigator navigator, SoundEffects sounds, HighScoreStore highScores) {
        super(sounds);
        this.sounds = sounds;

        addComponent(new MascotBanner());
        addSpace(8);
        addTitle("MAZE CHASE");
        addText("Clear the maze. Dodge the hunters.");
        addSpace(36);

        addButton("PLAY", Theme.BUTTON_GREEN, navigator::showDifficultySelection);
        addButton("HOW TO PLAY", Theme.BUTTON_BLUE, navigator::showHowToPlay);
        soundButton = addButton(soundLabel(sounds.isEnabled()), Theme.BUTTON_YELLOW, this::toggleSound);
        addButton("QUIT", Theme.BUTTON_RED, navigator::quit);

        addSpace(32);
        addText(bestScoresLine(highScores));
        addSpace(28);
        addText("Year 3 OOP Project \u00B7 Java Swing");
    }

    private void toggleSound() {
        soundButton.setText(soundLabel(sounds.toggle()));
    }

    private static String soundLabel(boolean enabled) {
        return enabled ? "SOUND: ON" : "SOUND: OFF";
    }

    private static String bestScoresLine(HighScoreStore highScores) {
        StringBuilder line = new StringBuilder("BEST SCORES   ");
        for (Difficulty difficulty : Difficulty.values()) {
            line.append("  ").append(difficulty.getDisplayName())
                    .append(' ').append(highScores.getBestScore(difficulty));
        }
        return line.toString();
    }

    /** A small decoration: the player character followed by a row of pellets. */
    private static final class MascotBanner extends JComponent {
        private static final int ICON_SIZE = 56;
        private static final int PELLET_COUNT = 5;

        MascotBanner() {
            Dimension size = new Dimension(ICON_SIZE * 4, ICON_SIZE);
            setPreferredSize(size);
            setMaximumSize(size);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            Theme.enableSmoothRendering(g);
            Player.drawIcon(g, ICON_SIZE, Direction.RIGHT, 0);

            g.setColor(Theme.TITLE);
            int spacing = (getWidth() - ICON_SIZE) / PELLET_COUNT;
            for (int i = 0; i < PELLET_COUNT; i++) {
                int x = ICON_SIZE + spacing / 2 + i * spacing;
                g.fillOval(x - 5, ICON_SIZE / 2 - 5, 10, 10);
            }
            g.dispose();
        }
    }
}
