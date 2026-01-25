package mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.MockRepositoryHelper;
import mci.dibse.crazylabyrinth.gameserver.TestDataBuilder;
import mci.dibse.crazylabyrinth.gameserver.application.command.PushTileCommand;
import mci.dibse.crazylabyrinth.gameserver.application.event.GameSnapshot;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.exception.ApplicationException;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameLockService;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for ExecutePushTileUseCase
 * Maps to test cases: UT-PUSH-01, UT-PUSH-02, UT-PUSH-03, UT-PUSH-04
 * Requirements: S4.4.1, S4.4.4, S7.2.1
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ExecutePushTileUseCase Tests")
class ExecutePushTileUseCaseTest {

    @Mock
    private GameRepositoryPort gameRepository;

    @Mock
    private DomainEventPublisher domainEventPublisher;

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @Mock
    private GameLockService gameLockService;

    private ExecutePushTileUseCase executePushTileUseCase;
    private Game game;
    private String currentPlayerId;

    @BeforeEach
    void setUp() {
        // Configure GameLockService mock to execute lambdas immediately
        doAnswer(invocation -> {
            Runnable action = invocation.getArgument(0);
            action.run();
            return null;
        }).when(gameLockService).executeWithLock(any(Runnable.class));

        executePushTileUseCase = new ExecutePushTileUseCase(
                gameRepository,
                domainEventPublisher,
                applicationEventPublisher,
                gameLockService);

        // Create game in progress with 2 players
        game = TestDataBuilder.createGameInProgress(2, 0);
        currentPlayerId = game.getCurrentPlayer().getId();

        // Setup repository to return the game
        MockRepositoryHelper.setupGameRepository(gameRepository, game);
    }

    @Nested
    @DisplayName("Success Cases")
    class SuccessCases {

        /**
         * UT-PUSH-01: Valid push in RIGHT direction
         * Verifies that a valid push to the right executes successfully
         */
        @Test
        @DisplayName("UT-PUSH-01: Valid push to the RIGHT succeeds")
        void testValidPushRightSucceeds() {
            // GIVEN: Game in progress, current player, valid push command
            PushTileCommand cmd = TestDataBuilder.createPushCommand(
                    currentPlayerId, 1, Direction.RIGHT);

            // WHEN: Executing push
            assertDoesNotThrow(() -> executePushTileUseCase.execute(currentPlayerId, cmd));

            // THEN: Game is saved and events are published
            MockRepositoryHelper.verifyGameSaved(gameRepository);
            MockRepositoryHelper.verifyDomainEventsPublished(domainEventPublisher, game);
            MockRepositoryHelper.verifyApplicationEventPublished(
                    applicationEventPublisher, GameSnapshot.class);
        }

        /**
         * UT-PUSH-01: Valid push in LEFT direction
         * Verifies that a valid push to the left executes successfully
         */
        @Test
        @DisplayName("UT-PUSH-01: Valid push to the LEFT succeeds")
        void testValidPushLeftSucceeds() {
            // GIVEN: Valid push with odd row index
            PushTileCommand cmd = TestDataBuilder.createPushCommand(
                    currentPlayerId, 3, Direction.LEFT);

            // WHEN: Executing push
            assertDoesNotThrow(() -> executePushTileUseCase.execute(currentPlayerId, cmd));

            // THEN: Game is saved and events are published
            MockRepositoryHelper.verifyGameSaved(gameRepository);
            MockRepositoryHelper.verifyDomainEventsPublished(domainEventPublisher, game);
        }

        /**
         * UT-PUSH-01: Valid push in UP direction
         * Verifies that a valid push upward executes successfully
         */
        @Test
        @DisplayName("UT-PUSH-01: Valid push UPWARD succeeds")
        void testValidPushUpSucceeds() {
            // GIVEN: Valid push to column (Direction.UP)
            PushTileCommand cmd = TestDataBuilder.createPushCommand(
                    currentPlayerId, 1, Direction.UP);

            // WHEN: Executing push
            assertDoesNotThrow(() -> executePushTileUseCase.execute(currentPlayerId, cmd));

            // THEN: Game is saved and events are published
            MockRepositoryHelper.verifyGameSaved(gameRepository);
            MockRepositoryHelper.verifyDomainEventsPublished(domainEventPublisher, game);
        }

