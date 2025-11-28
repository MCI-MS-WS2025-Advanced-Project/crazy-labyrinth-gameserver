package mci.dibse.crazylabyrinth.gameserver.service.pathfindingservice;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.Collections;
import mci.dibse.crazylabyrinth.gameserver.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.model.GameBoard;
import mci.dibse.crazylabyrinth.gameserver.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.model.enums.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests for PathfindingService.isPathValid() method.
 */
@DisplayName("PathfindingService - isPathValid")
class IsPathValidTest extends PathfindingServiceTestBase {

    @Test
    @DisplayName("Should return true when start and target are the same")
    void testIsPathValid_SameStartAndTarget_ReturnsTrue() {
        GameBoard board = createSimpleBoard(3, 3);
        Coordinates start = new Coordinates(1, 1);

        assertTrue(pathfindingService.isPathValid(board, start, start));
    }

    @Test
    @DisplayName("Should return false when inputs are null")
    void testIsPathValid_NullInputs_ReturnsFalse() {
        GameBoard board = createSimpleBoard(3, 3);
        Coordinates coords = new Coordinates(0, 0);

        assertFalse(pathfindingService.isPathValid(null, coords, coords));
        assertFalse(pathfindingService.isPathValid(board, null, coords));
        assertFalse(pathfindingService.isPathValid(board, coords, null));
    }

    @Test
    @DisplayName("Should return false when coordinates are out of bounds")
    void testIsPathValid_OutOfBounds_ReturnsFalse() {
        GameBoard board = createSimpleBoard(3, 3);
        Coordinates start = new Coordinates(0, 0);
        Coordinates outOfBounds = new Coordinates(5, 5);

        assertFalse(pathfindingService.isPathValid(board, start, outOfBounds));
        assertFalse(pathfindingService.isPathValid(board, outOfBounds, start));
    }

    @Test
    @DisplayName("Should return true for a straight horizontal path")
    void testIsPathValid_StraightPath_ReturnsTrue() {
        // Create a horizontal corridor: [→][→][→]
        GameBoard board = new GameBoard();
        board.setRows(1);
        board.setCols(3);
        Tile[][] tiles = new Tile[1][3];

        // All tiles have LEFT and RIGHT openings
        for (int i = 0; i < 3; i++) {
            tiles[0][i] =
                    new Tile(Arrays.asList(Direction.LEFT, Direction.RIGHT), null, null, false);
        }

        board.setTiles(tiles);

        Coordinates start = new Coordinates(0, 0);
        Coordinates target = new Coordinates(2, 0);

        assertTrue(pathfindingService.isPathValid(board, start, target));
    }

    @Test
    @DisplayName("Should return false when tiles have no connecting entrances")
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
    @DisplayName("Should return false for L-shaped path with blocked middle tile")
    void testIsPathValid_LShapedPath_BlockedMiddle() {
        // Create an L-shaped path with blocked middle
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

        assertFalse(pathfindingService.isPathValid(board, start, target));
    }

    @Test
    @DisplayName("Should return true for complex 3x3 maze with valid path")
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
    @DisplayName("Performance test: isPathValid on 11x11 board")
    void testPerformance_IsPathValid_LargeBoard_11x11() {
        // Test the isPathValid method performance on large board
        GameBoard board = createSimpleBoard(11, 11);
        Coordinates start = new Coordinates(0, 0);
        Coordinates target = new Coordinates(10, 10);

        long startTime = System.nanoTime();
        boolean isValid = pathfindingService.isPathValid(board, start, target);
        long endTime = System.nanoTime();
        long durationMs = (endTime - startTime) / 1_000_000;

        assertTrue(isValid);
        assertTrue(durationMs < 20, "isPathValid took " + durationMs + "ms, expected < 20ms");
        System.out.println("isPathValid on 11x11 board completed in " + durationMs + "ms");
    }
}
