package mci.dibse.crazylabyrinth.gameserver.domain.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.TileShape;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for Board
 * Maps to test cases: UT-MOVE-04, UT-MOVE-05
 * Requirements: S4.4.4, S7.2.1
 */
@DisplayName("Board Tests")
class BoardTest {

    private Board board;
    private Tile spareTile;

    @BeforeEach
    void setUp() {
        board = create5x5Board();
        spareTile = board.getSpareTile();
    }

    @Nested
    @DisplayName("Board Shift Validation Tests")
    class BoardShiftValidationTests {

        @Test
        @DisplayName("UT-MOVE-04: Fixed rows/columns cannot be shifted without bonus")
        void testFixedRowsCannotBeShifted() {
            // GIVEN: 5x5 board with fixed rows at even indices (0, 2, 4)
            // WHEN & THEN: Attempting to shift fixed row 0 throws exception
            assertThrows(
                    GameException.InvalidPushException.class,
                    () -> board.shift(0, Direction.LEFT, List.of(Direction.LEFT, Direction.RIGHT)));

            // WHEN & THEN: Attempting to shift fixed row 2 throws exception
            assertThrows(
                    GameException.InvalidPushException.class,
                    () -> board.shift(2, Direction.RIGHT, List.of(Direction.LEFT, Direction.RIGHT)));

            // WHEN & THEN: Attempting to shift fixed row 4 throws exception
            assertThrows(
                    GameException.InvalidPushException.class,
                    () -> board.shift(4, Direction.LEFT, List.of(Direction.LEFT, Direction.RIGHT)));
        }

        @Test
        @DisplayName("UT-MOVE-04: Fixed columns cannot be shifted without bonus")
        void testFixedColumnsCannotBeShifted() {
            // GIVEN: 5x5 board with fixed columns at even indices (0, 2, 4)
            // WHEN & THEN: Attempting to shift fixed column 0 throws exception
            assertThrows(
                    GameException.InvalidPushException.class,
                    () -> board.shift(0, Direction.UP, List.of(Direction.UP, Direction.DOWN)));

            // WHEN & THEN: Attempting to shift fixed column 2 throws exception
            assertThrows(
                    GameException.InvalidPushException.class,
                    () -> board.shift(2, Direction.DOWN, List.of(Direction.UP, Direction.DOWN)));

            // WHEN & THEN: Attempting to shift fixed column 4 throws exception
            assertThrows(
                    GameException.InvalidPushException.class,
                    () -> board.shift(4, Direction.UP, List.of(Direction.UP, Direction.DOWN)));
        }

        @Test
        @DisplayName("Movable rows can be shifted (odd indices)")
        void testMovableRowsCanBeShifted() {
            // GIVEN: 5x5 board
            // WHEN: Shifting movable row 1 to the right
            assertDoesNotThrow(
                    () -> board.shift(1, Direction.RIGHT, List.of(Direction.LEFT, Direction.RIGHT)));

            // WHEN: Shifting movable row 3 to the left
            Board board2 = create5x5Board();
            assertDoesNotThrow(
                    () -> board2.shift(3, Direction.LEFT, List.of(Direction.LEFT, Direction.RIGHT)));
        }

        @Test
        @DisplayName("Movable columns can be shifted (odd indices)")
        void testMovableColumnsCanBeShifted() {
            // GIVEN: 5x5 board
            // WHEN: Shifting movable column 1 upward
            assertDoesNotThrow(
                    () -> board.shift(1, Direction.UP, List.of(Direction.UP, Direction.DOWN)));

            // WHEN: Shifting movable column 3 downward
            Board board2 = create5x5Board();
            assertDoesNotThrow(
                    () -> board2.shift(3, Direction.DOWN, List.of(Direction.UP, Direction.DOWN)));
        }

        @Test
        @DisplayName("Cannot reverse previous shift immediately")
        void testCannotReverseImmediatelyAfterShift() {
            // GIVEN: Board after shifting row 1 to the right
            board.shift(1, Direction.RIGHT, List.of(Direction.LEFT, Direction.RIGHT));

            // WHEN & THEN: Attempting to reverse by shifting row 1 to the left throws exception
            assertThrows(
                    GameException.InvalidPushException.class,
                    () -> board.shift(1, Direction.LEFT, List.of(Direction.LEFT, Direction.RIGHT)),
                    "Should not allow immediate reversal of previous shift");
        }

