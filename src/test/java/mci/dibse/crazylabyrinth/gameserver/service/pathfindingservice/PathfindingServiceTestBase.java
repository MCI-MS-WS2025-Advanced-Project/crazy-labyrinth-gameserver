package mci.dibse.crazylabyrinth.gameserver.service.pathfindingservice;

import java.util.Arrays;
import mci.dibse.crazylabyrinth.gameserver.model.GameBoard;
import mci.dibse.crazylabyrinth.gameserver.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.service.PathfindingService;
import mci.dibse.crazylabyrinth.gameserver.service.PathfindingServiceImpl;
import org.junit.jupiter.api.BeforeEach;

/**
 * Base test class for PathfindingService tests.
 * Contains common setup and helper methods.
 */
public abstract class PathfindingServiceTestBase {

    protected PathfindingService pathfindingService;

    @BeforeEach
    void setUp() {
        pathfindingService = new PathfindingServiceImpl();
    }

    /**
     * Helper method to create a simple fully-connected board for testing.
     */
    protected GameBoard createSimpleBoard(int rows, int cols) {
        GameBoard board = new GameBoard();
        board.setRows(rows);
        board.setCols(cols);
        Tile[][] tiles = new Tile[rows][cols];

        // Create tiles with all directions open
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                tiles[i][j] =
                        new Tile(
                                Arrays.asList(
                                        Direction.UP,
                                        Direction.DOWN,
                                        Direction.LEFT,
                                        Direction.RIGHT),
                                null,
                                null,
                                false);
            }
        }

        board.setTiles(tiles);
        return board;
    }

    /**
     * Helper method to create a maze board with some obstacles for performance testing.
     * Creates a maze pattern where some tiles have restricted openings.
     */
    protected GameBoard createMazeBoard(int rows, int cols) {
        GameBoard board = new GameBoard();
        board.setRows(rows);
        board.setCols(cols);
        Tile[][] tiles = new Tile[rows][cols];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                // Create a pattern: every 3rd tile has limited openings
                if ((i + j) % 3 == 0) {
                    // Limited openings (2 directions)
                    if (i % 2 == 0) {
                        tiles[i][j] =
                                new Tile(
                                        Arrays.asList(Direction.RIGHT, Direction.DOWN),
                                        null,
                                        null,
                                        false);
                    } else {
                        tiles[i][j] =
                                new Tile(
                                        Arrays.asList(Direction.LEFT, Direction.UP),
                                        null,
                                        null,
                                        false);
                    }
                } else {
                    // Full openings
                    tiles[i][j] =
                            new Tile(
                                    Arrays.asList(
                                            Direction.UP,
                                            Direction.DOWN,
                                            Direction.LEFT,
                                            Direction.RIGHT),
                                    null,
                                    null,
                                    false);
                }
            }
        }

        board.setTiles(tiles);
        return board;
    }
}
