package mazechase.entity.ai;

import java.util.Optional;

import mazechase.entity.Enemy;
import mazechase.entity.Player;
import mazechase.maze.TilePosition;

/** Heads straight for the tile the player is on. */
public final class ChaseBehavior implements EnemyBehavior {

    @Override
    public Optional<TilePosition> chooseTarget(Enemy self, Player player) {
        return Optional.of(player.getTilePosition());
    }
}
