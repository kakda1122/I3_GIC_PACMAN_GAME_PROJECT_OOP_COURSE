package mazechase.game;

/**
 * The phases a round moves through. {@link GameWorld} runs them as a small state machine.
 *
 * <pre>
 *   READY --> PLAYING --> CAUGHT --> QUESTION --> ANSWERED --> READY        (lives left)
 *                |  \                                    \
 *                |   \                                    +--> GAME_OVER   (no lives left)
 *                |    +--> LEVEL_CLEAR --> READY (next level)
 *                +<-> PAUSED
 * </pre>
 */
public enum GameState {
    /** Countdown before the round starts. */
    READY,
    PLAYING,
    PAUSED,
    /** A hunter just caught the player: short freeze before the question. */
    CAUGHT,
    /** Waiting for the player to answer an OOP question. */
    QUESTION,
    /** Showing whether the answer was right, until the player continues. */
    ANSWERED,
    LEVEL_CLEAR,
    GAME_OVER
}
