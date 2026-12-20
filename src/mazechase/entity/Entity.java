package mazechase.entity;

import java.awt.Graphics2D;

import mazechase.maze.Maze;
import mazechase.maze.TilePosition;

/**
 * Base class for everything that moves through the maze.
 *
 * <p>Movement is grid-based: an entity can only change direction when it sits exactly on a
 * tile. {@link #update(Maze)} is a <em>template method</em>. It handles the shared stepping and
 * tunnel wrap-around, and asks each subclass where to go through
 * {@link #chooseDirectionAtTile(Maze)}.
 */
public abstract class Entity {

    protected static final int TILE_SIZE = Maze.TILE_SIZE;

    private final TilePosition startTile;
    private final int speed;
    private int x;
    private int y;
    private Direction direction = Direction.NONE;
    private Direction facing = Direction.LEFT;

    /**
     * @param startTile where the entity starts and returns to after a reset
     * @param speed     pixels moved per game tick; must divide the tile size evenly so the
     *                  entity always lands exactly on tile boundaries
     */
    protected Entity(TilePosition startTile, int speed) {
        if (speed <= 0 || TILE_SIZE % speed != 0) {
            throw new IllegalArgumentException("Speed must divide the tile size (" + TILE_SIZE + "): " + speed);
        }
        this.startTile = startTile;
        this.speed = speed;
        placeAtStart();
    }

    /** Decides the direction to take when the entity is exactly on a tile. */
    protected abstract Direction chooseDirectionAtTile(Maze maze);

    /** Draws the entity with its top-left corner at (0, 0); the caller sets the position. */
    public abstract void draw(Graphics2D g, long frame);

    /** Called every tick while the entity is between two tiles. Does nothing by default. */
    protected void onBetweenTiles() {
    }

    public final void update(Maze maze) {
        if (isOnTile()) {
            setDirection(chooseDirectionAtTile(maze));
        } else {
            onBetweenTiles();
        }
        step(maze);
    }

    private void step(Maze maze) {
        x += direction.getColumnDelta() * speed;
        y += direction.getRowDelta() * speed;

        int mazeWidth = maze.getWidthInPixels();
        if (x <= -TILE_SIZE) {
            x += mazeWidth;
        } else if (x >= mazeWidth) {
            x -= mazeWidth;
        }
    }

    /** Puts the entity back on its start tile, standing still. */
    public void resetToStart() {
        placeAtStart();
    }

    private void placeAtStart() {
        x = startTile.column() * TILE_SIZE;
        y = startTile.row() * TILE_SIZE;
        direction = Direction.NONE;
    }

    // ---------------------------------------------------------------- queries

    public boolean canMove(Direction candidate, Maze maze) {
        if (candidate == Direction.NONE) {
            return false;
        }
        TilePosition next = getTilePosition().offset(candidate.getColumnDelta(), candidate.getRowDelta());
        return !maze.isWall(next);
    }

    public boolean isOnTile() {
        return Math.floorMod(x, TILE_SIZE) == 0 && Math.floorMod(y, TILE_SIZE) == 0;
    }

    /** The tile under the entity's centre. */
    public TilePosition getTilePosition() {
        int centreX = x + TILE_SIZE / 2;
        int centreY = y + TILE_SIZE / 2;
        return new TilePosition(Math.floorDiv(centreX, TILE_SIZE), Math.floorDiv(centreY, TILE_SIZE));
    }

    public double distanceTo(Entity other) {
        return Math.hypot(x - other.x, y - other.y);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public Direction getDirection() {
        return direction;
    }

    /** The last direction the entity moved in, used to point its eyes. Never {@code NONE}. */
    public Direction getFacing() {
        return facing;
    }

    public boolean isMoving() {
        return direction != Direction.NONE;
    }

    protected void setDirection(Direction newDirection) {
        direction = newDirection;
        if (newDirection != Direction.NONE) {
            facing = newDirection;
        }
    }
}