        @Test
        @DisplayName("Can shift different row/column after previous shift")
        void testCanShiftDifferentRowAfterShift() {
            // GIVEN: Board after shifting row 1
            board.shift(1, Direction.RIGHT, List.of(Direction.LEFT, Direction.RIGHT));

            // WHEN: Shifting different row 3
            assertDoesNotThrow(
                    () -> board.shift(3, Direction.LEFT, List.of(Direction.LEFT, Direction.RIGHT)),
                    "Should allow shifting a different row");
        }

        @Test
        @DisplayName("Out of bounds index throws exception")
        void testOutOfBoundsIndexThrowsException() {
            // GIVEN: 5x5 board (valid indices: 0-4)
            // WHEN & THEN: Attempting to shift row index 5 throws exception
            assertThrows(
                    GameException.InvalidPushException.class,
                    () -> board.shift(5, Direction.LEFT, List.of(Direction.LEFT, Direction.RIGHT)));

            // WHEN & THEN: Attempting to shift negative index throws exception
            assertThrows(
                    GameException.InvalidPushException.class,
                    () -> board.shift(-1, Direction.RIGHT, List.of(Direction.LEFT, Direction.RIGHT)));
        }
    }

    @Nested
    @DisplayName("Board Shift Force Tests (Bonus)")
    class BoardShiftForceTests {

        @Test
        @DisplayName("UT-MOVE-05: Fixed rows CAN be shifted with force (bonus)")
        void testFixedRowsCanBeShiftedWithForce() {
            // GIVEN: 5x5 board with fixed rows at even indices
            // WHEN: Using shiftForce on row 2 (normally fixed)
            assertDoesNotThrow(
                    () -> board.shiftForce(2, Direction.LEFT, List.of(Direction.LEFT, Direction.RIGHT)),
                    "shiftForce should allow pushing fixed rows");
        }

        @Test
        @DisplayName("UT-MOVE-05: Fixed columns CAN be shifted with force (bonus)")
        void testFixedColumnsCanBeShiftedWithForce() {
            // GIVEN: 5x5 board with fixed columns at even indices
            // WHEN: Using shiftForce on column 2 (normally fixed)
            assertDoesNotThrow(
                    () -> board.shiftForce(2, Direction.UP, List.of(Direction.UP, Direction.DOWN)),
                    "shiftForce should allow pushing fixed columns");
        }

        @Test
        @DisplayName("UT-MOVE-05: Edge rows CANNOT be shifted even with force (home positions)")
        void testEdgeRowsCannotBeShiftedEvenWithForce() {
            // GIVEN: 5x5 board where rows 0 and 4 contain home positions
            // WHEN & THEN: Attempting to shift row 0 with force throws exception
            assertThrows(
                    GameException.InvalidPushException.class,
                    () -> board.shiftForce(0, Direction.LEFT, List.of(Direction.LEFT, Direction.RIGHT)),
                    "Should not allow shifting edge row 0 (contains home position)");

            // WHEN & THEN: Attempting to shift row 4 with force throws exception
            assertThrows(
                    GameException.InvalidPushException.class,
                    () -> board.shiftForce(4, Direction.RIGHT, List.of(Direction.LEFT, Direction.RIGHT)),
                    "Should not allow shifting edge row 4 (contains home position)");
        }

        @Test
        @DisplayName("UT-MOVE-05: Edge columns CANNOT be shifted even with force (home positions)")
        void testEdgeColumnsCannotBeShiftedEvenWithForce() {
            // GIVEN: 5x5 board where columns 0 and 4 contain home positions
            // WHEN & THEN: Attempting to shift column 0 with force throws exception
            assertThrows(
                    GameException.InvalidPushException.class,
                    () -> board.shiftForce(0, Direction.UP, List.of(Direction.UP, Direction.DOWN)),
                    "Should not allow shifting edge column 0 (contains home position)");

            // WHEN & THEN: Attempting to shift column 4 with force throws exception
            assertThrows(
                    GameException.InvalidPushException.class,
                    () -> board.shiftForce(4, Direction.DOWN, List.of(Direction.UP, Direction.DOWN)),
                    "Should not allow shifting edge column 4 (contains home position)");
        }

