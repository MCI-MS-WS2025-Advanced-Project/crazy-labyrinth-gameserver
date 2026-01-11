package mci.dibse.crazylabyrinth.gameserver.domain.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Board;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.TileShape;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for PathFindingService
 * Maps to test cases: UT-MOVE-06, UT-MOVE-07
 * Requirements: S4.4.5, S4.4.6
 */
@DisplayName("PathFindingService Tests")
class PathFindingServiceTest {

    private PathFindingService pathFindingService;

    @BeforeEach
    void setUp() {
        pathFindingService = new PathFindingService();
    }

    @Nested
    @DisplayName("Path Validation Tests")
    class PathValidationTests {

        /**
         * UT-MOVE-06: Bewegung beliebig weit entlang eines Gangs
         * Verifies that staying in the same position is always valid
         */
        @Test
        @DisplayName("UT-MOVE-06: Path validation - same position returns true")
        void testSamePositionIsValid() {
            // GIVEN: Simple 3x3 board
            Board board = createSimple3x3Board();
            Coordinates pos = new Coordinates(0, 0);

            // WHEN: Checking path from position to itself
            boolean result = pathFindingService.isPathValid(board, pos, pos);

            // THEN: Path is valid
            assertTrue(result, "Path from position to itself should always be valid");
        }

        /**
         * UT-MOVE-06: Bewegung beliebig weit entlang eines Gangs
         * Verifies path finding along a straight horizontal corridor
         */
        @Test
        @DisplayName("UT-MOVE-06: Path validation - straight horizontal path")
        void testStraightHorizontalPath() {
            // GIVEN: Board with horizontal corridor (1 row × 7 columns)
            Board board = createHorizontalCorridorBoard();
            Coordinates start = new Coordinates(0, 0);  // row 0, column 0
            Coordinates end = new Coordinates(0, 6);    // row 0, column 6

            // WHEN: Checking path along corridor
            boolean result = pathFindingService.isPathValid(board, start, end);

            // THEN: Path is valid
            assertTrue(result, "Should find path along straight horizontal corridor");
        }

        /**
         * UT-MOVE-06: Bewegung beliebig weit entlang eines Gangs
         * Verifies that unreachable positions are correctly identified
         */
        @Test
        @DisplayName("UT-MOVE-06: Path validation - path to unreachable position")
        void testPathToUnreachablePosition() {
            // GIVEN: Board with blocked path
            Board board = createBlockedPathBoard();
            Coordinates start = new Coordinates(0, 0);
            Coordinates unreachable = new Coordinates(2, 2);

            // WHEN: Checking path to blocked position
            boolean result = pathFindingService.isPathValid(board, start, unreachable);

            // THEN: No path exists
            assertFalse(result, "Should not find path when target is unreachable");
        }

        /**
         * UT-MOVE-06: Bewegung beliebig weit entlang eines Gangs
         * Verifies null safety of path validation
         */
        @Test
        @DisplayName("UT-MOVE-06: Path validation - null parameters return false")
        void testNullParametersReturnFalse() {
            // GIVEN: Board and coordinates
            Board board = createSimple3x3Board();
            Coordinates valid = new Coordinates(0, 0);

            // WHEN & THEN: Testing null safety
            assertAll(
                    () -> assertFalse(pathFindingService.isPathValid(null, valid, valid)),
                    () -> assertFalse(pathFindingService.isPathValid(board, null, valid)),
                    () -> assertFalse(pathFindingService.isPathValid(board, valid, null)));
        }

        /**
         * UT-MOVE-06: Bewegung beliebig weit entlang eines Gangs
         * Verifies out of bounds positions are rejected
         */
        @Test
        @DisplayName("UT-MOVE-06: Path validation - out of bounds position")
        void testOutOfBoundsPosition() {
            // GIVEN: 3x3 board
            Board board = createSimple3x3Board();
            Coordinates valid = new Coordinates(0, 0);
            Coordinates outOfBounds = new Coordinates(10, 10);

            // WHEN: Checking path to out of bounds position
            boolean result = pathFindingService.isPathValid(board, valid, outOfBounds);

            // THEN: Path is invalid
            assertFalse(result, "Path to out of bounds position should be invalid");
        }
    }

    @Nested
    @DisplayName("Path Finding Tests")
    class PathFindingTests {