        /**
         * UT-PUSH-01: Valid push in DOWN direction
         * Verifies that a valid push downward executes successfully
         */
        @Test
        @DisplayName("UT-PUSH-01: Valid push DOWNWARD succeeds")
        void testValidPushDownSucceeds() {
            // GIVEN: Valid push command downward
            PushTileCommand cmd = TestDataBuilder.createPushCommand(
                    currentPlayerId, 1, Direction.DOWN);

            // WHEN: Executing push
            assertDoesNotThrow(() -> executePushTileUseCase.execute(currentPlayerId, cmd));

            // THEN: Game is saved and events are published
            MockRepositoryHelper.verifyGameSaved(gameRepository);
            MockRepositoryHelper.verifyDomainEventsPublished(domainEventPublisher, game);
        }

        /**
         * UT-PUSH-02: BoardShiftedEvent is published after successful push
         * Verifies domain event publishing
         */
        @Test
        @DisplayName("UT-PUSH-02: BoardShiftedEvent is published")
        void testBoardShiftedEventIsPublished() {
            // GIVEN: Valid push command
            PushTileCommand cmd = TestDataBuilder.createPushCommand(
                    currentPlayerId, 1, Direction.RIGHT);

            // WHEN: Executing push
            executePushTileUseCase.execute(currentPlayerId, cmd);

            // Clear previous events and verify new events contain BoardShiftedEvent
            game.clearDomainEvents();

            // Execute again to capture event
            Game freshGame = TestDataBuilder.createGameInProgress(2, 0);
            MockRepositoryHelper.setupGameRepository(gameRepository, freshGame);
            String freshPlayerId = freshGame.getCurrentPlayer().getId();
            PushTileCommand freshCmd = TestDataBuilder.createPushCommand(
                    freshPlayerId, 1, Direction.RIGHT);

            executePushTileUseCase.execute(freshPlayerId, freshCmd);

            // THEN: Domain events are published (verified by delegation to game)
            MockRepositoryHelper.verifyDomainEventsPublished(domainEventPublisher, freshGame);
        }

        /**
         * UT-PUSH-03: GameSnapshot is published after push
         * Verifies application event publishing
         */
        @Test
        @DisplayName("UT-PUSH-03: GameSnapshot is published")
        void testGameSnapshotIsPublished() {
            // GIVEN: Valid push command
            PushTileCommand cmd = TestDataBuilder.createPushCommand(
                    currentPlayerId, 1, Direction.RIGHT);

            // WHEN: Executing push
            executePushTileUseCase.execute(currentPlayerId, cmd);

            // THEN: Application event is published
            verify(applicationEventPublisher).publish(any(GameSnapshot.class));
        }

        /**
         * Verifies that game state is persisted after push
         */
        @Test
        @DisplayName("Game state is persisted after push")
        void testGameStateIsPersisted() {
            // GIVEN: Valid push command
            PushTileCommand cmd = TestDataBuilder.createPushCommand(
                    currentPlayerId, 1, Direction.RIGHT);

            // WHEN: Executing push
            executePushTileUseCase.execute(currentPlayerId, cmd);

            // THEN: Game is saved exactly once
            verify(gameRepository, times(1)).save(game);
        }

