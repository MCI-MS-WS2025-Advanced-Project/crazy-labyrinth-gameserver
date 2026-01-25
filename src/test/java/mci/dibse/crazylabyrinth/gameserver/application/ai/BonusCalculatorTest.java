package mci.dibse.crazylabyrinth.gameserver.application.ai;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.domain.model.Board;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

@ExtendWith(MockitoExtension.class)
class BonusCalculatorTest {

    @Mock private BoardSimulationHelper boardSimulationHelper;
    @Mock private MoveTargetHelper moveTargetHelper;

    @Mock private PathFindingService pathFindingService;

    @Mock private Game game;
    @Mock private Board board;
    @Mock private Player currentPlayer;

    private BonusCalculator bonusCalculator;

    @BeforeEach
    void setUp() {
        bonusCalculator = new BonusCalculator(boardSimulationHelper, moveTargetHelper);
        // Replace internally created PathFindingService with mock
        ReflectionTestUtils.setField(bonusCalculator, "pathFindingService", pathFindingService);
    }

    private static Coordinates c(int row, int col) {
        return new Coordinates(row, col);
    }

    @Nested
    @DisplayName("Bonus Target After Chosen Push (chooseBonusMoveTargetAfterChosenPush)")
    class BonusTargetAfterChosenPush {

        /**
         * UT-AISERVER-28: Returns null for empty/invalid inputs
         * Verifies that the method returns null when required inputs are missing (bonus list empty, entrances null, or positions null).
         */
        @Test
        @DisplayName("UT-AISERVER-28: Returns null for empty/invalid inputs")
        void testReturnsNullForInvalidInputs() {
            // GIVEN
            Coordinates aiAfterPush = c(1, 1);
            Coordinates goalAfterPush = c(5, 5);

            // WHEN / THEN
            assertNull(bonusCalculator.chooseBonusMoveTargetAfterChosenPush(
                    game, board, currentPlayer,
                    List.of(),
                    1, Direction.RIGHT, List.of(Direction.UP),
                    aiAfterPush, goalAfterPush
            ));

            assertNull(bonusCalculator.chooseBonusMoveTargetAfterChosenPush(
                    game, board, currentPlayer,
                    List.of(c(2, 2)),
                    1, Direction.RIGHT, null,
                    aiAfterPush, goalAfterPush
            ));

            assertNull(bonusCalculator.chooseBonusMoveTargetAfterChosenPush(
                    game, board, currentPlayer,
                    List.of(c(2, 2)),
                    1, Direction.RIGHT, List.of(Direction.UP),
                    null, goalAfterPush
            ));

            assertNull(bonusCalculator.chooseBonusMoveTargetAfterChosenPush(
                    game, board, currentPlayer,
                    List.of(c(2, 2)),
                    1, Direction.RIGHT, List.of(Direction.UP),
                    aiAfterPush, null
            ));
        }

        /**
         * UT-AISERVER-29: Chooses reachable on-the-way bonus after applying chosen push
         * Verifies that a reachable bonus that satisfies the detour heuristic (on-the-way) is selected as move target.
         */
        @Test
        @DisplayName("UT-AISERVER-29: Selects reachable on-the-way bonus after chosen push")
        void testSelectsReachableOnTheWayBonusAfterPush() {
            // GIVEN
            when(board.getRows()).thenReturn(7);
            when(board.getCols()).thenReturn(7);
            when(currentPlayer.getId()).thenReturn("AI-1");

            Coordinates aiAfterPush = c(1, 1);
            Coordinates goalAfterPush = c(1, 5);

            Coordinates bonusPrePush = c(1, 3);
            Coordinates bonusAfterPush = c(1, 4);

            // distNow = 4
            when(boardSimulationHelper.manhattanDistance(aiAfterPush, goalAfterPush)).thenReturn(4);
            // distFromBonus = 1  -> on-the-way
            when(boardSimulationHelper.manhattanDistance(bonusAfterPush, goalAfterPush)).thenReturn(1);

            when(boardSimulationHelper.calculatePositionAfterPush(
                    eq(bonusPrePush), eq(1), eq(Direction.RIGHT), eq(7), eq(7)
            )).thenReturn(bonusAfterPush);

            List<Direction> entrances = List.of(Direction.UP, Direction.RIGHT);
            List<Coordinates> pathToBonus = List.of(aiAfterPush, c(1, 2), c(1, 3), bonusAfterPush);

            when(pathFindingService.findPathAfterVirtualPush(
                    eq(board), eq(1), eq(Direction.RIGHT), eq(entrances), eq(aiAfterPush), eq(bonusAfterPush)
            )).thenReturn(pathToBonus);

            when(moveTargetHelper.isPositionOccupiedAfterPush(
                    eq(game), eq(bonusAfterPush), eq("AI-1"), eq(1), eq(Direction.RIGHT)
            )).thenReturn(false);

            // WHEN
            Coordinates result = bonusCalculator.chooseBonusMoveTargetAfterChosenPush(
                    game, board, currentPlayer,
                    List.of(bonusPrePush),
                    1, Direction.RIGHT, entrances,
                    aiAfterPush, goalAfterPush
            );

            // THEN
            assertEquals(bonusAfterPush, result, "Should pick the reachable on-the-way bonus after push");
        }