        @Test
        @DisplayName("Interior fixed rows can be shifted with force")
        void testInteriorFixedRowsCanBeShiftedWithForce() {
            // GIVEN: 5x5 board
            // WHEN: Shifting interior fixed row 2 with force
            assertDoesNotThrow(
                    () -> board.shiftForce(2, Direction.LEFT, List.of(Direction.LEFT, Direction.RIGHT)));
        }
    }

    @Nested
    @DisplayName("Board Shift Mechanics Tests")
    class BoardShiftMechanicsTests {

        @Test
        @DisplayName("Shift right moves tiles correctly and returns overflow")
        void testShiftRightMovesTilesCorrectly() {
            // GIVEN: 5x5 board, row 1
            Tile originalLeftmost = board.getTileAt(new Coordinates(0, 1));
            Tile originalRightmost = board.getTileAt(new Coordinates(4, 1));

            // WHEN: Shifting row 1 to the right
            Tile overflow = board.shift(1, Direction.RIGHT, List.of(Direction.LEFT, Direction.RIGHT));

            // THEN: Rightmost tile overflows
            assertEquals(originalRightmost, overflow);

            // THEN: Spare tile is now at leftmost position
            assertNotEquals(originalLeftmost, board.getTileAt(new Coordinates(0, 1)));
        }

        @Test
        @DisplayName("Shift left moves tiles correctly and returns overflow")
        void testShiftLeftMovesTilesCorrectly() {
            // GIVEN: 5x5 board, row 1
            Tile originalLeftmost = board.getTileAt(new Coordinates(0, 1));
            Tile originalRightmost = board.getTileAt(new Coordinates(4, 1));

            // WHEN: Shifting row 1 to the left
            Tile overflow = board.shift(1, Direction.LEFT, List.of(Direction.LEFT, Direction.RIGHT));

            // THEN: Leftmost tile overflows
            assertEquals(originalLeftmost, overflow);

            // THEN: Spare tile is now at rightmost position
            assertNotEquals(originalRightmost, board.getTileAt(new Coordinates(4, 1)));
        }

        @Test
        @DisplayName("Shift down moves tiles correctly and returns overflow")
        void testShiftDownMovesTilesCorrectly() {
            // GIVEN: 5x5 board, column 1
            Tile originalTop = board.getTileAt(new Coordinates(1, 0));
            Tile originalBottom = board.getTileAt(new Coordinates(1, 4));

            // WHEN: Shifting column 1 downward
            Tile overflow = board.shift(1, Direction.DOWN, List.of(Direction.UP, Direction.DOWN));

            // THEN: Bottom tile overflows
            assertEquals(originalBottom, overflow);

            // THEN: Spare tile is now at top position
            assertNotEquals(originalTop, board.getTileAt(new Coordinates(1, 0)));
        }

        @Test
        @DisplayName("Shift up moves tiles correctly and returns overflow")
        void testShiftUpMovesTilesCorrectly() {
            // GIVEN: 5x5 board, column 1
            Tile originalTop = board.getTileAt(new Coordinates(1, 0));
            Tile originalBottom = board.getTileAt(new Coordinates(1, 4));

            // WHEN: Shifting column 1 upward
            Tile overflow = board.shift(1, Direction.UP, List.of(Direction.UP, Direction.DOWN));

            // THEN: Top tile overflows
            assertEquals(originalTop, overflow);

            // THEN: Spare tile is now at bottom position
            assertNotEquals(originalBottom, board.getTileAt(new Coordinates(1, 4)));
        }

        @Test
        @DisplayName("Shift updates last push action info")
        void testShiftUpdatesLastPushActionInfo() {
            // GIVEN: New board with no previous pushes
            assertNull(board.getLastPush());

            // WHEN: Performing a shift
            board.shift(1, Direction.RIGHT, List.of(Direction.LEFT, Direction.RIGHT));

            // THEN: Last push is recorded
            assertNotNull(board.getLastPush());
            assertTrue(board.getLastPush().isReverseOf(1, Direction.LEFT));
        }

