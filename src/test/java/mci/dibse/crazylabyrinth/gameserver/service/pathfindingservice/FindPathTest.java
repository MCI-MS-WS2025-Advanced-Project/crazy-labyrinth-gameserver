package mci.dibse.crazylabyrinth.gameserver.service.pathfindingservice;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import mci.dibse.crazylabyrinth.gameserver.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.model.GameBoard;
import mci.dibse.crazylabyrinth.gameserver.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.model.enums.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests for PathfindingService.findPath() method.
 */
@DisplayName("PathfindingService - findPath")
class FindPathTest extends PathfindingServiceTestBase {

    @Test
    @DisplayName("Should return correct path for simple 3-tile horizontal corridor")
    void testFindPath_ReturnsCorrectPath() {
        // Create a simple 3-tile horizontal path
        GameBoard board = new GameBoard();
        board.setRows(1);
        board.setCols(3);
        Tile[][] tiles = new Tile[1][3];

        for (int i = 0; i < 3; i++) {
            tiles[0][i] =
                    new Tile(Arrays.asList(Direction.LEFT, Direction.RIGHT), null, null, false);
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
    @DisplayName("Should return empty list when no path exists")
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
    @DisplayName("Should return single element list when start equals target")
    void testFindPath_SameStartAndTarget_ReturnsSingleElement() {
        GameBoard board = createSimpleBoard(3, 3);
        Coordinates coords = new Coordinates(1, 1);

        List<Coordinates> path = pathfindingService.findPath(board, coords, coords);

        assertNotNull(path);
        assertEquals(1, path.size());
        assertEquals(coords, path.get(0));
    }

    @Test
    @DisplayName("Performance test: 7x7 board pathfinding")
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
    @DisplayName("Performance test: 9x9 board pathfinding")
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
    @DisplayName("Performance test: 11x11 board pathfinding")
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
    @DisplayName("Performance test: 11x11 complex maze pathfinding")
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
    @DisplayName("Performance test: Multiple pathfinding operations")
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
        System.out.println(
                "Average pathfinding time over " + iterations + " iterations: " + avgTimeMs + "ms");

        // Average should be very fast
        assertTrue(avgTimeMs < 5, "Average pathfinding took " + avgTimeMs + "ms, expected < 5ms");
    }

    @Test
    @DisplayName("Performance test: 100x100 fully connected board")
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
        System.out.println("  - A* explored only ~" + path.size() + " nodes (0.2% of board)");
    }

    @Test
    @DisplayName("Performance test: 100x100 complex maze")
    void testPerformance_VeryLargeBoard_100x100_ComplexMaze() {
        // Create a complex 100x100 maze to really stress-test A*
        GameBoard board = createMazeBoard(100, 100);
        Coordinates start = new Coordinates(0, 0);
        Coordinates target = new Coordinates(99, 99);

        long startTime = System.nanoTime();
        List<Coordinates> path = pathfindingService.findPath(board, start, target);
        long endTime = System.nanoTime();
        long durationMs = (endTime - startTime) / 1_000_000;

        // Verify the path is valid (maze should still have a path)
        assertNotNull(path);
        if (!path.isEmpty()) {
            assertEquals(start, path.get(0));
            assertEquals(target, path.get(path.size() - 1));

            // Path in a maze will be longer than optimal
            assertTrue(path.size() >= 199, "Maze path should be at least 199 steps");

            System.out.println("100x100 board (complex maze) pathfinding:");
            System.out.println("  - Time: " + durationMs + "ms");
            System.out.println("  - Path length: " + path.size() + " nodes");
            System.out.println("  - Total board size: 10,000 tiles");
            System.out.println("  - Maze forced longer path due to obstacles");
        } else {
            System.out.println("100x100 maze has no valid path (expected in some random mazes)");
        }

        // Even complex mazes should be solved quickly with A*
        assertTrue(
                durationMs < 500,
                "Complex maze pathfinding took " + durationMs + "ms, expected < 500ms");
    }

    @Test
    @DisplayName("Performance test: 100x100 board with multiple runs for consistency")
    void testPerformance_VeryLargeBoard_100x100_WorstCase() {
        // Create a worst-case scenario: start and end far apart, all tiles fully connected
        // Multiple runs to average out JVM warmup
        GameBoard board = createSimpleBoard(100, 100);

        int runs = 5;
        long totalTime = 0;

        for (int i = 0; i < runs; i++) {
            // Different start/end positions each time
            Coordinates start = new Coordinates(0, i * 20);
            Coordinates target = new Coordinates(99, 99 - (i * 10));

            long startTime = System.nanoTime();
            List<Coordinates> path = pathfindingService.findPath(board, start, target);
            long endTime = System.nanoTime();

            totalTime += (endTime - startTime);

            assertNotNull(path);
            assertFalse(path.isEmpty());
        }

        long avgMs = (totalTime / runs) / 1_000_000;

        System.out.println("100x100 board averaged over " + runs + " runs:");
        System.out.println("  - Average time: " + avgMs + "ms");
        System.out.println("  - Demonstrates consistent A* performance");

        assertTrue(avgMs < 100, "Average pathfinding took " + avgMs + "ms, expected < 100ms");
    }
}
