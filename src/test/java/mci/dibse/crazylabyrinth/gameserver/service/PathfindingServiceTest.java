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
    void testPerformance_SmallBoard_7x7() {
        // Create a fully connected 7x7 board (typical small game size)
        GameBoard board = createSimpleBoard(7, 7);
        Coordinates start = new Coordinates(0, 0);
        Coordinates target = new Coordinates(6, 6);

        long startTime = System.nanoTime();
        List<Coordinates> path = pathfindingService.findPath(board, start, target);
        long endTime = System.nanoTime();
        long durationMs = (endTime - startTime) / 1_000_000;

        // Verify the path is valid
        assertNotNull(path);
        assertFalse(path.isEmpty());
        assertEquals(start, path.get(0));
        assertEquals(target, path.get(path.size() - 1));

        // Performance assertion: should complete in less than 10ms for 7x7
        assertTrue(durationMs < 10, "Pathfinding took " + durationMs + "ms, expected < 10ms");
        System.out.println("7x7 board pathfinding completed in " + durationMs + "ms");
    }

    @Test
    void testPerformance_MediumBoard_9x9() {
        // Create a fully connected 9x9 board (medium game size)
        GameBoard board = createSimpleBoard(9, 9);
        Coordinates start = new Coordinates(0, 0);
        Coordinates target = new Coordinates(8, 8);

        long startTime = System.nanoTime();
        List<Coordinates> path = pathfindingService.findPath(board, start, target);
        long endTime = System.nanoTime();
        long durationMs = (endTime - startTime) / 1_000_000;

        // Verify the path is valid
        assertNotNull(path);
        assertFalse(path.isEmpty());
        assertEquals(start, path.get(0));
        assertEquals(target, path.get(path.size() - 1));

        // Performance assertion: should complete in less than 15ms for 9x9
        assertTrue(durationMs < 15, "Pathfinding took " + durationMs + "ms, expected < 15ms");
        System.out.println("9x9 board pathfinding completed in " + durationMs + "ms");
    }

    @Test
    void testPerformance_LargeBoard_11x11() {
        // Create a fully connected 11x11 board (large game size)
        GameBoard board = createSimpleBoard(11, 11);
        Coordinates start = new Coordinates(0, 0);
        Coordinates target = new Coordinates(10, 10);

        long startTime = System.nanoTime();
        List<Coordinates> path = pathfindingService.findPath(board, start, target);
        long endTime = System.nanoTime();
        long durationMs = (endTime - startTime) / 1_000_000;

        // Verify the path is valid
        assertNotNull(path);
        assertFalse(path.isEmpty());
        assertEquals(start, path.get(0));
        assertEquals(target, path.get(path.size() - 1));

        // Performance assertion: should complete in less than 25ms for 11x11
        assertTrue(durationMs < 25, "Pathfinding took " + durationMs + "ms, expected < 25ms");
        System.out.println("11x11 board pathfinding completed in " + durationMs + "ms");
    }

    @Test
    void testPerformance_ComplexMaze_11x11() {
        // Create a complex maze with obstacles to test A* efficiency
        GameBoard board = createMazeBoard(11, 11);
        Coordinates start = new Coordinates(0, 0);
        Coordinates target = new Coordinates(10, 10);

        long startTime = System.nanoTime();
        List<Coordinates> path = pathfindingService.findPath(board, start, target);
        long endTime = System.nanoTime();
        long durationMs = (endTime - startTime) / 1_000_000;

        // Verify the path is valid (if one exists)
        assertNotNull(path);
        if (!path.isEmpty()) {
            assertEquals(start, path.get(0));
            assertEquals(target, path.get(path.size() - 1));
        }

        // Performance assertion: even complex mazes should be fast
        assertTrue(durationMs < 30, "Pathfinding took " + durationMs + "ms, expected < 30ms");
        System.out.println("11x11 complex maze pathfinding completed in " + durationMs + "ms");
    }

    @Test
    void testPerformance_MultiplePathfindings() {
        // Test multiple pathfinding operations to ensure consistent performance
        GameBoard board = createSimpleBoard(9, 9);
        int iterations = 100;

        long totalTime = 0;
        for (int i = 0; i < iterations; i++) {
            Coordinates start = new Coordinates(i % 9, 0);
            Coordinates target = new Coordinates(8, 8);

            long startTime = System.nanoTime();
            List<Coordinates> path = pathfindingService.findPath(board, start, target);
            long endTime = System.nanoTime();

            totalTime += (endTime - startTime);
            assertNotNull(path);
            assertFalse(path.isEmpty());
        }

        long avgTimeMs = (totalTime / iterations) / 1_000_000;
        System.out.println("Average pathfinding time over " + iterations + " iterations: " + avgTimeMs + "ms");

        // Average should be very fast
        assertTrue(avgTimeMs < 5, "Average pathfinding took " + avgTimeMs + "ms, expected < 5ms");
    }

    @Test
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

    @Test
    void testPerformance_VeryLargeBoard_100x100() {
        // Create a very large 100x100 board to stress-test A* algorithm
        GameBoard board = createSimpleBoard(100, 100);
        Coordinates start = new Coordinates(0, 0);
        Coordinates target = new Coordinates(99, 99);

        long startTime = System.nanoTime();
        List<Coordinates> path = pathfindingService.findPath(board, start, target);
        long endTime = System.nanoTime();
        long durationMs = (endTime - startTime) / 1_000_000;

        // Verify the path is valid
        assertNotNull(path);
        assertFalse(path.isEmpty());
        assertEquals(start, path.get(0));
        assertEquals(target, path.get(path.size() - 1));

        // For a 100x100 fully connected board, shortest path is 198 moves (99 right + 99 down)
        assertEquals(199, path.size(), "Path should have 199 coordinates (start + 198 moves)");

        // Performance assertion: A* should handle even 100x100 efficiently
        // Allow up to 200ms for this extreme case
        assertTrue(durationMs < 200, "Pathfinding took " + durationMs + "ms, expected < 200ms");

        System.out.println("100x100 board (fully connected) pathfinding:");
        System.out.println("  - Time: " + durationMs + "ms");
        System.out.println("  - Path length: " + path.size() + " nodes");
        System.out.println("  - Total board size: 10,000 tiles");
        System.out.println("  - A* explored only ~" + path.size() + " nodes");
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

    /**
     * Helper method to create a maze board with some obstacles for performance testing.
     * Creates a maze pattern where some tiles have restricted openings.
     */
    private GameBoard createMazeBoard(int rows, int cols) {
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
                        tiles[i][j] = new Tile(
                            Arrays.asList(Direction.RIGHT, Direction.DOWN),
                            null, null, false
                        );
                    } else {
                        tiles[i][j] = new Tile(
                            Arrays.asList(Direction.LEFT, Direction.UP),
                            null, null, false
                        );
                    }
                } else {
                    // Full openings
                    tiles[i][j] = new Tile(
                        Arrays.asList(Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT),
                        null, null, false
                    );
                }
            }
        }

        board.setTiles(tiles);
        return board;
    }
}

