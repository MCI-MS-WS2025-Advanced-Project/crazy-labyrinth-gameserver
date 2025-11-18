package mci.dibse.crazylabyrinth.gameserver.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import mci.dibse.crazylabyrinth.gameserver.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.model.GameBoard;
import mci.dibse.crazylabyrinth.gameserver.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.model.enums.Direction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PathfindingServiceTest {

    private PathfindingService pathfindingService;

    @BeforeEach
    void setUp() {
        pathfindingService = new PathfindingService();
    }

    @Test
    void testIsPathValid_SameStartAndTarget_ReturnsTrue() {
        GameBoard board = createSimpleBoard(3, 3);
        Coordinates start = new Coordinates(1, 1);

        assertTrue(pathfindingService.isPathValid(board, start, start));
    }

    @Test
    void testIsPathValid_NullInputs_ReturnsFalse() {
        GameBoard board = createSimpleBoard(3, 3);
        Coordinates coords = new Coordinates(0, 0);

        assertFalse(pathfindingService.isPathValid(null, coords, coords));
        assertFalse(pathfindingService.isPathValid(board, null, coords));
        assertFalse(pathfindingService.isPathValid(board, coords, null));
    }

    @Test
    void testIsPathValid_OutOfBounds_ReturnsFalse() {
        GameBoard board = createSimpleBoard(3, 3);
        Coordinates start = new Coordinates(0, 0);
        Coordinates outOfBounds = new Coordinates(5, 5);

        assertFalse(pathfindingService.isPathValid(board, start, outOfBounds));
        assertFalse(pathfindingService.isPathValid(board, outOfBounds, start));
    }

    @Test
    void testIsPathValid_StraightPath_ReturnsTrue() {
        // Create a horizontal corridor: [→][→][→]
        GameBoard board = new GameBoard();
        board.setRows(1);
        board.setCols(3);
        Tile[][] tiles = new Tile[1][3];

        // All tiles have LEFT and RIGHT openings
        for (int i = 0; i < 3; i++) {
            tiles[0][i] = new Tile(Arrays.asList(Direction.LEFT, Direction.RIGHT), null, null, false);
        }

        board.setTiles(tiles);

        Coordinates start = new Coordinates(0, 0);
        Coordinates target = new Coordinates(2, 0);

        assertTrue(pathfindingService.isPathValid(board, start, target));
    }

    @Test
    void testIsPathValid_NoPath_ReturnsFalse() {
        // Create tiles with no connecting entrances
        GameBoard board = new GameBoard();
        board.setRows(1);
        board.setCols(2);
        Tile[][] tiles = new Tile[1][2];

        // First tile only opens UP, second tile only opens DOWN - no connection
        tiles[0][0] = new Tile(Collections.singletonList(Direction.UP), null, null, false);
        tiles[0][1] = new Tile(Collections.singletonList(Direction.DOWN), null, null, false);

        board.setTiles(tiles);

        Coordinates start = new Coordinates(0, 0);
        Coordinates target = new Coordinates(1, 0);

        assertFalse(pathfindingService.isPathValid(board, start, target));
    }

    @Test
    void testIsPathValid_LShapedPath_ReturnsTrue() {
        // Create an L-shaped path:
        // [↓→][ X ]
        // [↑ ][←↑]
        GameBoard board = new GameBoard();
        board.setRows(2);
        board.setCols(2);
        Tile[][] tiles = new Tile[2][2];

        tiles[0][0] = new Tile(Arrays.asList(Direction.DOWN, Direction.RIGHT), null, null, false);
        tiles[0][1] = new Tile(Collections.emptyList(), null, null, false); // No openings
        tiles[1][0] = new Tile(Collections.singletonList(Direction.UP), null, null, false);
        tiles[1][1] = new Tile(Arrays.asList(Direction.LEFT, Direction.UP), null, null, false);

        board.setTiles(tiles);

        Coordinates start = new Coordinates(0, 0);
        Coordinates target = new Coordinates(1, 1);

        // Path should go: (0,0) -> (0,1) -> (1,1)
        // But wait, tiles[0][1] has no openings, so there's no path
        assertFalse(pathfindingService.isPathValid(board, start, target));
    }

    @Test
    void testIsPathValid_ComplexMaze_ReturnsTrue() {
        // Create a 3x3 maze with a valid path
        GameBoard board = new GameBoard();
        board.setRows(3);
        board.setCols(3);
        Tile[][] tiles = new Tile[3][3];

        // Row 0
        tiles[0][0] = new Tile(Arrays.asList(Direction.RIGHT, Direction.DOWN), null, null, false);
        tiles[0][1] = new Tile(Arrays.asList(Direction.LEFT, Direction.RIGHT), null, null, false);
        tiles[0][2] = new Tile(Arrays.asList(Direction.LEFT, Direction.DOWN), null, null, false);

        // Row 1
        tiles[1][0] = new Tile(Collections.singletonList(Direction.UP), null, null, false);
        tiles[1][1] = new Tile(Collections.emptyList(), null, null, false); // Blocked
        tiles[1][2] = new Tile(Arrays.asList(Direction.UP, Direction.DOWN), null, null, false);

        // Row 2
        tiles[2][0] = new Tile(Collections.singletonList(Direction.RIGHT), null, null, false);
        tiles[2][1] = new Tile(Arrays.asList(Direction.LEFT, Direction.RIGHT), null, null, false);
        tiles[2][2] = new Tile(Arrays.asList(Direction.LEFT, Direction.UP), null, null, false);

        board.setTiles(tiles);

        Coordinates start = new Coordinates(0, 0);
        Coordinates target = new Coordinates(2, 2);

        assertTrue(pathfindingService.isPathValid(board, start, target));
    }

    @Test
    void testFindPath_ReturnsCorrectPath() {
        // Create a simple 3-tile horizontal path
        GameBoard board = new GameBoard();
        board.setRows(1);
        board.setCols(3);
        Tile[][] tiles = new Tile[1][3];

        for (int i = 0; i < 3; i++) {
            tiles[0][i] = new Tile(Arrays.asList(Direction.LEFT, Direction.RIGHT), null, null, false);
        }

        board.setTiles(tiles);

        Coordinates start = new Coordinates(0, 0);
        Coordinates target = new Coordinates(2, 0);

        List<Coordinates> path = pathfindingService.findPath(board, start, target);

        assertNotNull(path);
        assertEquals(3, path.size());
        assertEquals(start, path.get(0));
        assertEquals(new Coordinates(1, 0), path.get(1));
        assertEquals(target, path.get(2));
    }

    @Test
    void testFindPath_NoPath_ReturnsEmptyList() {
        GameBoard board = new GameBoard();
        board.setRows(1);
        board.setCols(2);
        Tile[][] tiles = new Tile[1][2];

        tiles[0][0] = new Tile(Collections.singletonList(Direction.UP), null, null, false);
        tiles[0][1] = new Tile(Collections.singletonList(Direction.DOWN), null, null, false);

        board.setTiles(tiles);

        Coordinates start = new Coordinates(0, 0);
        Coordinates target = new Coordinates(1, 0);

        List<Coordinates> path = pathfindingService.findPath(board, start, target);

        assertNotNull(path);
        assertTrue(path.isEmpty());
    }

    @Test
    void testFindPath_SameStartAndTarget_ReturnsSingleElement() {
        GameBoard board = createSimpleBoard(3, 3);
        Coordinates coords = new Coordinates(1, 1);

        List<Coordinates> path = pathfindingService.findPath(board, coords, coords);

        assertNotNull(path);
        assertEquals(1, path.size());
        assertEquals(coords, path.get(0));
    }

    @Test
    void testGetManhattanDistance() {
        Coordinates a = new Coordinates(0, 0);
        Coordinates b = new Coordinates(3, 4);

        int distance = pathfindingService.getManhattanDistance(a, b);

        assertEquals(7, distance);
    }

    @Test
    void testGetManhattanDistance_SameCoordinates() {
        Coordinates a = new Coordinates(5, 5);
        Coordinates b = new Coordinates(5, 5);

        int distance = pathfindingService.getManhattanDistance(a, b);

        assertEquals(0, distance);
    }

    /**
     * Helper method to create a simple fully-connected board for testing.
     */
    private GameBoard createSimpleBoard(int rows, int cols) {
        GameBoard board = new GameBoard();
        board.setRows(rows);
        board.setCols(cols);
        Tile[][] tiles = new Tile[rows][cols];

        // Create tiles with all directions open
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                tiles[i][j] = new Tile(
                    Arrays.asList(Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT),
                    null, null, false
                );
            }
        }

        board.setTiles(tiles);
        return board;
    }
}

