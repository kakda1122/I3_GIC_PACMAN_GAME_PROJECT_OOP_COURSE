package mazechase.entity.ai;

import java.util.Optional;

import mazechase.entity.Direction;
import mazechase.entity.Enemy;
import mazechase.entity.Player;
import mazechase.maze.TilePosition;

/** Aims a few tiles ahead of the player to cut them off. */
public final class AmbushBehavior implements EnemyBehavior {

    private static final int TILES_AHEAD = 4;

    @Override
    public Optional<TilePosition> chooseTarget(Enemy self, Player player) {
        Direction facing = player.getFacing();
        return Optional.of(player.getTilePosition().offset(
                facing.getColumnDelta() * TILES_AHEAD,
                facing.getRowDelta() * TILES_AHEAD));
    }
}
