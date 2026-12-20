package mazechase.maze;

import java.util.List;

/**
 * The text layouts for every maze. Each layout is 19 columns by 21 rows.
 *
 * <pre>
 * Legend
 *   #   wall
 *   .   corridor with a pellet
 *   ' ' corridor without a pellet (open tunnel edges, hidden pockets)
 *   P   player start
 *   C   Chaser enemy start      (heads straight for the player)
 *   A   Ambusher enemy start    (aims a few tiles ahead of the player)
 *   W   Wanderer enemy start    (roams at random)
 * </pre>
 *
 * A row whose first and last tiles are open is a tunnel: walking off one side brings you
 * out on the other.
 */
public final class MazeLayouts {

    /** Wide corridors, a single tunnel and two enemies. */
    public static final List<String> EASY = List.of(
            "###################",
            "#.................#",
            "#.###.#.###.#.###.#",
            "#.#...#.....#...#.#",
            "#.#.#####.#####.#.#",
            "#.................#",
            "###.##.#####.##.###",
            "#........W........#",
            "#.###.#.###.#.###.#",
            "..#.....#C#.....#..",
            "#.#.###.#.#.###.#.#",
            "#.................#",
            "#.##.##.#.#.##.##.#",
            "#....#.......#....#",
            "#.##.#.#####.#.##.#",
            "#.#......P......#.#",
            "#.#.###.#.#.###.#.#",
            "#.......#.#.......#",
            "#.#####.#.#.#####.#",
            "#.................#",
            "###################");

    /** The team's original hand-made maze, converted to the new legend. */
    public static final List<String> MEDIUM = List.of(
            "###################",
            "#..........W......#",
            "#.#.###.###.###.#.#",
            "#...###.....###...#",
            "#.### ####### ###.#",
            " .......###.....#. ",
            "#.#.#.#.###.#.#.#.#",
            "#.#...............#",
            "#.###.#######.###.#",
            "#...#.........#...#",
            "###.###.###.###.#.#",
            "##....#.###.#.....#",
            "##.##.#.P.....#.#.#",
            "##.##.#.#####.#.#.#",
            "#..C....##........#",
            "#.##.##.##.###.##.#",
            "#..A..............#",
            "#.#####.##.###.##.#",
            "#.....#......#....#",
            "#.....#....W..#...#",
            "###################");

    /** Tight corridors and four enemies, two of which hunt the player directly. */
    public static final List<String> HARD = List.of(
            "###################",
            "#...#.........#...#",
            "#.#.#.#######.#.#.#",
            "#.#......C......#.#",
            "#.###.##.#.##.###.#",
            "#.....#..#..#.....#",
            "###.#.#.###.#.#.###",
            "#...#...C.A...#...#",
            "#.#####.# #.#####.#",
            "......#..W..#......",
            "#.###.#.###.#.###.#",
            "#...#.........#...#",
            "###.#.###.###.#.###",
            "#........P........#",
            "#.##.####.####.##.#",
            "#..#...........#..#",
            "##.#.#.#####.#.#.##",
            "#....#...#...#....#",
            "#.######.#.######.#",
            "#.................#",
            "###################");

    private MazeLayouts() {
    }
}
