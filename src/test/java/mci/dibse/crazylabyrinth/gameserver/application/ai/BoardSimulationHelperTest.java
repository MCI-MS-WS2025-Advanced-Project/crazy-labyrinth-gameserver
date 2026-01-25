package mci.dibse.crazylabyrinth.gameserver.application.ai;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Board;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.PushActionInfo;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

class BoardSimulationHelperTest {

    private final BoardSimulationHelper helper = new BoardSimulationHelper();

    @Nested
    @DisplayName("Position After Push (calculatePositionAfterPush)")
    class PositionAfterPush {

        /**
         * UT-AISERVER-14: Push affects only the matching axis (row/col)
         * Verifies that a push only shifts coordinates located on the pushed row/column; other coordinates remain unchanged.
         */
        @Test
        @DisplayName("UT-AISERVER-14: Push affects only matching row/col")
        void testPushAffectsOnlyMatchingAxis() {
            // GIVEN
            int rows = 7, cols = 7;
            Coordinates pos = new Coordinates(2, 3);

            // WHEN
            Coordinates afterRightOtherRow = helper.calculatePositionAfterPush(pos, 1, Direction.RIGHT, rows, cols);
            Coordinates afterLeftOtherRow  = helper.calculatePositionAfterPush(pos, 1, Direction.LEFT, rows, cols);
            Coordinates afterUpOtherCol    = helper.calculatePositionAfterPush(pos, 1, Direction.UP, rows, cols);
            Coordinates afterDownOtherCol  = helper.calculatePositionAfterPush(pos, 1, Direction.DOWN, rows, cols);

            // THEN
            assertEquals(pos, afterRightOtherRow);
            assertEquals(pos, afterLeftOtherRow);
            assertEquals(pos, afterUpOtherCol);
            assertEquals(pos, afterDownOtherCol);
        }

        /**
         * UT-AISERVER-15: Right push shifts column with wrap-around
         * Verifies that a RIGHT push increments the column on the pushed row and wraps from last column to 0.
         */
        @Test
        @DisplayName("UT-AISERVER-15: RIGHT push shifts column and wraps")
        void testRightPushWrapAround() {
            // GIVEN
            int rows = 7, cols = 7;
            Coordinates atLastCol = new Coordinates(3, cols - 1);

            // WHEN
            Coordinates result = helper.calculatePositionAfterPush(atLastCol, 3, Direction.RIGHT, rows, cols);

            // THEN
            assertEquals(new Coordinates(3, 0), result);
        }

        /**
         * UT-AISERVER-16: Up push shifts row with wrap-around
         * Verifies that an UP push decrements the row on the pushed column and wraps from 0 to last row.
         */
        @Test
        @DisplayName("UT-AISERVER-16: UP push shifts row and wraps")
        void testUpPushWrapAround() {
            // GIVEN
            int rows = 7, cols = 7;
            Coordinates atTopRow = new Coordinates(0, 4);

            // WHEN
            Coordinates result = helper.calculatePositionAfterPush(atTopRow, 4, Direction.UP, rows, cols);

            // THEN
            assertEquals(new Coordinates(rows - 1, 4), result);
        }
    }

    @Nested
    @DisplayName("Entrance Rotation (calculateRotatedEntrances)")
    class EntranceRotation {

        /**
         * UT-AISERVER-17: Rotations=0 returns same entrance set
         * Verifies that zero rotations do not change the entrance directions.
         */
        @Test
        @DisplayName("UT-AISERVER-17: 0 rotations keeps entrances unchanged")
        void testZeroRotationsKeepsEntrances() {
            // GIVEN
            Set<Direction> original = Set.of(Direction.UP, Direction.LEFT);

            // WHEN
            List<Direction> rotated = helper.calculateRotatedEntrances(original, 0);

            // THEN
            assertEquals(2, rotated.size());
            assertTrue(rotated.contains(Direction.UP));
            assertTrue(rotated.contains(Direction.LEFT));
        }