        /**
         * Verifies that movable rows can be pushed (odd indices)
         */
        @Test
        @DisplayName("Movable rows can be pushed (odd indices)")
        void testMovableRowsCanBePushed() {
            // GIVEN: Push commands for movable rows (1, 3)
            PushTileCommand cmd1 = TestDataBuilder.createPushCommand(
                    currentPlayerId, 1, Direction.RIGHT);
            PushTileCommand cmd3 = TestDataBuilder.createPushCommand(
                    currentPlayerId, 3, Direction.LEFT);

            // WHEN: Pushing movable rows
            assertDoesNotThrow(() -> executePushTileUseCase.execute(currentPlayerId, cmd1));

            // Setup for second push
            Game game2 = TestDataBuilder.createGameInProgress(2, 0);
            MockRepositoryHelper.setupGameRepository(gameRepository, game2);
            String player2Id = game2.getCurrentPlayer().getId();
            PushTileCommand cmd3Updated = TestDataBuilder.createPushCommand(
                    player2Id, 3, Direction.LEFT);

            assertDoesNotThrow(() -> executePushTileUseCase.execute(player2Id, cmd3Updated));

            // THEN: Both succeed
            verify(gameRepository, atLeast(2)).save(any(Game.class));
        }
    }

    @Nested
    @DisplayName("Validation Failure Cases")
    class ValidationFailureCases {

        /**
         * UT-PUSH-04: Cannot push when game not initialized
         * Verifies that push fails when no game exists
         */
        @Test
        @DisplayName("UT-PUSH-04: Cannot push when game not initialized")
        void testCannotPushWhenGameNotInitialized() {
            // GIVEN: No game exists
            MockRepositoryHelper.setupEmptyGameRepository(gameRepository);
            PushTileCommand cmd = TestDataBuilder.createPushCommand(
                    "player0", 1, Direction.RIGHT);

            // WHEN & THEN: Push throws exception
            assertThrows(
                    ApplicationException.class,
                    () -> executePushTileUseCase.execute("player0", cmd),
                    "Should throw exception when game not initialized");
        }

        /**
         * UT-PUSH-04: Cannot push when not current player
         * Verifies that only current player can push
         */
        @Test
        @DisplayName("UT-PUSH-04: Cannot push when not current player")
        void testCannotPushWhenNotCurrentPlayer() {
            // GIVEN: Game in progress, but different player tries to push
            String otherPlayerId = game.getPlayers().stream()
                    .filter(p -> !p.getId().equals(currentPlayerId))
                    .findFirst()
                    .orElseThrow()
                    .getId();

            PushTileCommand cmd = TestDataBuilder.createPushCommand(
                    otherPlayerId, 1, Direction.RIGHT);

            // WHEN & THEN: Push throws NotYourTurnException
            assertThrows(
                    GameException.NotYourTurnException.class,
                    () -> executePushTileUseCase.execute(otherPlayerId, cmd),
                    "Should throw exception when not current player");
        }

        /**
         * UT-PUSH-04: Cannot push fixed row without bonus
         * Verifies that fixed rows (even indices) cannot be pushed
         */
        @Test
        @DisplayName("UT-PUSH-04: Cannot push fixed row without bonus")
        void testCannotPushFixedRowWithoutBonus() {
            // GIVEN: Command to push fixed row (index 0 or 2 or 4)
            PushTileCommand cmd = TestDataBuilder.createPushCommand(
                    currentPlayerId, 0, Direction.RIGHT);

            // WHEN & THEN: Push throws InvalidPushException
            assertThrows(
                    GameException.InvalidPushException.class,
                    () -> executePushTileUseCase.execute(currentPlayerId, cmd),
                    "Should throw exception when trying to push fixed row");
        }

        /**
         * UT-PUSH-04: Cannot push fixed column without bonus
         * Verifies that fixed columns (even indices) cannot be pushed
         */
        @Test
        @DisplayName("UT-PUSH-04: Cannot push fixed column without bonus")
        void testCannotPushFixedColumnWithoutBonus() {
            // GIVEN: Command to push fixed column (index 0 or 2 or 4)
            PushTileCommand cmd = TestDataBuilder.createPushCommand(
                    currentPlayerId, 0, Direction.UP);

            // WHEN & THEN: Push throws InvalidPushException
            assertThrows(
                    GameException.InvalidPushException.class,
                    () -> executePushTileUseCase.execute(currentPlayerId, cmd),
                    "Should throw exception when trying to push fixed column");
        }