        /**
         * UT-AISERVER-30: Reachable bonus not on the way is ignored
         * Verifies that a bonus candidate is rejected if the detour heuristic fails
         * (i.e., the bonus is not considered "on the way" towards the primary goal).
         */
        @Test
        @DisplayName("UT-AISERVER-30: Reachable bonus not on way is ignored")
        void testReachableButNotOnWayIgnoredAfterPush() {
            // GIVEN
            Coordinates aiAfterPush = c(1, 1);
            Coordinates goalAfterPush = c(1, 5);

            Coordinates bonusPrePush = c(0, 0);
            Coordinates bonusAfterPush = c(0, 1);

            lenient().when(boardSimulationHelper.calculatePositionAfterPush(
                    eq(bonusPrePush),
                    anyInt(),
                    any(Direction.class),
                    anyInt(),
                    anyInt()
            )).thenReturn(bonusAfterPush);

            lenient().when(boardSimulationHelper.manhattanDistance(aiAfterPush, goalAfterPush)).thenReturn(4);
            lenient().when(boardSimulationHelper.manhattanDistance(bonusAfterPush, goalAfterPush)).thenReturn(10); // NOT on-way

            // WHEN
            Coordinates result = bonusCalculator.chooseBonusMoveTargetAfterChosenPush(
                    game,
                    board,
                    currentPlayer,
                    List.of(bonusPrePush),
                    1,
                    Direction.RIGHT,
                    List.of(Direction.UP), // non-null
                    aiAfterPush,
                    goalAfterPush
            );

            // THEN
            assertNull(result, "Should return null if the bonus is not considered on the way");
        }


