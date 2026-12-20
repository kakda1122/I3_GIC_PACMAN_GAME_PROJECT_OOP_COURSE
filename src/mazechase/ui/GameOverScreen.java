package mazechase.ui;

import java.awt.Font;

import mazechase.audio.SoundEffects;
import mazechase.game.GameResult;

/** Shows the final score and offers to play again. */
public final class GameOverScreen extends MenuScreen {

    private static final Font SCORE_FONT = new Font(Font.MONOSPACED, Font.BOLD, 48);

    private final ScreenNavigator navigator;

    public GameOverScreen(ScreenNavigator navigator, SoundEffects sounds, GameResult result, int bestScore) {
        super(sounds);
        this.navigator = navigator;

        addLabel("GAME OVER", Theme.TITLE_FONT, Theme.BUTTON_RED);
        addSpace(20);
        addText("FINAL SCORE");
        addLabel(String.valueOf(result.score()), SCORE_FONT, Theme.TEXT);
        addSpace(6);
        if (result.isNewBestScore()) {
            addLabel("NEW BEST SCORE!", Theme.BUTTON_FONT, Theme.HIGHLIGHT);
        } else {
            addText("Best on " + result.difficulty().getDisplayName() + ": " + bestScore);
        }
        addText(result.difficulty().getDisplayName() + " \u00B7 reached level " + result.levelReached());
        addText("OOP quiz: " + result.correctAnswers() + " / " + result.questionsAsked() + " correct");
        addSpace(36);

        addButton("PLAY AGAIN", Theme.BUTTON_GREEN, () -> navigator.startGame(result.difficulty()));
        addButton("CHANGE DIFFICULTY", Theme.BUTTON_YELLOW, navigator::showDifficultySelection);
        addButton("MAIN MENU", Theme.BUTTON_GRAY, navigator::showMainMenu);
    }

    @Override
    protected void onBack() {
        navigator.showMainMenu();
    }
}
