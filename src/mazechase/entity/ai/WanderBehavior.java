package mazechase.entity.ai;

import java.util.Optional;

import mazechase.entity.Enemy;
import mazechase.entity.Player;
import mazechase.maze.TilePosition;

/** Has no target: picks a random turn at every junction. */
public final class WanderBehavior implements EnemyBehavior {

    @Override
    public Optional<TilePosition> chooseTarget(Enemy self, Player player) {
        return Optional.empty();
    }
}
