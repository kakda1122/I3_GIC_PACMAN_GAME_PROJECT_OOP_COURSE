package mazechase.entity;

import java.util.List;

/**
 * The four movement directions, plus {@link #NONE} for standing still.
 */
public enum Direction {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0),
    NONE(0, 0);

    /** Every direction that actually moves, in a fixed order. */
    public static final List<Direction> MOVES = List.of(UP, LEFT, DOWN, RIGHT);

    private final int columnDelta;
    private final int rowDelta;

    Direction(int columnDelta, int rowDelta) {
        this.columnDelta = columnDelta;
        this.rowDelta = rowDelta;
    }

    public int getColumnDelta() {
        return columnDelta;
    }

    public int getRowDelta() {
        return rowDelta;
    }

    public Direction opposite() {
        return switch (this) {
            case UP -> DOWN;
            case DOWN -> UP;
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
            case NONE -> NONE;
        };
    }
}