        /**
         * UT-AISERVER-31: Occupied bonus chooses alternative unoccupied position
         * Verifies that if the best bonus tile is occupied after push, the method uses MoveTargetHelper to pick an alternative.
         */
        @Test
        @DisplayName("UT-AISERVER-31: Occupied bonus uses alternative unoccupied position")
        void testOccupiedBonusUsesAlternativeAfterPush() {
            // GIVEN
            when(board.getRows()).thenReturn(7);
            when(board.getCols()).thenReturn(7);
            when(currentPlayer.getId()).thenReturn("AI-1");

            Coordinates aiAfterPush = c(2, 2);
            Coordinates goalAfterPush = c(2, 6);

            Coordinates bonusPrePush = c(2, 4);
            Coordinates bonusAfterPush = c(2, 5);

            when(boardSimulationHelper.manhattanDistance(aiAfterPush, goalAfterPush)).thenReturn(4);
            when(boardSimulationHelper.manhattanDistance(bonusAfterPush, goalAfterPush)).thenReturn(1);

            when(boardSimulationHelper.calculatePositionAfterPush(eq(bonusPrePush), anyInt(), any(), anyInt(), anyInt()))
                    .thenReturn(bonusAfterPush);

            List<Direction> entrances = List.of(Direction.RIGHT);
            List<Coordinates> pathToBonus = List.of(aiAfterPush, c(2, 3), c(2, 4), bonusAfterPush);

            when(pathFindingService.findPathAfterVirtualPush(
                    eq(board), eq(3), eq(Direction.LEFT), eq(entrances), eq(aiAfterPush), eq(bonusAfterPush)
            )).thenReturn(pathToBonus);

            when(moveTargetHelper.isPositionOccupiedAfterPush(
                    eq(game), eq(bonusAfterPush), eq("AI-1"), eq(3), eq(Direction.LEFT)
            )).thenReturn(true);

            Coordinates alternative = c(2, 4);
            when(moveTargetHelper.findBestUnoccupiedPositionAfterPush(
                    eq(game), eq(pathToBonus), eq(bonusAfterPush), eq("AI-1"),
                    eq(3), eq(Direction.LEFT), eq(aiAfterPush)
            )).thenReturn(alternative);

            // WHEN
            Coordinates result = bonusCalculator.chooseBonusMoveTargetAfterChosenPush(
                    game, board, currentPlayer,
                    List.of(bonusPrePush),
                    3, Direction.LEFT, entrances,
                    aiAfterPush, goalAfterPush
            );

            // THEN
            assertEquals(alternative, result, "Should return alternative unoccupied position when bonus tile is occupied");
            verify(moveTargetHelper).findBestUnoccupiedPositionAfterPush(
                    eq(game), eq(pathToBonus), eq(bonusAfterPush), eq("AI-1"),
                    eq(3), eq(Direction.LEFT), eq(aiAfterPush)
            );
        }
    }

    @Nested
    @DisplayName("Bonus Target Without Push (chooseBonusMoveTargetWithoutPush)")
    class BonusTargetWithoutPush {

        /**
         * UT-AISERVER-32: Returns null for empty/invalid inputs
         * Verifies that the method returns null when required inputs are missing (bonus list empty or positions null).
         */
        @Test
        @DisplayName("UT-AISERVER-32: Returns null for empty/invalid inputs")
        void testReturnsNullForInvalidInputsWithoutPush() {
            // GIVEN
            Coordinates playerPos = c(1, 1);
            Coordinates goalPos = c(1, 5);

            // WHEN / THEN
            assertNull(bonusCalculator.chooseBonusMoveTargetWithoutPush(
                    game, board, currentPlayer, List.of(), playerPos, goalPos
            ));
            assertNull(bonusCalculator.chooseBonusMoveTargetWithoutPush(
                    game, board, currentPlayer, List.of(c(2, 2)), null, goalPos
            ));
            assertNull(bonusCalculator.chooseBonusMoveTargetWithoutPush(
                    game, board, currentPlayer, List.of(c(2, 2)), playerPos, null
            ));
        }

        /**
         * UT-AISERVER-33: Chooses reachable on-the-way bonus by shortest path
         * Verifies that among on-the-way reachable bonuses, the one with the shortest path length is preferred.
         */
        @Test
        @DisplayName("UT-AISERVER-33: Selects reachable on-the-way bonus by shortest path")
        void testSelectsShortestPathBonusWithoutPush() {
            // GIVEN
            when(currentPlayer.getId()).thenReturn("AI-1");

            Coordinates playerPos = c(1, 1);
            Coordinates goalPos = c(1, 6);

            Coordinates bonusA = c(1, 3);
            Coordinates bonusB = c(1, 4);

            // distNow = 5
            when(boardSimulationHelper.manhattanDistance(playerPos, goalPos)).thenReturn(5);
            // both on-way: distFromBonus <= 6
            when(boardSimulationHelper.manhattanDistance(bonusA, goalPos)).thenReturn(3);
            when(boardSimulationHelper.manhattanDistance(bonusB, goalPos)).thenReturn(2);

            List<Coordinates> pathToA = List.of(playerPos, c(1, 2), bonusA);              // len=2
            List<Coordinates> pathToB = List.of(playerPos, c(1, 2), c(1, 3), bonusB);     // len=3

            when(pathFindingService.findPath(eq(board), eq(playerPos), eq(bonusA))).thenReturn(pathToA);
            when(pathFindingService.findPath(eq(board), eq(playerPos), eq(bonusB))).thenReturn(pathToB);

            when(moveTargetHelper.isPositionOccupied(eq(game), eq(bonusA), eq("AI-1"))).thenReturn(false);
            when(moveTargetHelper.isPositionOccupied(eq(game), eq(bonusB), eq("AI-1"))).thenReturn(false);

            // WHEN
            Coordinates result = bonusCalculator.chooseBonusMoveTargetWithoutPush(
                    game, board, currentPlayer,
                    List.of(bonusB, bonusA),
                    playerPos, goalPos
            );

            // THEN
            assertEquals(bonusA, result, "Bonus with shorter path should be preferred");
        }

