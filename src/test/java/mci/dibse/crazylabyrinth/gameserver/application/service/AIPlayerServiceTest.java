package mci.dibse.crazylabyrinth.gameserver.application.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.application.ai.AIStrategySelector;
import mci.dibse.crazylabyrinth.gameserver.application.ai.BoardSimulationHelper;
import mci.dibse.crazylabyrinth.gameserver.application.ai.OffensiveMoveCalculator;
import mci.dibse.crazylabyrinth.gameserver.application.command.MovePawnCommand;
import mci.dibse.crazylabyrinth.gameserver.application.command.PushTileCommand;
import mci.dibse.crazylabyrinth.gameserver.application.command.UseBeamCommand;
import mci.dibse.crazylabyrinth.gameserver.application.command.UsePushFixedCommand;
import mci.dibse.crazylabyrinth.gameserver.application.model.AiDecision;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecuteBonusUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecuteMovePawnUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecutePushTileUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecuteRotateTileUseCase;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Board;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.scheduling.TaskScheduler;

import java.time.Instant;

/**
 * Unit tests for AIPlayerService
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
    @Mock private OffensiveMoveCalculator offensiveMoveCalculator;
    @Mock private BoardSimulationHelper boardSimulationHelper;
    @Mock private TaskScheduler taskScheduler;
    @Mock private GameRepositoryPort gameRepository;
    @Mock private PlayerContextService playerContextService;

    private AIPlayerService aiPlayerService;

    @BeforeEach
    void setUp() {
        aiPlayerService = new AIPlayerService(
                aiStrategySelector,
                executePushTileUseCase,
                executeMovePawnUseCase,
                executeRotateTileUseCase,
                executeBonusUseCase,
                offensiveMoveCalculator,
                boardSimulationHelper,
                taskScheduler,
                gameRepository,
                playerContextService,
                1000L, // pushDelayMs
                2000L  // moveDelayMs
        );

        // Default behavior: capture and immediately execute scheduled tasks
        lenient().doAnswer(invocation -> {
            Runnable task = invocation.getArgument(0);
            task.run();
            return null;
        }).when(taskScheduler).schedule(any(Runnable.class), any(Instant.class));

        // Default behavior: validation passes
        lenient().when(gameRepository.getGame()).thenAnswer(invocation -> mock(Game.class));
        lenient().when(playerContextService.isAiControlled(anyString())).thenReturn(true);
        lenient().when(playerContextService.isConnected(anyString())).thenReturn(false);
    }

    // ------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------

    private static AiDecision moveOnly(Coordinates target) {
        return new AiDecision(new AiDecision.MoveDecision(target));
    }

    private static AiDecision pushTwiceTurn(
            int idx1, Direction dir1, int rot1,
            int idx2, Direction dir2, int rot2,
            Coordinates moveTarget
    ) {
        AiDecision.PushDecision first = new AiDecision.PushDecision(idx1, dir1, rot1);
        AiDecision.PushDecision second = new AiDecision.PushDecision(idx2, dir2, rot2);
        AiDecision.BonusDecision bonus = AiDecision.BonusDecision.pushTwice();
        AiDecision.MoveDecision move = new AiDecision.MoveDecision(moveTarget);
        return new AiDecision(first, bonus, second, move);
    }

    private static AiDecision bonusBeamTurn(Coordinates beamTarget, Coordinates moveDecisionTarget) {
        return new AiDecision(
                AiDecision.BonusDecision.beam(beamTarget),
                new AiDecision.MoveDecision(moveDecisionTarget)
        );
    }

    private static AiDecision bonusPushFixedTurn(int index, Direction dir, int rotations, Coordinates moveTarget) {
        return new AiDecision(
                AiDecision.BonusDecision.pushFixed(index, dir, rotations),
                new AiDecision.MoveDecision(moveTarget)
        );
    }

    // ------------------------------------------------------------
    // Tests
    // ------------------------------------------------------------

    @Nested
    @DisplayName("Push Twice Bonus Turn Execution")
    class PushTwiceBonusTurnExecution {

        /**
         * UT-AISERVER-01: AI executes push twice turn in correct sequence
         * Verifies: rotations count, bonus pushTwice happens before move, and exactly two pushes occur.
         */
        @Test
        @DisplayName("UT-AISERVER-01: AI executes push twice turn (rotate + bonus + push + rotate + push + move)")
        void testAiExecutesPushTwiceTurnInCorrectSequence() {
            // GIVEN
            Game game = mock(Game.class);
            Player aiPlayer = mock(Player.class);
            String aiPlayerId = "AI-1";
            Coordinates currentPos = new Coordinates(0, 0);
            Coordinates target = new Coordinates(2, 3);

            when(game.getPlayer(aiPlayerId)).thenReturn(aiPlayer);
            when(aiPlayer.getId()).thenReturn(aiPlayerId);
            when(aiPlayer.getName()).thenReturn("Bot");
            when(aiPlayer.getCurrentPosition()).thenReturn(currentPos);
            when(game.getCurrentPlayer()).thenReturn(aiPlayer);
            when(gameRepository.getGame()).thenReturn(game);

            when(aiStrategySelector.calculateFullTurn(any(Game.class))).thenReturn(
                    pushTwiceTurn(1, Direction.RIGHT, 2, 5, Direction.LEFT, 1, target)
            );

            // WHEN
            aiPlayerService.executeFullTurn(game, aiPlayerId);

            // THEN: rotations count (2 + 1 = 3)
            verify(executeRotateTileUseCase, times(3)).execute(eq(aiPlayerId));

            // THEN: exactly two pushes happen
            verify(executePushTileUseCase, times(2))
                    .execute(eq(aiPlayerId), any(PushTileCommand.class));

            // THEN: order - bonus must happen before the move (and implicitly before end of turn)
            InOrder ordered = inOrder(executeBonusUseCase, executeMovePawnUseCase);
            ordered.verify(executeBonusUseCase).executePushTwice(eq(aiPlayerId));
            ordered.verify(executeMovePawnUseCase).execute(eq(aiPlayerId), any(MovePawnCommand.class));
        }

    }

    @Nested
    @DisplayName("Bonus Turn Execution")
    class BonusTurnExecution {

        /**
         * UT-AISERVER-02: AI executes BEAM bonus and recomputes move afterwards
         * Verifies BEAM is executed and move is recomputed via OffensiveMoveCalculator (no push)
         */
        @Test
        @DisplayName("UT-AISERVER-02: AI executes BEAM bonus and then recomputes move")
        void testAiExecutesBeamBonusAndRecomputesMove() {
            // GIVEN
            Game game = mock(Game.class);
            Board board = mock(Board.class);
            Player player = mock(Player.class);

            String aiPlayerId = "AI-1";
            Coordinates beamTarget = new Coordinates(6, 6);
            Coordinates currentPos = new Coordinates(0, 0);
            Coordinates homePos = new Coordinates(0, 0);

            // service reads updated state after bonus
            when(game.getPlayer(aiPlayerId)).thenReturn(player);
            when(game.getBoard()).thenReturn(board);
            when(game.getCurrentPlayer()).thenReturn(player);
            when(gameRepository.getGame()).thenReturn(game);

            when(player.getId()).thenReturn(aiPlayerId);
            when(player.getName()).thenReturn("Bot");
            when(player.getCurrentPosition()).thenReturn(currentPos);
            when(player.getHomePosition()).thenReturn(homePos);

            // make it go into "all treasures collected" branch
            when(player.getCurrentTarget()).thenReturn(null);

            Coordinates recomputedTarget = new Coordinates(0, 1);
            when(offensiveMoveCalculator.calculateBestMoveWithoutPush(eq(game), eq(board), eq(player), eq(currentPos), eq(homePos)))
                    .thenReturn(recomputedTarget);

            when(aiStrategySelector.calculateFullTurn(any(Game.class)))
                    .thenReturn(bonusBeamTurn(beamTarget, new Coordinates(9, 9))); // should NOT be used

            // WHEN
            aiPlayerService.executeFullTurn(game, aiPlayerId);

            // THEN: beam executed
            verify(executeBonusUseCase, times(1))
                    .executeBeam(eq(aiPlayerId), any(UseBeamCommand.class));

            // move recomputed
            verify(offensiveMoveCalculator, times(1))
                    .calculateBestMoveWithoutPush(eq(game), eq(board), eq(player), eq(currentPos), eq(homePos));

            // move executed
            verify(executeMovePawnUseCase, times(1))
                    .execute(eq(aiPlayerId), any(MovePawnCommand.class));

            // no normal push/rotate in beam flow
            verifyNoInteractions(executePushTileUseCase);
            verifyNoInteractions(executeRotateTileUseCase);
        }

        /**
         * UT-AISERVER-03: AI executes PUSH_FIXED bonus with rotations and then moves to planned target
         * Verifies rotations are executed, then executePushFixed is called, then move is executed.
         */
        @Test
        @DisplayName("UT-AISERVER-03: AI executes PUSH_FIXED bonus (rotate + pushFixed + move)")
        void testAiExecutesPushFixedBonusWithRotationsAndMove() {
            // GIVEN
            Game game = mock(Game.class);
            Player player = mock(Player.class);

            String aiPlayerId = "AI-1";
            Coordinates currentPos = new Coordinates(0, 0);
            Coordinates moveTarget = new Coordinates(3, 3);

            when(game.getPlayer(aiPlayerId)).thenReturn(player);
            when(game.getCurrentPlayer()).thenReturn(player);
            when(gameRepository.getGame()).thenReturn(game);
            when(player.getId()).thenReturn(aiPlayerId);
            when(player.getName()).thenReturn("Bot");
            when(player.getCurrentPosition()).thenReturn(currentPos);

            when(aiStrategySelector.calculateFullTurn(any(Game.class)))
                    .thenReturn(bonusPushFixedTurn(4, Direction.UP, 2, moveTarget));

            // WHEN
            aiPlayerService.executeFullTurn(game, aiPlayerId);

            // THEN: rotate called rotations times
            verify(executeRotateTileUseCase, times(2)).execute(eq(aiPlayerId));

            // push fixed executed
            verify(executeBonusUseCase, times(1))
                    .executePushFixed(eq(aiPlayerId), any(UsePushFixedCommand.class));

            // move executed
            verify(executeMovePawnUseCase, times(1))
                    .execute(eq(aiPlayerId), any(MovePawnCommand.class));

            // no normal push
            verifyNoInteractions(executePushTileUseCase);
        }
    }

    @Nested
    @DisplayName("Move Only Execution")
    class MoveOnlyExecution {

        /**
         * UT-AISERVER-04: AI executes move-only action
         * Verifies that executeMove delegates only to move use case (no push/rotate/bonus).
         */
        @Test
        @DisplayName("UT-AISERVER-04: AI executes move only")
        void testAiExecutesMoveOnly() {
            // GIVEN
            Game game = mock(Game.class);
            String aiPlayerId = "AI-1";
            Coordinates target = new Coordinates(1, 1);

            when(aiStrategySelector.calculateMove(any(Game.class)))
                    .thenReturn(moveOnly(target));

            // WHEN
            aiPlayerService.executeMove(game, aiPlayerId);

            // THEN
            verify(executeMovePawnUseCase, times(1))
                    .execute(eq(aiPlayerId), any(MovePawnCommand.class));

            verifyNoInteractions(executePushTileUseCase);
            verifyNoInteractions(executeRotateTileUseCase);
            verifyNoInteractions(executeBonusUseCase);
        }
    }

    @Nested
    @DisplayName("Early Exit / No-Op Cases")
    class EarlyExitCases {

        /**
         * UT-AISERVER-05: Non-full turn and non-bonus turn does nothing
         * Verifies that no use cases are executed when decision.isFullTurn() is false (and no bonus flags apply).
         */
        @Test
        @DisplayName("UT-AISERVER-05: Non-full turn returns without executing any use cases")
        void testNonFullTurnReturnsWithoutActions() {
            // GIVEN
            Game game = mock(Game.class);
            String aiPlayerId = "AI-1";

            // Any MOVE_ONLY decision is "not full turn" and not bonus/push-twice, and will trigger early return in executeFullTurn().
            AiDecision moveOnlyDecision = moveOnly(new Coordinates(0, 0));
            when(aiStrategySelector.calculateFullTurn(any(Game.class))).thenReturn(moveOnlyDecision);

            // WHEN
            aiPlayerService.executeFullTurn(game, aiPlayerId);

            // THEN: early return -> nothing executed
            verifyNoInteractions(executeRotateTileUseCase);
            verifyNoInteractions(executePushTileUseCase);
            verifyNoInteractions(executeMovePawnUseCase);
            verifyNoInteractions(executeBonusUseCase);
        }
    }
}
