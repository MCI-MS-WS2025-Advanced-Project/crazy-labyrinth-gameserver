package mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.MockRepositoryHelper;
import mci.dibse.crazylabyrinth.gameserver.TestDataBuilder;
import mci.dibse.crazylabyrinth.gameserver.application.event.GameSnapshot;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.exception.ApplicationException;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameLockService;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for ExecuteRotateTileUseCase
 * Maps to test cases: UT-ROTATE-01, UT-ROTATE-02, UT-ROTATE-03, UT-ROTATE-04
 * Requirements: S4.4.2, S7.2.1
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ExecuteRotateTileUseCase Tests")
class ExecuteRotateTileUseCaseTest {

    @Mock
    private GameRepositoryPort gameRepository;

    @Mock
    private DomainEventPublisher domainEventPublisher;

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @Mock
    private GameLockService gameLockService;

    private ExecuteRotateTileUseCase executeRotateTileUseCase;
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

        executeRotateTileUseCase = new ExecuteRotateTileUseCase(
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
         * UT-ROTATE-01: Valid tile rotation executes successfully
         * Verifies that a valid rotation executes successfully
         */
        @Test
        @DisplayName("UT-ROTATE-01: Valid tile rotation succeeds")
        void testValidRotationSucceeds() {
            // GIVEN: Game in progress, current player

            // WHEN: Executing rotation
            assertDoesNotThrow(() -> executeRotateTileUseCase.execute(currentPlayerId));

            // THEN: Game is saved and events are published
            MockRepositoryHelper.verifyGameSaved(gameRepository);
            MockRepositoryHelper.verifyDomainEventsPublished(domainEventPublisher, game);
            MockRepositoryHelper.verifyApplicationEventPublished(
                    applicationEventPublisher, GameSnapshot.class);
        }

        /**
         * UT-ROTATE-02: Multiple rotations can be executed before pushing
         * Verifies that player can rotate spare tile multiple times
         */
        @Test
        @DisplayName("UT-ROTATE-02: Multiple rotations before push succeed")
        void testMultipleRotationsSucceed() {
            // GIVEN: Game in progress, current player

            // WHEN: Executing multiple rotations
            assertDoesNotThrow(() -> executeRotateTileUseCase.execute(currentPlayerId));
            assertDoesNotThrow(() -> executeRotateTileUseCase.execute(currentPlayerId));
            assertDoesNotThrow(() -> executeRotateTileUseCase.execute(currentPlayerId));
            assertDoesNotThrow(() -> executeRotateTileUseCase.execute(currentPlayerId));

            // THEN: All rotations succeed (4 rotations = full circle back to original)
            verify(gameRepository, times(4)).save(game);
        }

        /**
         * UT-ROTATE-03: TileRotatedEvent is published after rotation
         * Verifies domain event publishing
         */
        @Test
        @DisplayName("UT-ROTATE-03: TileRotatedEvent is published")
        void testTileRotatedEventIsPublished() {
            // GIVEN: Valid rotation request

            // WHEN: Executing rotation
            executeRotateTileUseCase.execute(currentPlayerId);

            // THEN: Domain events are published (verified by delegation to game)
            MockRepositoryHelper.verifyDomainEventsPublished(domainEventPublisher, game);
        }

        /**
         * UT-ROTATE-04: GameSnapshot is published after rotation
         * Verifies application event publishing
         */
        @Test
        @DisplayName("UT-ROTATE-04: GameSnapshot is published")
        void testGameSnapshotIsPublished() {
            // GIVEN: Valid rotation request

            // WHEN: Executing rotation
            executeRotateTileUseCase.execute(currentPlayerId);

            // THEN: Application event is published
            verify(applicationEventPublisher).publish(any(GameSnapshot.class));
        }

        /**
         * Verifies that game state is persisted after rotation
         */
        @Test
        @DisplayName("Game state is persisted after rotation")
        void testGameStateIsPersisted() {
            // GIVEN: Valid rotation request

            // WHEN: Executing rotation
            executeRotateTileUseCase.execute(currentPlayerId);

            // THEN: Game is saved exactly once
            verify(gameRepository, times(1)).save(game);
        }
    }

