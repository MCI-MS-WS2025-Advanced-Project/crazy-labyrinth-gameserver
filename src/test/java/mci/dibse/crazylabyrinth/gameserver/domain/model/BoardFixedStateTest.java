package mci.dibse.crazylabyrinth.gameserver.domain.model;

import mci.dibse.crazylabyrinth.gameserver.TestDataBuilder;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.TileShape;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for verifying that isFixed state is correctly updated after board shifts,
 * particularly after PUSH_FIXED bonus operations.
 */
@DisplayName("Board Fixed State Update Tests")
class BoardFixedStateTest {

    private Board board;

    @BeforeEach
    void setUp() {
        // Create a 5x5 board with standard fixed positions at even coordinates
        Tile[][] tiles = new Tile[5][5];
        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 5; c++) {
                boolean isFixed = (r % 2 == 0 && c % 2 == 0);
                tiles[r][c] = TestDataBuilder.createTile(TileShape.L_SHAPE, isFixed);
            }
        }
        Tile spareTile = TestDataBuilder.createTile(TileShape.I_SHAPE, false);
        board = new Board(tiles, spareTile);
    }

    @Nested
    @DisplayName("Fixed State Updates After ShiftForce")
    class FixedStateUpdateTests {

        @Test
        @DisplayName("Tiles in fixed positions should have isFixed=true after horizontal shiftForce")
        void testFixedStateAfterHorizontalShiftForce() {
            // GIVEN: Row 2 is a fixed row (even index)
            // Store initial tile at (2,2) which is a fixed position
            Tile originalTileAt22 = board.getTileAt(new Coordinates(2, 2));
            assertTrue(originalTileAt22.isFixed(), "Tile at (2,2) should initially be fixed");

            // WHEN: Shift row 2 to the right using shiftForce
            board.shiftForce(2, Direction.RIGHT);

            // THEN: All tiles at fixed positions should have isFixed=true
            for (int c = 0; c < 5; c++) {
                Tile tile = board.getTileAt(new Coordinates(2, c));
                boolean shouldBeFixed = (c % 2 == 0); // Column must also be even
                assertEquals(shouldBeFixed, tile.isFixed(),
                    String.format("Tile at (2,%d) should have isFixed=%b", c, shouldBeFixed));
            }
        }

        @Test
        @DisplayName("Tiles in fixed positions should have isFixed=true after vertical shiftForce")
        void testFixedStateAfterVerticalShiftForce() {
            // GIVEN: Column 2 includes fixed positions at even rows
            Tile originalTileAt22 = board.getTileAt(new Coordinates(2, 2));
            assertTrue(originalTileAt22.isFixed(), "Tile at (2,2) should initially be fixed");

            // WHEN: Shift column 2 down using shiftForce
            board.shiftForce(2, Direction.DOWN);

            // THEN: All tiles at fixed positions should have isFixed=true
            for (int r = 0; r < 5; r++) {
                Tile tile = board.getTileAt(new Coordinates(r, 2));
                boolean shouldBeFixed = (r % 2 == 0); // Row must also be even
                assertEquals(shouldBeFixed, tile.isFixed(),
                    String.format("Tile at (%d,2) should have isFixed=%b", r, shouldBeFixed));
            }
        }

        @Test
        @DisplayName("Spare tile inserted into fixed position should become fixed")
        void testSpareTileBecomesFixedWhenInsertedIntoFixedPosition() {
            // GIVEN: Spare tile is not fixed
            Tile originalSpare = board.getSpareTile();
            assertFalse(originalSpare.isFixed(), "Spare tile should not be fixed initially");

            // WHEN: Shift row 2 right, spare tile enters at (2,0) which is a fixed position
            board.shiftForce(2, Direction.RIGHT);

            // THEN: The tile now at (2,0) should be fixed
            Tile tileAt20 = board.getTileAt(new Coordinates(2, 0));
            assertTrue(tileAt20.isFixed(), "Tile inserted at fixed position (2,0) should be fixed");
        }

        @Test
        @DisplayName("Fixed tile moved to non-fixed position should become non-fixed")
        void testFixedTileBecamesNonFixedWhenMovedToNonFixedPosition() {
            // GIVEN: Tile at (2,2) is fixed
            Tile originalTileAt22 = board.getTileAt(new Coordinates(2, 2));
            assertTrue(originalTileAt22.isFixed(), "Tile at (2,2) should be fixed");

            // WHEN: Shift row 2 right, tile at (2,2) moves to (2,3) which is non-fixed
            board.shiftForce(2, Direction.RIGHT);

            // THEN: The tile now at (2,3) should not be fixed
            Tile tileAt23 = board.getTileAt(new Coordinates(2, 3));
            assertFalse(tileAt23.isFixed(), "Tile at non-fixed position (2,3) should not be fixed");
        }

        @Test
        @DisplayName("All fixed positions should have fixed tiles after multiple shifts")
        void testAllFixedPositionsHaveFixedTilesAfterMultipleShifts() {
            // WHEN: Perform multiple forced shifts
            board.shiftForce(2, Direction.RIGHT);
            board.shiftForce(2, Direction.DOWN);
            board.shiftForce(1, Direction.LEFT);

            // THEN: All tiles at fixed positions should be fixed
            for (int r = 0; r < 5; r++) {
                for (int c = 0; c < 5; c++) {
                    Tile tile = board.getTileAt(new Coordinates(r, c));
                    boolean shouldBeFixed = (r % 2 == 0 && c % 2 == 0);
                    assertEquals(shouldBeFixed, tile.isFixed(),
                        String.format("Tile at (%d,%d) should have isFixed=%b", r, c, shouldBeFixed));
                }
            }
        }

        @Test
        @DisplayName("Normal shift should not affect fixed states")
        void testNormalShiftDoesNotAffectFixedStates() {
            // GIVEN: Odd row/column that can be shifted normally
            // WHEN: Shift row 1 (odd, movable) to the right
            board.shift(1, Direction.RIGHT);

            // THEN: All tiles should maintain their expected fixed state based on position
            for (int r = 0; r < 5; r++) {
                for (int c = 0; c < 5; c++) {
                    Tile tile = board.getTileAt(new Coordinates(r, c));
                    boolean shouldBeFixed = (r % 2 == 0 && c % 2 == 0);
                    assertEquals(shouldBeFixed, tile.isFixed(),
                        String.format("After normal shift, tile at (%d,%d) should have isFixed=%b", r, c, shouldBeFixed));
                }
            }
        }
    }

    @Nested
    @DisplayName("Tile Properties Preservation Tests")
    class TilePropertiesPreservationTests {

        @Test
        @DisplayName("Tile properties other than isFixed should be preserved after shiftForce")
        void testTilePropertiesPreservedAfterShiftForce() {
            // GIVEN: A tile with specific properties at a fixed position
            Treasure treasure = new Treasure(1, "Diamond");
            Tile tileWithTreasure = new Tile(TileShape.T_SHAPE,
                java.util.List.of(Direction.UP, Direction.LEFT, Direction.RIGHT),
                treasure, null, true);
            board.getTiles()[2][2] = tileWithTreasure;

            // WHEN: Shift the row, moving the tile to (2,3) - a non-fixed position
            board.shiftForce(2, Direction.RIGHT);

            // THEN: The tile should maintain all properties except isFixed
            Tile movedTile = board.getTileAt(new Coordinates(2, 3));
            assertEquals(TileShape.T_SHAPE, movedTile.getShape(), "Shape should be preserved");
            assertEquals(treasure, movedTile.getTreasure(), "Treasure should be preserved");
            assertEquals(3, movedTile.getEntrances().size(), "Entrances should be preserved");
            assertFalse(movedTile.isFixed(), "Tile should not be fixed at non-fixed position");
        }
    }
}
