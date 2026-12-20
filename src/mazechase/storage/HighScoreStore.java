package mazechase.storage;

import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

import mazechase.game.Difficulty;

/**
 * Saves the best score for each difficulty so it survives restarts.
 *
 * <p>It uses {@link Preferences}, Java's built-in per-user settings store (the registry on
 * Windows, a file in the home folder on macOS and Linux), so there's no save file to manage.
 */
public final class HighScoreStore {

    private final Preferences preferences = Preferences.userNodeForPackage(HighScoreStore.class);

    public int getBestScore(Difficulty difficulty) {
        return preferences.getInt(keyFor(difficulty), 0);
    }

    /**
     * Records the score if it beats the saved best.
     *
     * @return {@code true} if this is a new best score
     */
    public boolean submitScore(Difficulty difficulty, int score) {
        if (score <= getBestScore(difficulty)) {
            return false;
        }
        preferences.putInt(keyFor(difficulty), score);
        try {
            preferences.flush();
        } catch (BackingStoreException e) {
            System.err.println("Could not save high score: " + e.getMessage());
        }
        return true;
    }

    private static String keyFor(Difficulty difficulty) {
        return "bestScore." + difficulty.name();
    }
}