        /**
         * UT-MOVE-06: Bewegung beliebig weit entlang eines Gangs
         * Verifies that findPath returns correct sequence of coordinates
         */
        @Test
        @DisplayName("UT-MOVE-06: Find path - returns correct path sequence")
        void testFindPathReturnsCorrectSequence() {
            // GIVEN: Board with L-shaped path
            Board board = createLShapedPathBoard();
            Coordinates start = new Coordinates(0, 0);
            Coordinates end = new Coordinates(2, 2);

            // WHEN: Finding path
            List<Coordinates> path = pathFindingService.findPath(board, start, end);

            // THEN: Path is correct
            assertNotNull(path);
            assertFalse(path.isEmpty());
            assertEquals(start, path.get(0), "Path should start at start position");
            assertEquals(end, path.get(path.size() - 1), "Path should end at target position");
        }

        /**
         * UT-MOVE-06: Bewegung beliebig weit entlang eines Gangs
         * Verifies that finding path to same position returns single element
         */
        @Test
        @DisplayName("UT-MOVE-06: Find path - same position returns single element list")
        void testFindPathSamePositionReturnsSingleElement() {
            // GIVEN: Board and position
            Board board = createSimple3x3Board();
            Coordinates pos = new Coordinates(1, 1);

            // WHEN: Finding path to same position
            List<Coordinates> path = pathFindingService.findPath(board, pos, pos);

            // THEN: Single element list returned
            assertEquals(1, path.size());
            assertEquals(pos, path.get(0));
        }

        /**
         * UT-MOVE-06: Bewegung beliebig weit entlang eines Gangs
         * Verifies that no path to blocked position returns empty list
         */
        @Test
        @DisplayName("UT-MOVE-06: Find path - no path returns empty list")
        void testFindPathNoPathReturnsEmptyList() {
            // GIVEN: Board with blocked target
            Board board = createBlockedPathBoard();
            Coordinates start = new Coordinates(0, 0);
            Coordinates blocked = new Coordinates(2, 2);

            // WHEN: Finding path to blocked position
            List<Coordinates> path = pathFindingService.findPath(board, start, blocked);

            // THEN: Empty list returned
            assertTrue(path.isEmpty(), "Should return empty list when no path exists");
        }

        /**
         * UT-MOVE-06: Bewegung beliebig weit entlang eines Gangs
         * Verifies null safety of findPath method
         */
        @Test
        @DisplayName("UT-MOVE-06: Find path - null parameters return empty list")
        void testFindPathNullParametersReturnEmptyList() {
            // GIVEN: Board and coordinates
            Board board = createSimple3x3Board();
            Coordinates valid = new Coordinates(0, 0);

            // WHEN & THEN: Testing null safety
            assertAll(
                    () -> assertTrue(pathFindingService.findPath(null, valid, valid).isEmpty()),
                    () -> assertTrue(pathFindingService.findPath(board, null, valid).isEmpty()),
                    () -> assertTrue(pathFindingService.findPath(board, valid, null).isEmpty()));
        }
    }

    @Nested
    @DisplayName("Complex Path Scenarios")
    class ComplexPathScenarios {

        /**
         * UT-MOVE-06: Bewegung beliebig weit entlang eines Gangs
         * Verifies movement is possible along arbitrarily long paths
         */
        @Test
        @DisplayName("UT-MOVE-06: Movement along arbitrary long path")
        void testMovementAlongLongPath() {
            // GIVEN: Board with long winding path
            Board board = createLongWindingPathBoard();
            Coordinates start = new Coordinates(0, 0);
            Coordinates farEnd = new Coordinates(6, 6);

            // WHEN: Finding path
            boolean pathExists = pathFindingService.isPathValid(board, start, farEnd);

            // THEN: Path can be found even if long
            assertTrue(pathExists, "Should find path regardless of distance");
        }