    @Nested
    @DisplayName("Validation Failure Cases")
    class ValidationFailureCases {

        /**
         * UT-ROTATE-05: Cannot rotate when game not initialized
         * Verifies that rotation fails when no game exists
         */
        @Test
        @DisplayName("UT-ROTATE-05: Cannot rotate when game not initialized")
        void testCannotRotateWhenGameNotInitialized() {
            // GIVEN: No game exists
            MockRepositoryHelper.setupEmptyGameRepository(gameRepository);

            // WHEN & THEN: Rotation throws exception
            assertThrows(
                    ApplicationException.class,
                    () -> executeRotateTileUseCase.execute("player0"),
                    "Should throw exception when game not initialized");
        }

        /**
         * UT-ROTATE-06: Cannot rotate when not current player
         * Verifies that only current player can rotate
         */
        @Test
        @DisplayName("UT-ROTATE-06: Cannot rotate when not current player")
        void testCannotRotateWhenNotCurrentPlayer() {
            // GIVEN: Game in progress, but different player tries to rotate
            String otherPlayerId = game.getPlayers().stream()
                    .filter(p -> !p.getId().equals(currentPlayerId))
                    .findFirst()
                    .orElseThrow()
                    .getId();

            // WHEN & THEN: Rotation throws NotYourTurnException
            assertThrows(
                    GameException.NotYourTurnException.class,
                    () -> executeRotateTileUseCase.execute(otherPlayerId),
                    "Should throw exception when not current player");
        }

        /**
         * UT-ROTATE-07: Cannot rotate when in wrong turn state
         * Verifies that rotation fails after pushing (WAITING_FOR_MOVE state)
         */
        @Test
        @DisplayName("UT-ROTATE-07: Cannot rotate when in WAITING_FOR_MOVE state")
        void testCannotRotateInWrongTurnState() {
            // GIVEN: Game after push (now in WAITING_FOR_MOVE state)
            var pushCmd = TestDataBuilder.createPushCommand(
                    currentPlayerId, 1, mci.dibse.crazylabyrinth.gameserver.domain.model.enums.Direction.RIGHT);
            game.executePush(currentPlayerId, pushCmd.rowOrColIndex(), pushCmd.direction());

            // Refresh game state from repository
            MockRepositoryHelper.setupGameRepository(gameRepository, game);

            // WHEN: Trying to rotate after pushing
            // THEN: Rotation throws exception (wrong turn state)
            assertThrows(
                    GameException.GeneralGameException.class,
                    () -> executeRotateTileUseCase.execute(currentPlayerId),
                    "Should throw exception when trying to rotate in WAITING_FOR_MOVE state");
        }
    }

    @Nested
    @DisplayName("Edge Cases")
    class EdgeCases {

        /**
         * Verifies behavior with null player ID
         */
        @Test
        @DisplayName("Null player ID throws exception")
        void testNullPlayerIdThrowsException() {
            // GIVEN: Null player ID

            // WHEN & THEN: Rotation throws exception
            assertThrows(
                    Exception.class,
                    () -> executeRotateTileUseCase.execute(null),
                    "Should throw exception for null player ID");
        }

        /**
         * Verifies behavior with unknown player ID
         */
        @Test
        @DisplayName("Unknown player ID throws exception")
        void testUnknownPlayerIdThrowsException() {
            // GIVEN: Unknown player ID
            String unknownPlayerId = "unknown-player-999";

            // WHEN & THEN: Rotation throws exception
            assertThrows(
                    GameException.class,
                    () -> executeRotateTileUseCase.execute(unknownPlayerId),
                    "Should throw exception for unknown player ID");
        }
    }
}
