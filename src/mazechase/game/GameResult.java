package mazechase.game;

/**
 * The outcome of a finished game, shown on the game-over screen.
 */
public record GameResult(Difficulty difficulty, int score, int levelReached, boolean isNewBestScore,
                         int correctAnswers, int questionsAsked) {
}
