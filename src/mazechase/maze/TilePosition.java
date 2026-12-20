package mazechase.maze;

/**
 * An immutable (column, row) coordinate on the maze grid.
 */
public record TilePosition(int column, int row) {

    public TilePosition offset(int columnDelta, int rowDelta) {
        return new TilePosition(column + columnDelta, row + rowDelta);
    }

    public int distanceSquaredTo(TilePosition other) {
        int dc = column - other.column;
        int dr = row - other.row;
        return dc * dc + dr * dr;
    }
}