        @Test
        @DisplayName("Spare tile is updated after shift")
        void testSpareTileIsUpdatedAfterShift() {
            // GIVEN: Initial spare tile
            Tile originalSpare = board.getSpareTile();

            // WHEN: Performing shift
            Tile overflow = board.shift(1, Direction.RIGHT, List.of(Direction.LEFT, Direction.RIGHT));

            // THEN: New spare is the overflow tile
            assertEquals(overflow, board.getSpareTile());
            assertNotEquals(originalSpare, board.getSpareTile());
        }
    }

    @Nested
    @DisplayName("Board Query Tests")
    class BoardQueryTests {

        @Test
        @DisplayName("getTileAt returns correct tile")
        void testGetTileAtReturnsCorrectTile() {
            // GIVEN: 5x5 board
            Coordinates coords = new Coordinates(2, 2);

            // WHEN: Getting tile at coordinates
            Tile tile = board.getTileAt(coords);

            // THEN: Tile is returned
            assertNotNull(tile);
        }

        @Test
        @DisplayName("getTileAt throws exception for out of bounds")
        void testGetTileAtThrowsExceptionForOutOfBounds() {
            // GIVEN: 5x5 board (valid coords: 0-4)
            Coordinates outOfBounds = new Coordinates(10, 10);

            // WHEN & THEN: Getting tile at invalid coordinates throws exception
            assertThrows(
                    IndexOutOfBoundsException.class,
                    () -> board.getTileAt(outOfBounds));
        }

        @Test
        @DisplayName("canShift correctly identifies movable rows/columns")
        void testCanShiftCorrectlyIdentifiesMovable() {
            // GIVEN: 5x5 board
            // WHEN & THEN: Checking if rows/columns can be shifted
            assertAll(
                    // Odd rows are movable
                    () -> assertTrue(board.canShift(1, Direction.LEFT)),
                    () -> assertTrue(board.canShift(3, Direction.RIGHT)),
                    // Even rows are fixed
                    () -> assertFalse(board.canShift(0, Direction.LEFT)),
                    () -> assertFalse(board.canShift(2, Direction.RIGHT)),
                    () -> assertFalse(board.canShift(4, Direction.LEFT)),
                    // Odd columns are movable
                    () -> assertTrue(board.canShift(1, Direction.UP)),
                    () -> assertTrue(board.canShift(3, Direction.DOWN)),
                    // Even columns are fixed
                    () -> assertFalse(board.canShift(0, Direction.UP)),
                    () -> assertFalse(board.canShift(2, Direction.DOWN)),
                    () -> assertFalse(board.canShift(4, Direction.UP)));
        }

        @Test
        @DisplayName("Board dimensions are correct")
        void testBoardDimensions() {
            // GIVEN: 5x5 board
            // WHEN & THEN: Checking dimensions
            assertEquals(5, board.getRows());
            assertEquals(5, board.getCols());
        }

        @Test
        @DisplayName("Spare tile is accessible")
        void testSpareTileIsAccessible() {
            // GIVEN: Board with spare tile
            // WHEN: Getting spare tile
            Tile spare = board.getSpareTile();

            // THEN: Spare tile is not null
            assertNotNull(spare);
        }
    }

    // ========== Helper Methods ==========

    /**
     * Creates a standard 5x5 test board with I-shaped tiles
     */
    private Board create5x5Board() {
        Tile[][] tiles = new Tile[5][5];

        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 5; c++) {
                boolean isFixed = (r % 2 == 0 && c % 2 == 0);
                tiles[r][c] =
                        new Tile(
                                TileShape.I_SHAPE,
                                List.of(Direction.LEFT, Direction.RIGHT),
                                null,
                                null,
                                isFixed);
            }
        }

        Tile spare =
                new Tile(
                        TileShape.I_SHAPE, List.of(Direction.LEFT, Direction.RIGHT), null, null, false);
        return new Board(tiles, spare);
    }
}
