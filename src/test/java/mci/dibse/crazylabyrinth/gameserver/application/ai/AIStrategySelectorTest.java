package mci.dibse.crazylabyrinth.gameserver.application.ai;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.application.model.AiDecision;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Board;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Treasure;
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
class AIStrategySelectorTest {

    @Mock private BoardSimulationHelper boardSimulationHelper;
    @Mock private OpponentThreatDetector opponentThreatDetector;
    @Mock private DefensiveMoveCalculator defensiveMoveCalculator;
    @Mock private OffensiveMoveCalculator offensiveMoveCalculator;

    @Mock private Game game;
    @Mock private Board board;
    @Mock private Player currentPlayer;

    private AIStrategySelector selector;

    private final String aiPlayerId = "AI-1";

    @BeforeEach
    void setUp() {
        selector = new AIStrategySelector(
                boardSimulationHelper,
                opponentThreatDetector,
                defensiveMoveCalculator,
                offensiveMoveCalculator
        );
        // NOTE: no global stubbing here -> avoids UnnecessaryStubbingException
    }

    private static Coordinates c(int row, int col) {
        return new Coordinates(row, col);
    }

    @Nested
    @DisplayName("Full Turn Decision (calculateFullTurn)")
    class FullTurnDecision {

        /**
         * UT-AISERVER-06: Win priority returns move-to-home decision
         * Verifies that if the AI has no current target treasure, it immediately chooses the move-to-home strategy.
         */
        @Test
        @DisplayName("UT-AISERVER-06: Win priority returns move-to-home decision")
        void testWinPriorityReturnsMoveToHome() {
            // GIVEN
            when(game.getCurrentPlayer()).thenReturn(currentPlayer);
            when(game.getBoard()).thenReturn(board);

            Coordinates playerPos = c(0, 0);
            when(currentPlayer.getCurrentPosition()).thenReturn(playerPos);
            when(currentPlayer.getCurrentTarget()).thenReturn(null);

            AiDecision expected = mock(AiDecision.class);
            when(offensiveMoveCalculator.calculateMoveToHome(eq(game), eq(currentPlayer), eq(playerPos)))
                    .thenReturn(expected);

            // WHEN
            AiDecision result = selector.calculateFullTurn(game);

            // THEN
            assertSame(expected, result, "Should return the decision from calculateMoveToHome()");
            verify(offensiveMoveCalculator).calculateMoveToHome(eq(game), eq(currentPlayer), eq(playerPos));
            verify(opponentThreatDetector, never()).canOpponentWinNextTurn(any(), any());
            verify(defensiveMoveCalculator, never()).calculateDefensiveMove(any(), any());
            verify(offensiveMoveCalculator, never())
                    .calculateOffensiveMove(any(), any(), any(), any(), any());
        }

        /**
         * UT-AISERVER-07: Defense priority returns defensive move if opponent can win
         * Verifies that defense is selected when an opponent is able to win next turn.
         */
        @Test
        @DisplayName("UT-AISERVER-07: Defense priority returns defensive move if opponent can win")
        void testDefensePriorityReturnsDefensiveMove() {
            // GIVEN
            when(game.getCurrentPlayer()).thenReturn(currentPlayer);
            when(game.getBoard()).thenReturn(board);

            Coordinates playerPos = c(1, 1);
            Treasure targetTreasure = mock(Treasure.class);

            when(currentPlayer.getCurrentPosition()).thenReturn(playerPos);
            when(currentPlayer.getCurrentTarget()).thenReturn(targetTreasure);
            when(boardSimulationHelper.findTreasurePosition(eq(board), eq(targetTreasure)))
                    .thenReturn(c(2, 2));

            when(opponentThreatDetector.canOpponentWinNextTurn(eq(game), eq(board))).thenReturn(true);

            AiDecision expected = mock(AiDecision.class);
            when(defensiveMoveCalculator.calculateDefensiveMove(eq(game), eq(board))).thenReturn(expected);

            // WHEN
            AiDecision result = selector.calculateFullTurn(game);

            // THEN
            assertSame(expected, result, "Should return the defensive decision when opponent can win");
            verify(opponentThreatDetector).canOpponentWinNextTurn(eq(game), eq(board));
            verify(defensiveMoveCalculator).calculateDefensiveMove(eq(game), eq(board));
            verify(offensiveMoveCalculator, never())
                    .calculateOffensiveMove(any(), any(), any(), any(), any());
        }

