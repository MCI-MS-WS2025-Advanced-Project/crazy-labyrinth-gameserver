package mci.dibse.crazylabyrinth.gameserver.application.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.TestDataBuilder;
import mci.dibse.crazylabyrinth.gameserver.application.ai.AIStrategySelector;
import mci.dibse.crazylabyrinth.gameserver.application.command.MovePawnCommand;
import mci.dibse.crazylabyrinth.gameserver.application.command.PushTileCommand;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecuteBonusUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecuteMovePawnUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecutePushTileUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecuteRotateTileUseCase;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


/**
 * Unit tests for AIPlayerService
 * Maps to test cases: UT-AI-01 through UT-AI-08
 * Requirements: S9.1.1 (AI Player), S9.1.2 (AI Turn Execution)
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AIPlayerService Tests")
class AIPlayerServiceTest {

    @Mock
    private ExecutePushTileUseCase executePushTileUseCase;

    @Mock
    private ExecuteMovePawnUseCase executeMovePawnUseCase;

    @Mock
    private ExecuteRotateTileUseCase executeRotateTileUseCase;

    @Mock
    private ExecuteBonusUseCase executeBonusUseCase;

    @Mock
    private AIStrategySelector aiStrategySelector;

    private AIPlayerService aiPlayerService;
    private Game game;
    private String aiPlayerId;

    @BeforeEach
    void setUp() {
        aiPlayerService = new AIPlayerService(
                aiStrategySelector,
                executePushTileUseCase,
                executeMovePawnUseCase,
                executeRotateTileUseCase,
                executeBonusUseCase);

        // Create game in progress
        game = TestDataBuilder.createGameInProgress(2, 0);

        // Give players treasures so they don't win immediately
        game.getPlayers().forEach(player ->
            player.getTreasureDeck().addAll(TestDataBuilder.createTreasures(3))
        );

        aiPlayerId = game.getCurrentPlayer().getId();
    }

    @Nested
    @DisplayName("Full Turn Execution")
    class FullTurnExecution {

        /**
         * UT-AI-01: AI executes complete turn with push and move
         * Verifies that AI performs both push and move actions in sequence
         */
        @Test
        @DisplayName("UT-AI-01: AI executes full turn (push + move)")
        void testAiExecutesFullTurn() {
            // GIVEN: Game in progress, AI player's turn

            // WHEN: AI executes full turn
            aiPlayerService.executeFullTurn(game, aiPlayerId);

            // THEN: Both push and move use cases are executed
            verify(executePushTileUseCase, times(1))
                    .execute(eq(aiPlayerId), any(PushTileCommand.class));
            verify(executeMovePawnUseCase, times(1))
                    .execute(eq(aiPlayerId), any(MovePawnCommand.class));
        }

        /**
         * UT-AI-02: AI push and move are executed in correct order
         * Verifies execution sequence: push first, then move
         */
        @Test
        @DisplayName("UT-AI-02: Push executed before move")
        void testPushExecutedBeforeMove() {
            // GIVEN: Game in progress

            // WHEN: AI executes full turn
            aiPlayerService.executeFullTurn(game, aiPlayerId);

            // THEN: Push is executed before move (order matters)
            var ordered = inOrder(executePushTileUseCase, executeMovePawnUseCase);
            ordered.verify(executePushTileUseCase).execute(eq(aiPlayerId), any(PushTileCommand.class));
            ordered.verify(executeMovePawnUseCase).execute(eq(aiPlayerId), any(MovePawnCommand.class));
        }

        /**
         * UT-AI-03: AI push command has valid parameters
         * Verifies push command is well-formed
         */
        @Test
        @DisplayName("UT-AI-03: Push command is valid")
        void testPushCommandIsValid() {
            // GIVEN: Game in progress

            // WHEN: AI executes full turn
            aiPlayerService.executeFullTurn(game, aiPlayerId);

            // THEN: Push command has valid parameters
            ArgumentCaptor<PushTileCommand> pushCaptor = ArgumentCaptor.forClass(PushTileCommand.class);
            verify(executePushTileUseCase).execute(eq(aiPlayerId), pushCaptor.capture());

            PushTileCommand pushCmd = pushCaptor.getValue();
            assertNotNull(pushCmd, "Push command should not be null");
            assertNotNull(pushCmd.rowOrColIndex(), "Row/column index should not be null");
            assertNotNull(pushCmd.direction(), "Direction should not be null");
        }

        /**
         * UT-AI-04: AI move command has valid parameters
         * Verifies move command is well-formed
         */
        @Test
        @DisplayName("UT-AI-04: Move command is valid")
        void testMoveCommandIsValid() {
            // GIVEN: Game in progress

            // WHEN: AI executes full turn
            aiPlayerService.executeFullTurn(game, aiPlayerId);

            // THEN: Move command has valid parameters
            ArgumentCaptor<MovePawnCommand> moveCaptor = ArgumentCaptor.forClass(MovePawnCommand.class);
            verify(executeMovePawnUseCase).execute(eq(aiPlayerId), moveCaptor.capture());

            MovePawnCommand moveCmd = moveCaptor.getValue();
            assertNotNull(moveCmd, "Move command should not be null");
            assertNotNull(moveCmd.playerId(), "Player ID should not be null");
            assertNotNull(moveCmd.targetCoordinates(), "Target coordinates should not be null");
        }

        /**
         * Verifies AI uses correct player ID for commands
         */
        @Test
        @DisplayName("AI uses correct player ID")
        void testAiUsesCorrectPlayerId() {
            // GIVEN: Game in progress

            // WHEN: AI executes full turn
            aiPlayerService.executeFullTurn(game, aiPlayerId);

            // THEN: Both commands use the same player ID
            verify(executePushTileUseCase).execute(eq(aiPlayerId), any(PushTileCommand.class));
            verify(executeMovePawnUseCase).execute(eq(aiPlayerId), any(MovePawnCommand.class));
        }
    }

    @Nested
    @DisplayName("Move-Only Execution")
    class MoveOnlyExecution {

        /**
         * UT-AI-05: AI executes move-only action
         * Verifies that AI can perform only move without push
         */
        @Test
        @DisplayName("UT-AI-05: AI executes move only")
        void testAiExecutesMoveOnly() {
            // GIVEN: Game in WAITING_FOR_MOVE state (already pushed)
            game.executePush(aiPlayerId, 1,
                    mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction.RIGHT);

            // WHEN: AI executes move only
            aiPlayerService.executeMove(game, aiPlayerId);

            // THEN: Only move use case is executed, not push
            verify(executeMovePawnUseCase, times(1))
                    .execute(eq(aiPlayerId), any(MovePawnCommand.class));
            verify(executePushTileUseCase, never())
                    .execute(any(), any());
        }

        /**
         * UT-AI-06: Move-only command is valid
         * Verifies move command has correct parameters
         */
        @Test
        @DisplayName("UT-AI-06: Move-only command is valid")
        void testMoveOnlyCommandIsValid() {
            // GIVEN: Game ready for move

            // WHEN: AI executes move only
            aiPlayerService.executeMove(game, aiPlayerId);

            // THEN: Move command is valid
            ArgumentCaptor<MovePawnCommand> moveCaptor = ArgumentCaptor.forClass(MovePawnCommand.class);
            verify(executeMovePawnUseCase).execute(eq(aiPlayerId), moveCaptor.capture());

            MovePawnCommand moveCmd = moveCaptor.getValue();
            assertNotNull(moveCmd, "Move command should not be null");
            assertEquals(aiPlayerId, moveCmd.playerId(), "Player ID should match");
            assertNotNull(moveCmd.targetCoordinates(), "Target should not be null");
        }
    }

    @Nested
    @DisplayName("AI Decision Making")
    class AiDecisionMaking {

        /**
         * UT-AI-07: AI makes valid push decisions
         * Verifies push index and direction are legal
         */
        @Test
        @DisplayName("UT-AI-07: AI makes valid push decisions")
        void testAiMakesValidPushDecisions() {
            // GIVEN: Game in progress

            // WHEN: AI executes full turn
            aiPlayerService.executeFullTurn(game, aiPlayerId);

            // THEN: Push parameters are within valid ranges
            ArgumentCaptor<PushTileCommand> pushCaptor = ArgumentCaptor.forClass(PushTileCommand.class);
            verify(executePushTileUseCase).execute(eq(aiPlayerId), pushCaptor.capture());

            PushTileCommand pushCmd = pushCaptor.getValue();
            assertTrue(pushCmd.rowOrColIndex() >= 0, "Push index should be non-negative");
            assertTrue(pushCmd.rowOrColIndex() < game.getBoard().getRows(),
                    "Push index should be within board bounds");
        }

        /**
         * UT-AI-08: AI makes valid move decisions
         * Verifies target coordinates are within board bounds
         */
        @Test
        @DisplayName("UT-AI-08: AI makes valid move decisions")
        void testAiMakesValidMoveDecisions() {
            // GIVEN: Game in progress

            // WHEN: AI executes full turn
            aiPlayerService.executeFullTurn(game, aiPlayerId);

            // THEN: Move target is within board bounds
            ArgumentCaptor<MovePawnCommand> moveCaptor = ArgumentCaptor.forClass(MovePawnCommand.class);
            verify(executeMovePawnUseCase).execute(eq(aiPlayerId), moveCaptor.capture());

            MovePawnCommand moveCmd = moveCaptor.getValue();
            assertTrue(moveCmd.targetCoordinates().row() >= 0, "Row coordinate should be non-negative");
            assertTrue(moveCmd.targetCoordinates().column() >= 0, "Column coordinate should be non-negative");
            assertTrue(moveCmd.targetCoordinates().column() < game.getBoard().getCols(),
                    "Column coordinate should be within board bounds");
            assertTrue(moveCmd.targetCoordinates().row() < game.getBoard().getRows(),
                    "Row coordinate should be within board bounds");
        }
    }

    @Nested
    @DisplayName("Integration with Use Cases")
    class IntegrationWithUseCases {

        /**
         * Verifies AI service properly delegates to use cases
         */
        @Test
        @DisplayName("AI delegates to use cases")
        void testAiDelegatesToUseCases() {
            // GIVEN: Game in progress

            // WHEN: AI executes full turn
            aiPlayerService.executeFullTurn(game, aiPlayerId);

            // THEN: Use cases are invoked with commands
            verify(executePushTileUseCase).execute(any(String.class), any(PushTileCommand.class));
            verify(executeMovePawnUseCase).execute(any(String.class), any(MovePawnCommand.class));
        }

        /**
         * Verifies commands contain correct player ID
         */
        @Test
        @DisplayName("Commands contain correct player ID")
        void testCommandsContainCorrectPlayerId() {
            // GIVEN: Game in progress

            // WHEN: AI executes full turn
            aiPlayerService.executeFullTurn(game, aiPlayerId);

            // THEN: Commands have matching player IDs
            ArgumentCaptor<PushTileCommand> pushCaptor = ArgumentCaptor.forClass(PushTileCommand.class);
            ArgumentCaptor<MovePawnCommand> moveCaptor = ArgumentCaptor.forClass(MovePawnCommand.class);

            verify(executePushTileUseCase).execute(eq(aiPlayerId), pushCaptor.capture());
            verify(executeMovePawnUseCase).execute(eq(aiPlayerId), moveCaptor.capture());

            assertEquals(aiPlayerId, pushCaptor.getValue().playerId());
            assertEquals(aiPlayerId, moveCaptor.getValue().playerId());
        }

        /**
         * Verifies multiple AI turns work correctly
         */
        @Test
        @DisplayName("Multiple AI turns work correctly")
        void testMultipleAiTurnsWorkCorrectly() {
            // GIVEN: Game in progress

            // WHEN: AI executes multiple full turns
            aiPlayerService.executeFullTurn(game, aiPlayerId);
            aiPlayerService.executeFullTurn(game, aiPlayerId);

            // THEN: Use cases called multiple times
            verify(executePushTileUseCase, times(2))
                    .execute(eq(aiPlayerId), any(PushTileCommand.class));
            verify(executeMovePawnUseCase, times(2))
                    .execute(eq(aiPlayerId), any(MovePawnCommand.class));
        }
    }

    // Helper assertion methods
    private void assertNotNull(Object obj, String message) {
        org.junit.jupiter.api.Assertions.assertNotNull(obj, message);
    }

    private void assertFalse(boolean condition, String message) {
        org.junit.jupiter.api.Assertions.assertFalse(condition, message);
    }

    private void assertTrue(boolean condition, String message) {
        org.junit.jupiter.api.Assertions.assertTrue(condition, message);
    }

    private void assertEquals(Object expected, Object actual, String message) {
        org.junit.jupiter.api.Assertions.assertEquals(expected, actual, message);
    }

    private void assertEquals(Object expected, Object actual) {
        org.junit.jupiter.api.Assertions.assertEquals(expected, actual);
    }
}
