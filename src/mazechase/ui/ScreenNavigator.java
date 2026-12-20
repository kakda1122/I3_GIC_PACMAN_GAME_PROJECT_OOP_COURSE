package mazechase.ui;

import mazechase.game.Difficulty;
import mazechase.game.GameResult;

/**
 * Moves between the screens of the app. Screens only know this interface, not the window
 * class itself, which keeps them loosely coupled and easy to test or reuse.
 */
public interface ScreenNavigator {

    void showMainMenu();

    void showDifficultySelection();

    void showHowToPlay();

    void startGame(Difficulty difficulty);

    void showGameOver(GameResult result);

    void quit();
}
