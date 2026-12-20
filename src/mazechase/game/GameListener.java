package mazechase.game;

import mazechase.quiz.Question;

/**
 * Receives game events, for example to play sounds. This is the Observer pattern: the
 * {@link GameWorld} doesn't need to know who is listening.
 *
 * <p>Every method has an empty default, so a listener only overrides the events it cares about.
 */
public interface GameListener {

    default void onRoundStarted() {
    }

    default void onPelletEaten() {
    }

    default void onPlayerCaught() {
    }

    default void onQuestionAsked(Question question) {
    }

    default void onQuestionAnswered(boolean correct, int livesLeft) {
    }

    default void onLevelCleared(int level) {
    }

    default void onGameOver(int finalScore, int levelReached) {
    }
}