        /**
         * UT-AISERVER-34: Occupied best bonus selects alternative unoccupied coordinate on path
         * Verifies that if the best-scoring bonus tile is occupied, the method selects the farthest unoccupied coordinate on the path.
         */
        @Test
        @DisplayName("UT-AISERVER-34: Occupied bonus chooses alternative unoccupied on path")
        void testOccupiedBonusChoosesAlternativeOnPathWithoutPush() {
            // GIVEN
            when(currentPlayer.getId()).thenReturn("AI-1");

            Coordinates playerPos = c(0, 0);
            Coordinates goalPos = c(0, 5);

            Coordinates bonus = c(0, 2);
            Coordinates alt = c(0, 1);

            when(boardSimulationHelper.manhattanDistance(playerPos, goalPos)).thenReturn(5);
            when(boardSimulationHelper.manhattanDistance(bonus, goalPos)).thenReturn(3);

            List<Coordinates> pathToBonus = List.of(playerPos, alt, bonus);
            when(pathFindingService.findPath(eq(board), eq(playerPos), eq(bonus))).thenReturn(pathToBonus);

            // bonus occupied, alt free
            when(moveTargetHelper.isPositionOccupied(eq(game), eq(bonus), eq("AI-1"))).thenReturn(true);
            when(moveTargetHelper.isPositionOccupied(eq(game), eq(alt), eq("AI-1"))).thenReturn(false);

            // WHEN
            Coordinates result = bonusCalculator.chooseBonusMoveTargetWithoutPush(
                    game, board, currentPlayer,
                    List.of(bonus),
                    playerPos, goalPos
            );

            // THEN
            assertEquals(alt, result, "Should pick nearest/farthest reachable unoccupied alternative on path");
        }

        /**
         * UT-AISERVER-35: If all path positions are occupied, falls back to player position
         * Verifies fallback behavior when no unoccupied coordinate exists on the path to an occupied bonus.
         */
        @Test
        @DisplayName("UT-AISERVER-35: All path occupied falls back to player position")
        void testAllOccupiedFallsBackToPlayerPosWithoutPush() {
            // GIVEN
            when(currentPlayer.getId()).thenReturn("AI-1");

            Coordinates playerPos = c(0, 0);
            Coordinates goalPos = c(0, 5);
            Coordinates bonus = c(0, 2);
            Coordinates step = c(0, 1);

            when(boardSimulationHelper.manhattanDistance(playerPos, goalPos)).thenReturn(5);
            when(boardSimulationHelper.manhattanDistance(bonus, goalPos)).thenReturn(3);

            List<Coordinates> pathToBonus = List.of(playerPos, step, bonus);
            when(pathFindingService.findPath(eq(board), eq(playerPos), eq(bonus))).thenReturn(pathToBonus);

            when(moveTargetHelper.isPositionOccupied(eq(game), any(Coordinates.class), eq("AI-1"))).thenReturn(true);

            // WHEN
            Coordinates result = bonusCalculator.chooseBonusMoveTargetWithoutPush(
                    game, board, currentPlayer,
                    List.of(bonus),
                    playerPos, goalPos
            );

            // THEN
            assertEquals(playerPos, result, "Should fall back to playerPos if no free coordinate exists on path");
        }
    }
}
