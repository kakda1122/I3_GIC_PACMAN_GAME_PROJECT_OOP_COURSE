package mazechase.maze;

/**
 * A place in the maze where an enemy starts. The symbol is the letter used in the layout
 * (for example {@code 'C'}), which the game maps to an enemy type.
 */
public record SpawnPoint(char symbol, TilePosition position) {
}