        /**
         * UT-AISERVER-08: Treasure on spare tile triggers spare-tile handling
         * Verifies that when treasurePosition is null but treasure is on the spare tile, the dedicated handler is used.
         */
        @Test
        @DisplayName("UT-AISERVER-08: Treasure on spare tile triggers spare-tile handling")
        void testTreasureOnSpareTileTriggersSpecialMove() {
            // GIVEN
            when(game.getCurrentPlayer()).thenReturn(currentPlayer);
            when(game.getBoard()).thenReturn(board);

            Coordinates playerPos = c(0, 4);
            Treasure targetTreasure = mock(Treasure.class);

            when(currentPlayer.getCurrentPosition()).thenReturn(playerPos);
            when(currentPlayer.getCurrentTarget()).thenReturn(targetTreasure);

            when(boardSimulationHelper.findTreasurePosition(eq(board), eq(targetTreasure)))
                    .thenReturn(null);

            when(opponentThreatDetector.canOpponentWinNextTurn(eq(game), eq(board))).thenReturn(false);
            when(offensiveMoveCalculator.isTreasureOnSpareTile(eq(board), eq(targetTreasure))).thenReturn(true);

            AiDecision expected = mock(AiDecision.class);
            when(offensiveMoveCalculator.calculateMoveTreasureOnSpareTile(eq(game), eq(board), eq(currentPlayer), eq(playerPos)))
                    .thenReturn(expected);

            // WHEN
            AiDecision result = selector.calculateFullTurn(game);

            // THEN
            assertSame(expected, result, "Should return spare-tile handler decision");
            verify(offensiveMoveCalculator).calculateMoveTreasureOnSpareTile(eq(game), eq(board), eq(currentPlayer), eq(playerPos));
            verify(offensiveMoveCalculator, never())
                    .calculateOffensiveMove(any(), any(), any(), any(), any());
        }

        /**
         * UT-AISERVER-09: Missing treasure position falls back to any valid push and stay
         * Verifies that an inconsistent state (treasurePosition null and NOT on spare tile) triggers fallback push + stay move.
         */
        @Test
        @DisplayName("UT-AISERVER-09: Fallback uses any valid push and stays")
        void testFallbackPushAndStayWhenTreasurePositionMissing() {
            // GIVEN
            when(game.getCurrentPlayer()).thenReturn(currentPlayer);
            when(game.getBoard()).thenReturn(board);

            Coordinates playerPos = c(3, 3);
            Treasure targetTreasure = mock(Treasure.class);

            when(currentPlayer.getCurrentPosition()).thenReturn(playerPos);
            when(currentPlayer.getCurrentTarget()).thenReturn(targetTreasure);

            when(boardSimulationHelper.findTreasurePosition(eq(board), eq(targetTreasure)))
                    .thenReturn(null);

            when(opponentThreatDetector.canOpponentWinNextTurn(eq(game), eq(board))).thenReturn(false);
            when(offensiveMoveCalculator.isTreasureOnSpareTile(eq(board), eq(targetTreasure))).thenReturn(false);

            when(boardSimulationHelper.getValidPushIndices(eq(board))).thenReturn(List.of(2));

            // first direction invalid, second valid, reverse false
            when(board.canShift(2, Direction.UP)).thenReturn(false);
            when(board.canShift(2, Direction.DOWN)).thenReturn(true);
            when(boardSimulationHelper.isReversePush(eq(board), eq(2), eq(Direction.DOWN))).thenReturn(false);

            // WHEN
            AiDecision result = selector.calculateFullTurn(game);

            // THEN
            assertNotNull(result, "Decision must not be null in fallback");
            assertEquals(AiDecision.DecisionType.FULL_TURN, result.getType(), "Fallback should return FULL_TURN");
            assertNotNull(result.getPushDecision(), "Fallback should include a pushDecision");
            assertNotNull(result.getMoveDecision(), "Fallback should include a moveDecision");

            assertEquals(2, result.getPushDecision().getPushIndex(), "Should use the first found valid push index");
            assertEquals(Direction.DOWN, result.getPushDecision().getPushDirection(), "Should use the first found valid push direction");
            assertEquals(0, result.getPushDecision().getRotations(), "Fallback rotations should default to 0");

            assertEquals(playerPos, result.getMoveDecision().getTarget(), "Fallback should stay on current position");
        }
    }

