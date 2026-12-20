package mazechase.maze;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * The playing field: walls, pellets and spawn points, built from a text layout
 * (see {@link MazeLayouts} for the legend).
 *
 * <p>The maze wraps horizontally, so an open tile on the left edge leads to the right edge.
 */
public final class Maze {

    public static final int TILE_SIZE = 32;

    private static final char WALL = '#';
    private static final char PELLET = '.';
    private static final char EMPTY = ' ';
    private static final char PLAYER_START = 'P';

    private static final Color WALL_FILL = new Color(0x1C1A4A);
    private static final Color WALL_EDGE = new Color(0x6C72FF);
    private static final Color PELLET_COLOR = new Color(0xFFD166);
    private static final int WALL_EDGE_WIDTH = 3;
    private static final int PELLET_SIZE = 6;

    private final int columns;
    private final int rows;
    private final boolean[][] walls;
    private final boolean[][] pellets;
    private final List<SpawnPoint> enemySpawns = new ArrayList<>();
    private TilePosition playerStart;
    private int remainingPellets;
    private BufferedImage cachedWallImage;

    public Maze(List<String> layout) {
        if (layout.isEmpty()) {
            throw new IllegalArgumentException("Maze layout is empty");
        }
        rows = layout.size();
        columns = layout.get(0).length();
        walls = new boolean[rows][columns];
        pellets = new boolean[rows][columns];
        parse(layout);
        removeUnreachablePellets();
    }

    private void parse(List<String> layout) {
        for (int row = 0; row < rows; row++) {
            String line = layout.get(row);
            if (line.length() != columns) {
                throw new IllegalArgumentException(
                        "Maze row " + row + " has " + line.length() + " tiles, expected " + columns);
            }
            for (int column = 0; column < columns; column++) {
                parseTile(line.charAt(column), new TilePosition(column, row));
            }
        }
        if (playerStart == null) {
            throw new IllegalArgumentException("Maze layout has no player start '" + PLAYER_START + "'");
        }
    }

    private void parseTile(char symbol, TilePosition position) {
        switch (symbol) {
            case WALL -> walls[position.row()][position.column()] = true;
            case PELLET -> pellets[position.row()][position.column()] = true;
            case EMPTY -> { /* open corridor, nothing to place */ }
            case PLAYER_START -> {
                if (playerStart != null) {
                    throw new IllegalArgumentException("Maze layout has more than one player start");
                }
                playerStart = position;
            }
            default -> {
                if (!Character.isLetter(symbol)) {
                    throw new IllegalArgumentException("Unknown maze symbol '" + symbol + "' at " + position);
                }
                enemySpawns.add(new SpawnPoint(symbol, position));
            }
        }
    }

    /**
     * Keeps only pellets the player can actually reach, so every level can be finished.
     */
    private void removeUnreachablePellets() {
        boolean[][] reachable = new boolean[rows][columns];
        Deque<TilePosition> toVisit = new ArrayDeque<>();
        toVisit.push(playerStart);
        reachable[playerStart.row()][playerStart.column()] = true;

        while (!toVisit.isEmpty()) {
            TilePosition current = toVisit.pop();
            TilePosition[] neighbours = {
                current.offset(0, -1), current.offset(0, 1), current.offset(-1, 0), current.offset(1, 0)
            };
            for (TilePosition neighbour : neighbours) {
                if (isWall(neighbour)) {
                    continue;
                }
                int column = wrapColumn(neighbour.column());
                if (!reachable[neighbour.row()][column]) {
                    reachable[neighbour.row()][column] = true;
                    toVisit.push(new TilePosition(column, neighbour.row()));
                }
            }
        }

        remainingPellets = 0;
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                pellets[row][column] &= reachable[row][column];
                if (pellets[row][column]) {
                    remainingPellets++;
                }
            }
        }
    }

    // ------------------------------------------------------------------ queries

    /** Tiles above or below the maze count as walls; columns wrap around. */
    public boolean isWall(TilePosition position) {
        int row = position.row();
        if (row < 0 || row >= rows) {
            return true;
        }
        return walls[row][wrapColumn(position.column())];
    }

    /**
     * Removes the pellet at the given tile, if there is one.
     *
     * @return {@code true} if a pellet was eaten
     */
    public boolean eatPelletAt(TilePosition position) {
        if (!hasPelletAt(position)) {
            return false;
        }
        pellets[position.row()][wrapColumn(position.column())] = false;
        remainingPellets--;
        return true;
    }

    public boolean hasPelletAt(TilePosition position) {
        int row = position.row();
        return row >= 0 && row < rows && pellets[row][wrapColumn(position.column())];
    }

    public int getRemainingPellets() {
        return remainingPellets;
    }

    public TilePosition getPlayerStart() {
        return playerStart;
    }

    public List<SpawnPoint> getEnemySpawns() {
        return Collections.unmodifiableList(enemySpawns);
    }

    public int getWidthInPixels() {
        return columns * TILE_SIZE;
    }

    public int getHeightInPixels() {
        return rows * TILE_SIZE;
    }

    private int wrapColumn(int column) {
        return Math.floorMod(column, columns);
    }

    // ---------------------------------------------------------------- rendering

    public void draw(Graphics2D g) {
        g.drawImage(getWallImage(), 0, 0, null);
        drawPellets(g);
    }

    private void drawPellets(Graphics2D g) {
        g.setColor(PELLET_COLOR);
        int offset = (TILE_SIZE - PELLET_SIZE) / 2;
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                if (pellets[row][column]) {
                    g.fillOval(column * TILE_SIZE + offset, row * TILE_SIZE + offset, PELLET_SIZE, PELLET_SIZE);
                }
            }
        }
    }

    /** Walls never change, so they are drawn once into an image and reused every frame. */
    private BufferedImage getWallImage() {
        if (cachedWallImage == null) {
            cachedWallImage = renderWalls();
        }
        return cachedWallImage;
    }

    private BufferedImage renderWalls() {
        BufferedImage image = new BufferedImage(getWidthInPixels(), getHeightInPixels(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setStroke(new BasicStroke(WALL_EDGE_WIDTH, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                if (walls[row][column]) {
                    drawWallTile(g, column, row);
                }
            }
        }
        g.dispose();
        return image;
    }

    /** Fills the tile and outlines only the sides that face a corridor, so walls look joined. */
    private void drawWallTile(Graphics2D g, int column, int row) {
        int left = column * TILE_SIZE;
        int top = row * TILE_SIZE;
        int right = left + TILE_SIZE - 1;
        int bottom = top + TILE_SIZE - 1;
        int inset = WALL_EDGE_WIDTH / 2 + 1;

        g.setColor(WALL_FILL);
        g.fillRect(left, top, TILE_SIZE, TILE_SIZE);

        g.setColor(WALL_EDGE);
        if (isOpenForDrawing(column, row - 1)) {
            g.drawLine(left, top + inset, right, top + inset);
        }
        if (isOpenForDrawing(column, row + 1)) {
            g.drawLine(left, bottom - inset, right, bottom - inset);
        }
        if (isOpenForDrawing(column - 1, row)) {
            g.drawLine(left + inset, top, left + inset, bottom);
        }
        if (isOpenForDrawing(column + 1, row)) {
            g.drawLine(right - inset, top, right - inset, bottom);
        }
    }

    /** Outside the grid counts as wall here, so the outer border has no edge facing the window. */
    private boolean isOpenForDrawing(int column, int row) {
        boolean insideGrid = row >= 0 && row < rows && column >= 0 && column < columns;
        return insideGrid && !walls[row][column];
    }
}
