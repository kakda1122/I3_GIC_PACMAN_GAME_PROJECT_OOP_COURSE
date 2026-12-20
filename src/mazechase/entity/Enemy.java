package mazechase.entity;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import mazechase.maze.Maze;
import mazechase.maze.TilePosition;

/**
 * A maze hunter. At every junction it either follows its {@link EnemyType}'s behaviour or
 * picks a random turn. How often it follows the behaviour is its <em>aggression</em>, which
 * goes up with the difficulty and the level.
 *
 * <p>Enemies never reverse unless they hit a dead end, so their movement looks deliberate.
 */
public final class Enemy extends Entity {

    private static final Color VISOR = new Color(0x14102E);
    private static final Color EYE_GLOW = new Color(0xFFF3B0);

    private final EnemyType type;
    private final Player target;
    private final Random random;
    private double aggression;

    public Enemy(EnemyType type, TilePosition startTile, int speed, Player target, Random random) {
        super(startTile, speed);
        this.type = type;
        this.target = target;
        this.random = random;
    }

    /** @param aggression chance from 0.0 to 1.0 that the enemy follows its behaviour at a junction */
    public void setAggression(double aggression) {
        this.aggression = Math.max(0.0, Math.min(1.0, aggression));
    }

    @Override
    protected Direction chooseDirectionAtTile(Maze maze) {
        List<Direction> options = forwardOptions(maze);
        if (options.isEmpty()) {
            Direction back = getDirection().opposite();
            return canMove(back, maze) ? back : Direction.NONE;
        }

        if (random.nextDouble() < aggression) {
            Optional<TilePosition> goal = type.getBehavior().chooseTarget(this, target);
            if (goal.isPresent()) {
                return closestOptionTo(goal.get(), options);
            }
        }
        return options.get(random.nextInt(options.size()));
    }

    /** Every open direction except straight back. */
    private List<Direction> forwardOptions(Maze maze) {
        Direction back = getDirection().opposite();
        List<Direction> options = new ArrayList<>();
        for (Direction candidate : Direction.MOVES) {
            if (candidate != back && canMove(candidate, maze)) {
                options.add(candidate);
            }
        }
        return options;
    }

    private Direction closestOptionTo(TilePosition goal, List<Direction> options) {
        TilePosition here = getTilePosition();
        return options.stream()
                .min(Comparator.comparingInt(option -> here
                        .offset(option.getColumnDelta(), option.getRowDelta())
                        .distanceSquaredTo(goal)))
                .orElse(Direction.NONE);
    }

    @Override
    public void draw(Graphics2D g, long frame) {
        int inset = 3;
        int size = TILE_SIZE - 2 * inset;
        int hover = (frame / 6) % 2 == 0 ? 0 : 1;
        int top = inset + hover;
        Color body = type.getColor();

        // antenna
        g.setColor(body.darker());
        g.setStroke(new BasicStroke(2f));
        g.drawLine(TILE_SIZE / 2, top + 1, TILE_SIZE / 2, top - 2);
        g.fillOval(TILE_SIZE / 2 - 2, top - 4, 4, 4);

        // body with a darker base for depth
        g.setColor(body.darker());
        g.fillRoundRect(inset, top + 2, size, size - 2, 12, 12);
        g.setColor(body);
        g.fillRoundRect(inset, top, size, size - 3, 12, 12);

        // visor with one glowing eye that looks where the enemy is heading
        int visorTop = top + size / 4;
        int visorHeight = size / 3;
        g.setColor(VISOR);
        g.fillRoundRect(inset + 3, visorTop, size - 6, visorHeight, 8, 8);

        int eyeSize = visorHeight - 2;
        int eyeX = TILE_SIZE / 2 - eyeSize / 2 + getFacing().getColumnDelta() * (size / 4);
        int eyeY = visorTop + 1 + getFacing().getRowDelta();
        g.setColor(EYE_GLOW);
        g.fillOval(eyeX, eyeY, eyeSize, eyeSize);
    }
}
