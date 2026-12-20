package mazechase.entity;

import java.awt.Color;
import java.awt.Graphics2D;

import mazechase.maze.Maze;
import mazechase.maze.TilePosition;

/**
 * The character the player steers.
 *
 * <p>Key presses are <em>buffered</em>. If you press a direction just before a junction, the
 * turn happens as soon as it becomes possible, so you don't have to time the key exactly.
 * Reversing works at any moment.
 */
public final class Player extends Entity {

    public static final int SPEED = 4;

    private static final Color BODY = new Color(0x3DDC97);
    private static final Color BODY_SHADOW = new Color(0x1F9E6B);
    private static final Color HIGHLIGHT = new Color(255, 255, 255, 90);
    private static final Color EYE_WHITE = Color.WHITE;
    private static final Color PUPIL = new Color(0x14102E);

    private Direction queuedDirection = Direction.NONE;

    public Player(TilePosition startTile) {
        super(startTile, SPEED);
    }

    public void queueDirection(Direction direction) {
        queuedDirection = direction;
    }

    @Override
    protected Direction chooseDirectionAtTile(Maze maze) {
        if (canMove(queuedDirection, maze)) {
            return queuedDirection;
        }
        if (canMove(getDirection(), maze)) {
            return getDirection();
        }
        return Direction.NONE;
    }

    @Override
    protected void onBetweenTiles() {
        if (queuedDirection != Direction.NONE && queuedDirection == getDirection().opposite()) {
            setDirection(queuedDirection);
        }
    }

    @Override
    public void resetToStart() {
        super.resetToStart();
        queuedDirection = Direction.NONE;
    }

    @Override
    public void draw(Graphics2D g, long frame) {
        drawIcon(g, TILE_SIZE, getFacing(), isMoving() ? frame : 0);
    }

    /**
     * Draws the player's look at any size. The HUD uses this for its life icons too.
     *
     * @param frame animation frame; pass 0 for a still pose
     */
    public static void drawIcon(Graphics2D g, int size, Direction facing, long frame) {
        int bounce = (frame / 4) % 2 == 0 ? 0 : size / 16;
        int inset = size / 10;
        int bodyWidth = size - 2 * inset;
        int bodyHeight = bodyWidth - bounce;
        int bodyTop = inset + bounce;

        g.setColor(BODY_SHADOW);
        g.fillOval(inset, bodyTop + size / 16, bodyWidth, bodyHeight);
        g.setColor(BODY);
        g.fillOval(inset, bodyTop, bodyWidth, bodyHeight);
        g.setColor(HIGHLIGHT);
        g.fillOval(inset + bodyWidth / 5, bodyTop + bodyHeight / 8, bodyWidth / 3, bodyHeight / 4);

        int eyeWidth = size / 4;
        int eyeHeight = size * 9 / 32;
        int eyeTop = bodyTop + bodyHeight / 4;
        int lookX = facing.getColumnDelta() * size / 12;
        int lookY = facing.getRowDelta() * size / 12;
        int leftEyeX = size / 2 - eyeWidth - size / 32 + lookX;
        int rightEyeX = size / 2 + size / 32 + lookX;

        g.setColor(EYE_WHITE);
        g.fillOval(leftEyeX, eyeTop + lookY, eyeWidth, eyeHeight);
        g.fillOval(rightEyeX, eyeTop + lookY, eyeWidth, eyeHeight);

        int pupilSize = eyeWidth / 2;
        int pupilOffsetX = (eyeWidth - pupilSize) / 2 + facing.getColumnDelta() * pupilSize / 2;
        int pupilOffsetY = (eyeHeight - pupilSize) / 2 + facing.getRowDelta() * pupilSize / 2;
        g.setColor(PUPIL);
        g.fillOval(leftEyeX + pupilOffsetX, eyeTop + lookY + pupilOffsetY, pupilSize, pupilSize);
        g.fillOval(rightEyeX + pupilOffsetX, eyeTop + lookY + pupilOffsetY, pupilSize, pupilSize);
    }
}
