package mazechase.entity.ai;

import java.util.Optional;

import mazechase.entity.Enemy;
import mazechase.entity.Player;
import mazechase.maze.TilePosition;

/**
 * Strategy that decides which tile an enemy tries to reach.
 *
 * <p>Each kind of enemy gets its own implementation, so you can add a new personality without
 * touching {@link Enemy} itself (the Open/Closed Principle).
 */
@FunctionalInterface
public interface EnemyBehavior {

    /**
     * @return the tile to head towards, or empty to wander at random
     */
    Optional<TilePosition> chooseTarget(Enemy self, Player player);
}