    @Nested
    @DisplayName("Move Decision (calculateMove)")
    class MoveDecision {

        /**
         * UT-AISERVER-10: No target treasure results in moving towards home
         * Verifies that calculateMove uses homePosition as target when no treasures remain.
         */
        @Test
        @DisplayName("UT-AISERVER-10: No target treasure moves towards home")
        void testNoTreasureMovesToHome() {
            // GIVEN
            when(game.getCurrentPlayer()).thenReturn(currentPlayer);
            when(game.getBoard()).thenReturn(board);
            when(currentPlayer.getId()).thenReturn(aiPlayerId);

            Coordinates currentPos = c(0, 0);
            Coordinates homePos = c(0, 1);

            when(currentPlayer.getCurrentPosition()).thenReturn(currentPos);
            when(currentPlayer.getHomePosition()).thenReturn(homePos);
            when(currentPlayer.getCurrentTarget()).thenReturn(null);

            PathFindingService pathFindingService = mock(PathFindingService.class);
            ReflectionTestUtils.setField(selector, "pathFindingService", pathFindingService);

            when(pathFindingService.findPath(eq(board), eq(currentPos), eq(homePos)))
                    .thenReturn(List.of(currentPos, homePos));

            when(game.getPlayers()).thenReturn(List.of(currentPlayer)); // no opponent occupancy

            // WHEN
            AiDecision result = selector.calculateMove(game);

            // THEN
            assertNotNull(result);
            assertEquals(AiDecision.DecisionType.MOVE_ONLY, result.getType(), "calculateMove should produce MOVE_ONLY");
            assertNotNull(result.getMoveDecision());
            assertEquals(homePos, result.getMoveDecision().getTarget(), "Should move to home if reachable and unoccupied");
        }

        /**
         * UT-AISERVER-11: Treasure not found leads to staying in place
         * Verifies that if treasure position cannot be resolved, the AI returns a move decision to stay.
         */
        @Test
        @DisplayName("UT-AISERVER-11: Missing treasure position results in staying")
        void testMissingTreasurePositionStays() {
            // GIVEN
            when(game.getCurrentPlayer()).thenReturn(currentPlayer);
            when(game.getBoard()).thenReturn(board);

            Coordinates currentPos = c(4, 4);
            Treasure targetTreasure = mock(Treasure.class);

            when(currentPlayer.getCurrentPosition()).thenReturn(currentPos);
            when(currentPlayer.getCurrentTarget()).thenReturn(targetTreasure);

            when(boardSimulationHelper.findTreasurePosition(eq(board), eq(targetTreasure)))
                    .thenReturn(null);

            PathFindingService pathFindingService = mock(PathFindingService.class);
            ReflectionTestUtils.setField(selector, "pathFindingService", pathFindingService);

            // WHEN
            AiDecision result = selector.calculateMove(game);

            // THEN
            assertNotNull(result);
            assertEquals(AiDecision.DecisionType.MOVE_ONLY, result.getType(), "calculateMove should produce MOVE_ONLY");
            assertNotNull(result.getMoveDecision());
            assertEquals(currentPos, result.getMoveDecision().getTarget(), "Should stay if target treasure cannot be found");
            verify(pathFindingService, never()).findPath(any(), any(), any());
        }

