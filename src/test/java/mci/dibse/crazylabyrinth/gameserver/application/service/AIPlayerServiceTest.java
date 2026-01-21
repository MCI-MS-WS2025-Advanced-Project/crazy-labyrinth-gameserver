package mci.dibse.crazylabyrinth.gameserver.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.TestDataBuilder;
import mci.dibse.crazylabyrinth.gameserver.application.ai.AIStrategySelector;
import mci.dibse.crazylabyrinth.gameserver.application.command.MovePawnCommand;
import mci.dibse.crazylabyrinth.gameserver.application.command.PushTileCommand;
import mci.dibse.crazylabyrinth.gameserver.application.model.AiDecision;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecuteBonusUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecuteMovePawnUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecutePushTileUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecuteRotateTileUseCase;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.InOrder;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for AIPlayerService
 * Maps to test cases: //TODO: TestCases hier anpassen
 * Requirements: S9.1.1 (AI Player), S9.1.2 (AI turn Execution)
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AIPlayerService Tests")
class AIPlayerServiceTest {

    @Mock private ExecutePushTileUseCase executePushTileUseCase;
    @Mock private ExecuteMovePawnUseCase executeMovePawnUseCase;
    @Mock private ExecuteRotateTileUseCase executeRotateTileUseCase;
    @Mock private ExecuteBonusUseCase executeBonusUseCase;
    @Mock private AIStrategySelector aiStrategySelector;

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
                executeBonusUseCase
        );

        // Create game in progress
        game = TestDataBuilder.createGameInProgress(2, 0);

        // Give players treasures so they don't win immediately
        game.getPlayers().forEach(player ->
                player.getTreasureDeck().addAll(TestDataBuilder.createTreasures(3))
        );

        aiPlayerId = game.getCurrentPlayer().getId();

        // Default stubs
        Coordinates defaultTarget = game.getPlayer(aiPlayerId).getCurrentPosition();
        when(aiStrategySelector.calculateFullTurn(any(Game.class)))
                .thenReturn(mockNormalFullTurnDecision(1, Direction.RIGHT, 0, defaultTarget));

        when(aiStrategySelector.calculateMove(any(Game.class)))
                .thenReturn(mockMoveOnlyDecision(defaultTarget));
    }

    // ---------- Helpers: mock decisions ----------

    private AiDecision mockNormalFullTurnDecision(int pushIndex,
                                                  Direction pushDirection,
                                                  int rotations,
                                                  Coordinates moveTarget) {
        AiDecision decision = mock(AiDecision.class);

        // flow flags
        when(decision.isBonusTurn()).thenReturn(false);
        when(decision.isPushTwiceTurn()).thenReturn(false);
        when(decision.isFullTurn()).thenReturn(true);

        // push decision
        AiDecision.PushDecision pushDecision = mock(AiDecision.PushDecision.class);
        when(pushDecision.getPushIndex()).thenReturn(pushIndex);
        when(pushDecision.getPushDirection()).thenReturn(pushDirection);
        when(pushDecision.getRotations()).thenReturn(rotations);

        // move decision
        AiDecision.MoveDecision moveDecision = mock(AiDecision.MoveDecision.class);
        when(moveDecision.getTarget()).thenReturn(moveTarget);

        when(decision.getPushDecision()).thenReturn(pushDecision);
        when(decision.getMoveDecision()).thenReturn(moveDecision);

        return decision;
    }

    private AiDecision mockMoveOnlyDecision(Coordinates moveTarget) {
        AiDecision decision = mock(AiDecision.class);

        AiDecision.MoveDecision moveDecision = mock(AiDecision.MoveDecision.class);
        when(moveDecision.getTarget()).thenReturn(moveTarget);
        when(decision.getMoveDecision()).thenReturn(moveDecision);

        return decision;
    }

    // ---------- Tests ----------

    @Nested
    @DisplayName("Full Turn Execution")
    class FullTurnExecution {

        /**
         * UT-AI-01: AI executes full turn with rotate, push and move
         * Verifies that AI performs rotate, push and move in sequence
         */
        @Test
        @DisplayName("UT-AI-01: AI executes full turn (rotate + push + move)")
        void testAiExecutesFullTurn() {
            // GIVEN
            Coordinates target = game.getPlayer(aiPlayerId).getCurrentPosition();
            when(aiStrategySelector.calculateFullTurn(any(Game.class)))
                    .thenReturn(mockNormalFullTurnDecision(1, Direction.RIGHT, 2, target));

            // WHEN
            aiPlayerService.executeFullTurn(game, aiPlayerId);

            // THEN: rotate called rotations times, then push, then move
            verify(executeRotateTileUseCase, times(2)).execute(eq(aiPlayerId));
            verify(executePushTileUseCase, times(1))
                    .execute(eq(aiPlayerId), any(PushTileCommand.class));
            verify(executeMovePawnUseCase, times(1))
                    .execute(eq(aiPlayerId), any(MovePawnCommand.class));
        }

        /**
         * UT-AI-02: AI rotate, push and move are executed in correct order
         * Verifies execution sequence: rotate before push, push before move
         */
        @Test
        @DisplayName("UT-AI-02: Rotate happens before push, push before move")
        void testPushExecutedBeforeMove() {
            // GIVEN
            Coordinates target = game.getPlayer(aiPlayerId).getCurrentPosition();
            when(aiStrategySelector.calculateFullTurn(any(Game.class)))
                    .thenReturn(mockNormalFullTurnDecision(1, Direction.RIGHT, 1, target));

            // WHEN
            aiPlayerService.executeFullTurn(game, aiPlayerId);

            // THEN: order matters
            InOrder ordered = inOrder(executeRotateTileUseCase, executePushTileUseCase, executeMovePawnUseCase);
            ordered.verify(executeRotateTileUseCase).execute(eq(aiPlayerId));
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
            // GIVEN
            Coordinates target = game.getPlayer(aiPlayerId).getCurrentPosition();
            when(aiStrategySelector.calculateFullTurn(any(Game.class)))
                    .thenReturn(mockNormalFullTurnDecision(1, Direction.RIGHT, 0, target));

            // WHEN
            aiPlayerService.executeFullTurn(game, aiPlayerId);

            // THEN
            ArgumentCaptor<PushTileCommand> pushCaptor = ArgumentCaptor.forClass(PushTileCommand.class);
            verify(executePushTileUseCase).execute(eq(aiPlayerId), pushCaptor.capture());

            PushTileCommand pushCmd = pushCaptor.getValue();
            assertNotNull(pushCmd, "Push command should not be null");
            assertEquals(aiPlayerId, pushCmd.playerId(), "Player ID should match");

            int rows = game.getBoard().getRows();
            int cols = game.getBoard().getCols();
            int maxIndex = Math.max(rows, cols);

            assertTrue(pushCmd.rowOrColIndex() >= 0, "Push index should be non-negative");
            assertTrue(pushCmd.rowOrColIndex() < maxIndex, "Push index should be within board bounds");
            assertNotNull(pushCmd.direction(), "Push direction should not be null");
        }

        /**
         * UT-AI-04: AI move command has valid parameters
         * Verifies move command is well-formed
         */
        @Test
        @DisplayName("UT-AI-04: Move command is valid")
        void testMoveCommandIsValid() {
            // GIVEN
            Coordinates target = game.getPlayer(aiPlayerId).getCurrentPosition();
            when(aiStrategySelector.calculateFullTurn(any(Game.class)))
                    .thenReturn(mockNormalFullTurnDecision(1, Direction.RIGHT, 0, target));

            // WHEN
            aiPlayerService.executeFullTurn(game, aiPlayerId);

            // THEN
            ArgumentCaptor<MovePawnCommand> moveCaptor = ArgumentCaptor.forClass(MovePawnCommand.class);
            verify(executeMovePawnUseCase).execute(eq(aiPlayerId), moveCaptor.capture());

            MovePawnCommand moveCmd = moveCaptor.getValue();
            assertNotNull(moveCmd, "Move command should not be null");
            assertNotNull(moveCmd.playerId(), "Player ID should not be null");
            assertNotNull(moveCmd.targetCoordinates(), "Target coordinates should not be null");
        }

        /**
         * UT-AI-09: AI uses correct player ID
         * Verifies that the used player ID of the AI is correct
         */
        @Test
        @DisplayName("UT-AI-09: AI uses correct player ID")
        void testAiUsesCorrectPlayerId() {
            // GIVEN
            Coordinates target = game.getPlayer(aiPlayerId).getCurrentPosition();
            when(aiStrategySelector.calculateFullTurn(any(Game.class)))
                    .thenReturn(mockNormalFullTurnDecision(1, Direction.RIGHT, 0, target));

            // WHEN
            aiPlayerService.executeFullTurn(game, aiPlayerId);

            // THEN
            ArgumentCaptor<PushTileCommand> pushCaptor = ArgumentCaptor.forClass(PushTileCommand.class);
            ArgumentCaptor<MovePawnCommand> moveCaptor = ArgumentCaptor.forClass(MovePawnCommand.class);

            verify(executePushTileUseCase).execute(eq(aiPlayerId), pushCaptor.capture());
            verify(executeMovePawnUseCase).execute(eq(aiPlayerId), moveCaptor.capture());

            assertEquals(aiPlayerId, pushCaptor.getValue().playerId());
            assertEquals(aiPlayerId, moveCaptor.getValue().playerId());
        }
    }


    @Nested
    @DisplayName("Move Only Execution")
    class MoveOnlyExecution {

        /**
         * UT-AI-05: AI executes move-only action
         * Verifies that AI can perform only move without push
         */
        @Test
        @DisplayName("UT-AI-05: AI executes move only")
        void testAiExecutesMoveOnly() {
            // GIVEN
            Coordinates target = game.getPlayer(aiPlayerId).getCurrentPosition();
            when(aiStrategySelector.calculateMove(any(Game.class)))
                    .thenReturn(mockMoveOnlyDecision(target));

            // WHEN
            aiPlayerService.executeMove(game, aiPlayerId);

            // THEN: only move is executed
            verify(executeMovePawnUseCase, times(1))
                    .execute(eq(aiPlayerId), any(MovePawnCommand.class));
            verify(executePushTileUseCase, never()).execute(any(), any());
            verify(executeRotateTileUseCase, never()).execute(any());
            verify(executeBonusUseCase, never()).executeBeam(anyString(), any());
            verify(executeBonusUseCase, never()).executePushFixed(anyString(), any());
            verify(executeBonusUseCase, never()).executeSwap(anyString(), anyString());
            verify(executeBonusUseCase, never()).executePushTwice(anyString());

        }

        /**
         * UT-AI-06: Move-only command is valid
         * Verifies move command has correct parameters
         */
        @Test
        @DisplayName("UT-AI-06: Move-only command is valid")
        void testMoveOnlyCommandIsValid() {
            // GIVEN
            Coordinates target = game.getPlayer(aiPlayerId).getCurrentPosition();
            when(aiStrategySelector.calculateMove(any(Game.class)))
                    .thenReturn(mockMoveOnlyDecision(target));

            // WHEN
            aiPlayerService.executeMove(game, aiPlayerId);

            // THEN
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
            // GIVEN
            Coordinates target = game.getPlayer(aiPlayerId).getCurrentPosition();
            when(aiStrategySelector.calculateFullTurn(any(Game.class)))
                    .thenReturn(mockNormalFullTurnDecision(1, Direction.RIGHT, 0, target));

            // WHEN
            aiPlayerService.executeFullTurn(game, aiPlayerId);

            // THEN
            ArgumentCaptor<PushTileCommand> pushCaptor = ArgumentCaptor.forClass(PushTileCommand.class);
            verify(executePushTileUseCase).execute(eq(aiPlayerId), pushCaptor.capture());

            PushTileCommand pushCmd = pushCaptor.getValue();
            int rows = game.getBoard().getRows();
            int cols = game.getBoard().getCols();
            int maxIndex = Math.max(rows, cols);

            assertTrue(pushCmd.rowOrColIndex() >= 0, "Push index should be non-negative");
            assertTrue(pushCmd.rowOrColIndex() < maxIndex, "Push index should be within board bounds");
            assertNotNull(pushCmd.direction(), "Push direction should not be null");
        }

        /**
         * UT-AI-08: AI makes valid move decisions
         * Verifies target coordinates are within board bounds
         */
        @Test
        @DisplayName("UT-AI-08: AI makes valid move decisions")
        void testAiMakesValidMoveDecisions() {
            // GIVEN
            Coordinates target = new Coordinates(0, 0);
            when(aiStrategySelector.calculateFullTurn(any(Game.class)))
                    .thenReturn(mockNormalFullTurnDecision(1, Direction.RIGHT, 0, target));

            // WHEN
            aiPlayerService.executeFullTurn(game, aiPlayerId);

            // THEN
            ArgumentCaptor<MovePawnCommand> moveCaptor = ArgumentCaptor.forClass(MovePawnCommand.class);
            verify(executeMovePawnUseCase).execute(eq(aiPlayerId), moveCaptor.capture());

            MovePawnCommand moveCmd = moveCaptor.getValue();
            int rows = game.getBoard().getRows();
            int cols = game.getBoard().getCols();

            assertTrue(moveCmd.targetCoordinates().row() >= 0, "Row coordinate should be non-negative");
            assertTrue(moveCmd.targetCoordinates().column() >= 0, "Column coordinate should be non-negative");
            assertTrue(moveCmd.targetCoordinates().row() < rows, "Row coordinate should be within board bounds");
            assertTrue(moveCmd.targetCoordinates().column() < cols, "Column coordinate should be within board bounds");
        }

        /**
         * UT-AI-10: AI delegates full turn to UseCases
         * Validates if AI delegates full turn to executePushTileUseCase and executeMovePawnUseCase
         */
        @Test
        @DisplayName("AI delegates to use cases")
        void testAiDelegatesToUseCases() {
            // GIVEN
            Coordinates target = game.getPlayer(aiPlayerId).getCurrentPosition();
            when(aiStrategySelector.calculateFullTurn(any(Game.class)))
                    .thenReturn(mockNormalFullTurnDecision(1, Direction.RIGHT, 0, target));

            // WHEN
            aiPlayerService.executeFullTurn(game, aiPlayerId);

            // THEN
            verify(executePushTileUseCase).execute(any(String.class), any(PushTileCommand.class));
            verify(executeMovePawnUseCase).execute(any(String.class), any(MovePawnCommand.class));
        }

        /**
         * UT-AI-11: Commands contain correct player ID
         * Validates if UseCase commands contain the correct plaser ID
         */
        @Test
        @DisplayName("Commands contain correct player ID")
        void testCommandsContainCorrectPlayerId() {
            // GIVEN
            Coordinates target = game.getPlayer(aiPlayerId).getCurrentPosition();
            when(aiStrategySelector.calculateFullTurn(any(Game.class)))
                    .thenReturn(mockNormalFullTurnDecision(1, Direction.RIGHT, 0, target));

            // WHEN
            aiPlayerService.executeFullTurn(game, aiPlayerId);

            // THEN
            ArgumentCaptor<PushTileCommand> pushCaptor = ArgumentCaptor.forClass(PushTileCommand.class);
            ArgumentCaptor<MovePawnCommand> moveCaptor = ArgumentCaptor.forClass(MovePawnCommand.class);

            verify(executePushTileUseCase).execute(eq(aiPlayerId), pushCaptor.capture());
            verify(executeMovePawnUseCase).execute(eq(aiPlayerId), moveCaptor.capture());

            assertEquals(aiPlayerId, pushCaptor.getValue().playerId());
            assertEquals(aiPlayerId, moveCaptor.getValue().playerId());
        }

        /**
         * UT-AI-12: Multiple AI turn work correctly
         * Validates that multiple Turns of an AI work correctly
         */
        @Test
        @DisplayName("Multiple AI turns work correctly")
        void testMultipleAiTurnsWorkCorrectly() {
            // GIVEN
            Coordinates target = game.getPlayer(aiPlayerId).getCurrentPosition();
            when(aiStrategySelector.calculateFullTurn(any(Game.class)))
                    .thenReturn(mockNormalFullTurnDecision(1, Direction.RIGHT, 0, target));

            // WHEN
            aiPlayerService.executeFullTurn(game, aiPlayerId);
            aiPlayerService.executeFullTurn(game, aiPlayerId);

            // THEN
            verify(aiStrategySelector, times(2)).calculateFullTurn(any(Game.class));
            verify(executePushTileUseCase, times(2)).execute(eq(aiPlayerId), any(PushTileCommand.class));
            verify(executeMovePawnUseCase, times(2)).execute(eq(aiPlayerId), any(MovePawnCommand.class));
        }
    }
}