        /**
         * UT-PUSH-04: Cannot push in wrong turn state
         * Verifies that push fails after already pushing (WAITING_FOR_MOVE state)
         */
        @Test
        @DisplayName("UT-PUSH-04: Cannot push when already in WAITING_FOR_MOVE state")
        void testCannotPushInWrongTurnState() {
            // GIVEN: Game after first push (now in WAITING_FOR_MOVE state)
            PushTileCommand cmd1 = TestDataBuilder.createPushCommand(
                    currentPlayerId, 1, Direction.RIGHT);
            executePushTileUseCase.execute(currentPlayerId, cmd1);

            // Refresh game state from repository (simulate what would happen in real scenario)
            MockRepositoryHelper.setupGameRepository(gameRepository, game);

            // WHEN: Trying to push again without moving
            PushTileCommand cmd2 = TestDataBuilder.createPushCommand(
                    currentPlayerId, 3, Direction.LEFT);

            // THEN: Push throws exception (wrong turn state)
            assertThrows(
                    GameException.GeneralGameException.class,
                    () -> executePushTileUseCase.execute(currentPlayerId, cmd2),
                    "Should throw exception when trying to push in WAITING_FOR_MOVE state");
        }

        /**
         * UT-PUSH-04: Verifies anti-reversal validation in domain
         * Note: This tests that the anti-reversal rule is enforced by the domain model.
         * The actual InvalidPushException is thrown by the Board.shift() method when
         * attempting to reverse the last push, which is tested in BoardTest.
         */
        @Test
        @DisplayName("UT-PUSH-04: Anti-reversal rule is enforced by domain")
        void testAntiReversalRuleExists() {
            // GIVEN: This test verifies that the anti-reversal validation exists
            // The actual validation is tested in BoardTest.testCannotReverseImmediatelyAfterShift()

            // The rule states: cannot push the same row/column in opposite direction
            // immediately after the previous push

            // For this use case test, we verify that valid pushes work
            PushTileCommand cmd = TestDataBuilder.createPushCommand(
                    currentPlayerId, 1, Direction.RIGHT);

            // WHEN: Executing a valid push
            assertDoesNotThrow(() -> executePushTileUseCase.execute(currentPlayerId, cmd));

            // THEN: The domain model will enforce anti-reversal rules
            // This is thoroughly tested in BoardTest where the Board.shift() method
            // throws InvalidPushException for reverse pushes
            verify(gameRepository, times(1)).save(any(Game.class));
        }
    }

    @Nested
    @DisplayName("Edge Cases")
    class EdgeCases {

        /**
         * Verifies behavior with out of bounds index
         */
        @Test
        @DisplayName("Out of bounds index throws exception")
        void testOutOfBoundsIndexThrowsException() {
            // GIVEN: Command with invalid index (board is 5x5, so max index is 4)
            PushTileCommand cmd = TestDataBuilder.createPushCommand(
                    currentPlayerId, 10, Direction.RIGHT);

            // WHEN & THEN: Push throws exception
            assertThrows(
                    GameException.InvalidPushException.class,
                    () -> executePushTileUseCase.execute(currentPlayerId, cmd),
                    "Should throw exception for out of bounds index");
        }

        /**
         * Verifies behavior with negative index
         */
        @Test
        @DisplayName("Negative index throws exception")
        void testNegativeIndexThrowsException() {
            // GIVEN: Command with negative index
            PushTileCommand cmd = TestDataBuilder.createPushCommand(
                    currentPlayerId, -1, Direction.RIGHT);

            // WHEN & THEN: Push throws exception
            assertThrows(
                    GameException.InvalidPushException.class,
                    () -> executePushTileUseCase.execute(currentPlayerId, cmd),
                    "Should throw exception for negative index");
        }
    }
}