        /**
         * UT-AISERVER-18: Single rotation applies clockwise mapping
         * Verifies that one rotation maps UP→RIGHT, RIGHT→DOWN, DOWN→LEFT, LEFT→UP.
         */
        @Test
        @DisplayName("UT-AISERVER-18: 1 rotation applies clockwise mapping")
        void testSingleRotationClockwise() {
            // GIVEN
            Set<Direction> original = Set.of(Direction.UP, Direction.RIGHT, Direction.DOWN, Direction.LEFT);

            // WHEN
            List<Direction> rotated = helper.calculateRotatedEntrances(original, 1);

            // THEN
            assertEquals(4, rotated.size());
            assertTrue(rotated.contains(Direction.RIGHT));
            assertTrue(rotated.contains(Direction.DOWN));
            assertTrue(rotated.contains(Direction.LEFT));
            assertTrue(rotated.contains(Direction.UP));
        }

        /**
         * UT-AISERVER-19: Four rotations return original entrances
         * Verifies that rotating a tile 4 times clockwise yields the original entrance directions.
         */
        @Test
        @DisplayName("UT-AISERVER-19: 4 rotations returns original entrances")
        void testFourRotationsReturnsOriginal() {
            // GIVEN
            Set<Direction> original = Set.of(Direction.UP, Direction.DOWN);

            // WHEN
            List<Direction> rotated = helper.calculateRotatedEntrances(original, 4);

            // THEN
            assertEquals(2, rotated.size());
            assertTrue(rotated.contains(Direction.UP));
            assertTrue(rotated.contains(Direction.DOWN));
        }
    }

    /**
     * UT-AISERVER-20: Left push shifts column with wrap-around
     * Verifies that a LEFT push decrements the column on the pushed row and wraps from 0 to last column.
     */
    @Test
    @DisplayName("UT-AISERVER-20: LEFT push shifts column and wraps")
    void testLeftPushWrapAround() {
        // GIVEN
        int rows = 7, cols = 7;
        Coordinates atFirstCol = new Coordinates(3, 0);

        // WHEN
        Coordinates result = helper.calculatePositionAfterPush(atFirstCol, 3, Direction.LEFT, rows, cols);

        // THEN
        assertEquals(new Coordinates(3, cols - 1), result);
    }

    @Nested
    @DisplayName("Board Queries (indices, pushed-out tile, reverse push)")
    class BoardQueries {

        /**
         * UT-AISERVER-21: getValidPushIndices returns odd indices
         * Verifies that valid push indices are 1,3,5,... up to size-1 (size = max(rows, cols)).
         */
        @Test
        @DisplayName("UT-AISERVER-21: getValidPushIndices returns odd indices")
        void testGetValidPushIndicesOddOnly() {
            // GIVEN
            Board board = mock(Board.class);
            when(board.getRows()).thenReturn(7);
            when(board.getCols()).thenReturn(7);

            // WHEN
            List<Integer> indices = helper.getValidPushIndices(board);

            // THEN
            assertEquals(List.of(1, 3, 5), indices);
        }

        /**
         * UT-AISERVER-22: getValidPushFixedIndices returns even indices in range
         * Verifies that push-fixed indices are 2,4,... up to size-2 (even, excluding borders).
         */
        @Test
        @DisplayName("UT-AISERVER-22: getValidPushFixedIndices returns even indices")
        void testGetValidPushFixedIndicesEvenRange() {
            // GIVEN
            Board board = mock(Board.class);
            when(board.getRows()).thenReturn(7);
            when(board.getCols()).thenReturn(7);

            // WHEN
            List<Integer> indices = helper.getValidPushFixedIndices(board);

            // THEN (size=7 -> i = 2, 4 because i < size - 1)
            assertEquals(List.of(2, 4), indices);
        }