        /**
         * UT-AISERVER-12: Occupied target chooses nearest unoccupied alternative on path
         * Verifies that if the desired target is occupied, the AI selects the closest free coordinate by scanning the path backwards.
         */
        @Test
        @DisplayName("UT-AISERVER-12: Occupied target chooses nearest free coordinate")
        void testOccupiedTargetChoosesNearestUnoccupied() {
            // GIVEN
            when(game.getCurrentPlayer()).thenReturn(currentPlayer);
            when(game.getBoard()).thenReturn(board);
            when(currentPlayer.getId()).thenReturn(aiPlayerId);

            Coordinates currentPos = c(0, 0);
            Coordinates step1 = c(0, 1);
            Coordinates target = c(0, 2);

            Treasure targetTreasure = mock(Treasure.class);
            Player opponent = mock(Player.class);

            when(currentPlayer.getCurrentPosition()).thenReturn(currentPos);
            when(currentPlayer.getCurrentTarget()).thenReturn(targetTreasure);

            when(boardSimulationHelper.findTreasurePosition(eq(board), eq(targetTreasure)))
                    .thenReturn(target);

            when(opponent.getId()).thenReturn("P2");
            when(opponent.getCurrentPosition()).thenReturn(target); // occupies target
            when(game.getPlayers()).thenReturn(List.of(currentPlayer, opponent));

            PathFindingService pathFindingService = mock(PathFindingService.class);
            ReflectionTestUtils.setField(selector, "pathFindingService", pathFindingService);

            when(pathFindingService.findPath(eq(board), eq(currentPos), eq(target)))
                    .thenReturn(List.of(currentPos, step1, target));

            // WHEN
            AiDecision result = selector.calculateMove(game);

            // THEN
            assertNotNull(result);
            assertEquals(AiDecision.DecisionType.MOVE_ONLY, result.getType(), "calculateMove should produce MOVE_ONLY");
            assertNotNull(result.getMoveDecision());
            assertEquals(step1, result.getMoveDecision().getTarget(),
                    "Should choose nearest unoccupied coordinate when target is occupied");
        }

        /**
         * UT-AISERVER-13: No path results in staying at current position
         * Verifies that if pathfinding returns null/empty, AI stays at its current position.
         */
        @Test
        @DisplayName("UT-AISERVER-13: No path results in staying at current position")
        void testNoPathStaysAtCurrentPosition() {
            // GIVEN
            when(game.getCurrentPlayer()).thenReturn(currentPlayer);
            when(game.getBoard()).thenReturn(board);
            when(currentPlayer.getId()).thenReturn(aiPlayerId);
            when(game.getPlayer(aiPlayerId)).thenReturn(currentPlayer);

            Coordinates currentPos = c(2, 2);
            Coordinates homePos = c(2, 3);

            when(currentPlayer.getCurrentPosition()).thenReturn(currentPos);
            when(currentPlayer.getHomePosition()).thenReturn(homePos);
            when(currentPlayer.getCurrentTarget()).thenReturn(null);

            PathFindingService pathFindingService = mock(PathFindingService.class);
            ReflectionTestUtils.setField(selector, "pathFindingService", pathFindingService);

            when(pathFindingService.findPath(eq(board), eq(currentPos), eq(homePos)))
                    .thenReturn(List.of()); // empty path

            // WHEN
            AiDecision result = selector.calculateMove(game);

            // THEN
            assertNotNull(result);
            assertEquals(AiDecision.DecisionType.MOVE_ONLY, result.getType(), "calculateMove should produce MOVE_ONLY");
            assertNotNull(result.getMoveDecision());
            assertEquals(currentPos, result.getMoveDecision().getTarget(), "Should stay if no path exists");
        }
    }
}
