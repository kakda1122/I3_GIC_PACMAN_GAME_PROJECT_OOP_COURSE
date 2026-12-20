package mazechase.game;

import java.util.List;

import mazechase.maze.MazeLayouts;

/**
 * Everything that changes between difficulty levels, kept together in one place.
 */
public enum Difficulty {
    EASY("Easy", "5 lives \u00B7 slow hunters \u00B7 open maze",
            5, 2, 0.15, MazeLayouts.EASY),
    MEDIUM("Medium", "3 lives \u00B7 hunters as fast as you",
            3, 4, 0.35, MazeLayouts.MEDIUM),
    HARD("Hard", "2 lives \u00B7 fast hunters that track you down",
            2, 4, 0.60, MazeLayouts.HARD);

    private final String displayName;
    private final String description;
    private final int startingLives;
    private final int enemySpeed;
    private final double baseAggression;
    private final List<String> mazeLayout;

    Difficulty(String displayName, String description, int startingLives,
               int enemySpeed, double baseAggression, List<String> mazeLayout) {
        this.displayName = displayName;
        this.description = description;
        this.startingLives = startingLives;
        this.enemySpeed = enemySpeed;
        this.baseAggression = baseAggression;
        this.mazeLayout = mazeLayout;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public int getStartingLives() {
        return startingLives;
    }

    public int getEnemySpeed() {
        return enemySpeed;
    }

    public double getBaseAggression() {
        return baseAggression;
    }

    public List<String> getMazeLayout() {
        return mazeLayout;
    }
}