        /**
         * UT-AISERVER-23: getTilePushedOut returns correct edge tile per direction
         * Verifies that the helper returns the far-end tile that would be pushed out for each push direction.
         */
        @Test
        @DisplayName("UT-AISERVER-23: getTilePushedOut returns correct tile per direction")
        void testGetTilePushedOutReturnsCorrectEdgeTile() {
            // GIVEN
            Board board = mock(Board.class);
            when(board.getRows()).thenReturn(7);
            when(board.getCols()).thenReturn(7);

            Tile[][] tiles = new Tile[7][7];

            Tile rightEdge = mock(Tile.class);
            Tile leftEdge = mock(Tile.class);
            Tile bottomEdge = mock(Tile.class);
            Tile topEdge = mock(Tile.class);

            tiles[3][6] = rightEdge;
            tiles[3][0] = leftEdge;
            tiles[6][4] = bottomEdge;
            tiles[0][4] = topEdge;

            when(board.getTiles()).thenReturn(tiles);

            // WHEN / THEN
            assertSame(rightEdge, helper.getTilePushedOut(board, 3, Direction.RIGHT));
            assertSame(leftEdge, helper.getTilePushedOut(board, 3, Direction.LEFT));
            assertSame(bottomEdge, helper.getTilePushedOut(board, 4, Direction.DOWN));
            assertSame(topEdge, helper.getTilePushedOut(board, 4, Direction.UP));
        }

        /**
         * UT-AISERVER-24: isReversePush returns false if there is no last push
         * Verifies that reverse-push detection is disabled for the first push of the game.
         */
        @Test
        @DisplayName("UT-AISERVER-24: isReversePush returns false if lastPush is null")
        void testIsReversePushNoLastPushFalse() {
            // GIVEN
            Board board = mock(Board.class);
            when(board.getLastPush()).thenReturn(null);

            // WHEN
            boolean reverse = helper.isReversePush(board, 1, Direction.LEFT);

            // THEN
            assertFalse(reverse);
        }

        /**
         * UT-AISERVER-25: isReversePush detects opposite direction on same index
         * Verifies that a push with same index and opposite direction of the last push is detected as reverse.
         */
        @Test
        @DisplayName("UT-AISERVER-25: isReversePush detects opposite direction on same index")
        void testIsReversePushOppositeDirectionSameIndex() {
            // GIVEN
            Board board = mock(Board.class);
            PushActionInfo lastPush = mock(PushActionInfo.class);

            when(lastPush.index()).thenReturn(3);
            when(lastPush.direction()).thenReturn(Direction.RIGHT);
            when(board.getLastPush()).thenReturn(lastPush);

            // WHEN
            boolean reverse = helper.isReversePush(board, 3, Direction.LEFT);

            // THEN
            assertTrue(reverse);
        }

        /**
         * UT-AISERVER-26: isReversePush returns false when index differs
         * Verifies that even if direction is opposite, a different index is not considered a reverse push.
         */
        @Test
        @DisplayName("UT-AISERVER-26: isReversePush is false for different index")
        void testIsReversePushDifferentIndexFalse() {
            // GIVEN
            Board board = mock(Board.class);
            PushActionInfo lastPush = mock(PushActionInfo.class);

            when(lastPush.index()).thenReturn(3);
            when(lastPush.direction()).thenReturn(Direction.UP);
            when(board.getLastPush()).thenReturn(lastPush);

            // WHEN
            boolean reverse = helper.isReversePush(board, 5, Direction.DOWN);

            // THEN
            assertFalse(reverse);
        }
    }

    @Nested
    @DisplayName("Distance Utility (manhattanDistance)")
    class DistanceUtility {

        /**
         * UT-AISERVER-27: Manhattan distance is |dr| + |dc|
         * Verifies correctness of Manhattan distance calculation for a simple coordinate pair.
         */
        @Test
        @DisplayName("UT-AISERVER-27: manhattanDistance computes |dr| + |dc|")
        void testManhattanDistance() {
            // GIVEN
            Coordinates a = new Coordinates(1, 1);
            Coordinates b = new Coordinates(4, 5);

            // WHEN
            int dist = helper.manhattanDistance(a, b);

            // THEN
            assertEquals(7, dist);
        }
    }
}