        /**
         * UT-MOVE-06: Bewegung beliebig weit entlang eines Gangs
         * Verifies path finding works when multiple valid paths exist
         */
        @Test
        @DisplayName("UT-MOVE-06: Multiple possible paths chooses one")
        void testMultiplePathsChoosesOne() {
            // GIVEN: Board with multiple paths to target
            Board board = createMultiplePathsBoard();
            Coordinates start = new Coordinates(0, 0);
            Coordinates target = new Coordinates(2, 2);

            // WHEN: Finding path
            List<Coordinates> path = pathFindingService.findPath(board, start, target);

            // THEN: A valid path is returned
            assertFalse(path.isEmpty());
            assertEquals(start, path.get(0));
            assertEquals(target, path.get(path.size() - 1));
        }
    }

    // ========== Helper Methods ==========

    /**
     * Creates a simple 3x3 board with all tiles connected
     */
    private Board createSimple3x3Board() {
        Tile[][] tiles = new Tile[3][3];
        // Create X-shaped tiles (all directions open) for full connectivity
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                tiles[r][c] =
                        new Tile(
                                TileShape.T_SHAPE,
                                List.of(Direction.UP, Direction.DOWN, Direction.LEFT),
                                null,
                                null,
                                false);
            }
        }
        Tile spare =
                new Tile(
                        TileShape.I_SHAPE, List.of(Direction.LEFT, Direction.RIGHT), null, null, false);
        return new Board(tiles, spare);
    }

    /**
     * Creates a 7x1 board with horizontal corridor
     * Maps to UT-MOVE-06: Movement along entire corridor
     */
    private Board createHorizontalCorridorBoard() {
        Tile[][] tiles = new Tile[1][7];
        for (int c = 0; c < 7; c++) {
            tiles[0][c] =
                    new Tile(
                            TileShape.I_SHAPE,
                            List.of(Direction.LEFT, Direction.RIGHT),
                            null,
                            null,
                            false);
        }
        Tile spare =
                new Tile(
                        TileShape.I_SHAPE, List.of(Direction.LEFT, Direction.RIGHT), null, null, false);
        return new Board(tiles, spare);
    }

    /**
     * Creates a board where center tile is isolated (no entrances)
     */
    private Board createBlockedPathBoard() {
        Tile[][] tiles = new Tile[3][3];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (r == 1 && c == 1) {
                    // Center tile with mismatched entrances - unreachable from edges
                    tiles[r][c] = new Tile(TileShape.L_SHAPE, List.of(Direction.UP, Direction.RIGHT), null, null, false);
                } else {
                    tiles[r][c] =
                            new Tile(
                                    TileShape.T_SHAPE,
                                    List.of(Direction.UP, Direction.DOWN, Direction.LEFT),
                                    null,
                                    null,
                                    false);
                }
            }
        }
        Tile spare =
                new Tile(
                        TileShape.I_SHAPE, List.of(Direction.LEFT, Direction.RIGHT), null, null, false);
        return new Board(tiles, spare);
    }

    /**
     * Creates an L-shaped path: start(0,0) -> (1,0) -> (1,1) -> (1,2) -> (2,2)
     */
    private Board createLShapedPathBoard() {
        Tile[][] tiles = new Tile[3][3];

        // Row 0: (0,0) connects right+down, (1,0) connects left+down, (2,0) isolated
        tiles[0][0] =
                new Tile(TileShape.L_SHAPE, List.of(Direction.RIGHT, Direction.DOWN), null, null, false);
        tiles[0][1] =
                new Tile(
                        TileShape.L_SHAPE, List.of(Direction.LEFT, Direction.DOWN), null, null, false);
        tiles[0][2] = new Tile(TileShape.L_SHAPE, List.of(Direction.DOWN, Direction.LEFT), null, null, false);

        // Row 1: (0,1) isolated, (1,1) connects up+down, (2,1) isolated
        tiles[1][0] = new Tile(TileShape.L_SHAPE, List.of(Direction.UP, Direction.RIGHT), null, null, false);
        tiles[1][1] =
                new Tile(TileShape.I_SHAPE, List.of(Direction.UP, Direction.DOWN), null, null, false);
        tiles[1][2] = new Tile(TileShape.L_SHAPE, List.of(Direction.DOWN, Direction.LEFT), null, null, false);

        // Row 2: (0,2) isolated, (1,2) connects up+right, (2,2) connects left
        tiles[2][0] = new Tile(TileShape.L_SHAPE, List.of(Direction.UP, Direction.RIGHT), null, null, false);
        tiles[2][1] =
                new Tile(
                        TileShape.L_SHAPE,
                        List.of(Direction.UP, Direction.RIGHT),
                        null,
                        null,
                        false);
        tiles[2][2] =
                new Tile(TileShape.L_SHAPE, List.of(Direction.LEFT, Direction.UP), null, null, false);

        Tile spare =
                new Tile(
                        TileShape.I_SHAPE, List.of(Direction.LEFT, Direction.RIGHT), null, null, false);
        return new Board(tiles, spare);
    }

    /**
     * Creates a large 7x7 board with a winding path
     * Creates a snake-like path from top-left to bottom-right
     */
    private Board createLongWindingPathBoard() {
        Tile[][] tiles = new Tile[7][7];

        // Create a snake pattern: go right across row 0, down at end, left across row 1, down, etc.
        for (int r = 0; r < 7; r++) {
            for (int c = 0; c < 7; c++) {
                List<Direction> entrances;
                boolean isLastRow = (r == 6);

                if (r % 2 == 0) {
                    // Even rows: move right across
                    if (c == 0) {
                        // Start or down from above
                        if (r == 0) {
                            entrances = List.of(Direction.RIGHT, Direction.DOWN);
                        } else if (isLastRow) {
                            entrances = List.of(Direction.UP, Direction.RIGHT);
                        } else {
                            entrances = List.of(Direction.UP, Direction.RIGHT, Direction.DOWN);
                        }
                    } else if (c == 6) {
                        // Turn down at end
                        if (isLastRow) {
                            entrances = List.of(Direction.LEFT, Direction.UP);
                        } else {
                            entrances = List.of(Direction.LEFT, Direction.DOWN);
                        }
                    } else {
                        // Continue right
                        if (isLastRow) {
                            entrances = List.of(Direction.UP, Direction.LEFT, Direction.RIGHT);
                        } else {
                            entrances = List.of(Direction.LEFT, Direction.RIGHT, Direction.DOWN);
                        }
                    }
                } else {
                    // Odd rows: move left across
                    if (c == 0) {
                        // Turn right at end
                        entrances = List.of(Direction.UP, Direction.RIGHT, Direction.DOWN);
                    } else if (c == 6) {
                        // Coming from above
                        entrances = List.of(Direction.UP, Direction.LEFT);
                    } else {
                        // Continue left
                        entrances = List.of(Direction.UP, Direction.LEFT, Direction.RIGHT);
                    }
                }

                // Determine shape based on number of entrances
                TileShape shape;
                if (entrances.size() == 2) {
                    shape = TileShape.L_SHAPE;
                } else {
                    shape = TileShape.T_SHAPE;
                }

                tiles[r][c] = new Tile(shape, entrances, null, null, false);
            }
        }

        Tile spare = new Tile(TileShape.I_SHAPE, List.of(Direction.LEFT, Direction.RIGHT), null, null, false);
        return new Board(tiles, spare);
    }

    /**
     * Creates a board with multiple valid paths between start and end
     */
    private Board createMultiplePathsBoard() {
        Tile[][] tiles = new Tile[3][3];
        // Create grid with good connectivity using mix of T-shapes
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                // Use different T-shape orientations for better connectivity
                if (c == 2) {
                    // Right column: T-shape without RIGHT (LEFT, UP, DOWN)
                    tiles[r][c] = new Tile(
                            TileShape.T_SHAPE,
                            List.of(Direction.UP, Direction.LEFT, Direction.DOWN),
                            null,
                            null,
                            false);
                } else if (r == 2) {
                    // Bottom row: T-shape without DOWN (UP, LEFT, RIGHT)
                    tiles[r][c] = new Tile(
                            TileShape.T_SHAPE,
                            List.of(Direction.UP, Direction.LEFT, Direction.RIGHT),
                            null,
                            null,
                            false);
                } else {
                    // Other tiles: T-shape without UP (LEFT, DOWN, RIGHT)
                    tiles[r][c] = new Tile(
                            TileShape.T_SHAPE,
                            List.of(Direction.LEFT, Direction.DOWN, Direction.RIGHT),
                            null,
                            null,
                            false);
                }
            }
        }
        Tile spare = new Tile(TileShape.I_SHAPE, List.of(Direction.LEFT, Direction.RIGHT), null, null, false);
        return new Board(tiles, spare);
    }
}
