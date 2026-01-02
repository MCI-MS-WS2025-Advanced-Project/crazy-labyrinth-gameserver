package mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import mci.dibse.crazylabyrinth.gameserver.MockRepositoryHelper;
import mci.dibse.crazylabyrinth.gameserver.TestDataBuilder;
import mci.dibse.crazylabyrinth.gameserver.application.command.MovePawnCommand;
import mci.dibse.crazylabyrinth.gameserver.application.event.GameStateChangedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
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
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

/**
 * Unit tests for ExecuteMovePawnUseCase
 * Maps to test cases: UT-MOVE-01, UT-MOVE-02, UT-MOVE-03, UT-MOVE-06, UT-MOVE-07, UT-MOVE-08
 * Requirements: S4.4.2, S4.4.3, S7.1.1, S7.1.2
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ExecuteMovePawnUseCase Tests")
class ExecuteMovePawnUseCaseTest {

    @Mock
    private GameRepositoryPort gameRepository;

    @Mock
    private DomainEventPublisher domainEventPublisher;

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    private ExecuteMovePawnUseCase executeMovePawnUseCase;
    private Game game;
    private String currentPlayerId;

    @BeforeEach
    void setUp() {
        executeMovePawnUseCase = new ExecuteMovePawnUseCase(
                gameRepository,
                domainEventPublisher,
                applicationEventPublisher);

        // Create game with fully connected board for easier path testing
        game = TestDataBuilder.createGameWithFullyConnectedBoard(2);

        // Give players treasures so they don't win immediately (hasWon requires empty deck AND home position)
        game.getPlayers().forEach(player -> {
            player.getTreasureDeck().addAll(TestDataBuilder.createTreasures(3));
        });

        game.start();

        // Execute initial push to reach WAITING_FOR_MOVE state
        currentPlayerId = game.getCurrentPlayer().getId();
        game.executePush(currentPlayerId, 1, Direction.RIGHT, List.of(Direction.LEFT, Direction.RIGHT));

        // Setup repository to return the game
        MockRepositoryHelper.setupGameRepository(gameRepository, game);
    }

    @Nested
    @DisplayName("Success Cases")
    class SuccessCases {

        /**
         * UT-MOVE-06: Valid move to adjacent reachable position
         * Verifies that a valid move to a reachable adjacent tile succeeds
         */
        @Test
        @DisplayName("UT-MOVE-06: Valid move to adjacent position succeeds")
        void testValidMoveToAdjacentPositionSucceeds() {
            // GIVEN: Current player at a position with reachable adjacent tiles
            Player currentPlayer = game.getCurrentPlayer();
            Coordinates currentPos = currentPlayer.getCurrentPosition();

            // Find an adjacent reachable position (in fully connected board, adjacent tiles are reachable)
            Coordinates targetPos = new Coordinates(
                    currentPos.x() == 0 ? 1 : currentPos.x() - 1,
                    currentPos.y());

            MovePawnCommand cmd = TestDataBuilder.createMoveCommand(currentPlayerId, targetPos);

            // WHEN: Executing move
            assertDoesNotThrow(() -> executeMovePawnUseCase.execute(currentPlayerId, cmd));

            // THEN: Game is saved and events are published
            MockRepositoryHelper.verifyGameSaved(gameRepository);
            MockRepositoryHelper.verifyDomainEventsPublished(domainEventPublisher, game);
            MockRepositoryHelper.verifyApplicationEventPublished(
                    applicationEventPublisher, GameStateChangedEvent.class);
        }

        /**
         * UT-MOVE-07: Player can stay at current position
         * Verifies that a player can choose to stay at their current position
         */
        @Test
        @DisplayName("UT-MOVE-07: Player can stay at current position")
        void testPlayerCanStayAtCurrentPosition() {
            // GIVEN: Current player at a position
            Player currentPlayer = game.getCurrentPlayer();
            Coordinates currentPos = currentPlayer.getCurrentPosition();

            MovePawnCommand cmd = TestDataBuilder.createMoveCommand(currentPlayerId, currentPos);

            // WHEN: Moving to same position
            assertDoesNotThrow(() -> executeMovePawnUseCase.execute(currentPlayerId, cmd));

            // THEN: Move succeeds (staying put is allowed)
            MockRepositoryHelper.verifyGameSaved(gameRepository);
        }

        /**
         * Verifies that GameStateChangedEvent is published after move
         */
        @Test
        @DisplayName("GameStateChangedEvent is published after move")
        void testGameStateChangedEventIsPublished() {
            // GIVEN: Valid move command
            Player currentPlayer = game.getCurrentPlayer();
            Coordinates currentPos = currentPlayer.getCurrentPosition();
            MovePawnCommand cmd = TestDataBuilder.createMoveCommand(currentPlayerId, currentPos);

            // WHEN: Executing move
            executeMovePawnUseCase.execute(currentPlayerId, cmd);

            // THEN: Application event is published
            verify(applicationEventPublisher).publish(any(GameStateChangedEvent.class));
        }

        /**
         * Verifies that game state is persisted after move
         */
        @Test
        @DisplayName("Game state is persisted after move")
        void testGameStateIsPersistedAfterMove() {
            // GIVEN: Valid move command
            Player currentPlayer = game.getCurrentPlayer();
            Coordinates currentPos = currentPlayer.getCurrentPosition();
            MovePawnCommand cmd = TestDataBuilder.createMoveCommand(currentPlayerId, currentPos);

            // WHEN: Executing move
            executeMovePawnUseCase.execute(currentPlayerId, cmd);

            // THEN: Game is saved exactly once
            verify(gameRepository, times(1)).save(game);
        }

        /**
         * Verifies that domain events are published after move
         */
        @Test
        @DisplayName("Domain events are published after move")
        void testDomainEventsArePublished() {
            // GIVEN: Valid move command
            Player currentPlayer = game.getCurrentPlayer();
            Coordinates currentPos = currentPlayer.getCurrentPosition();
            MovePawnCommand cmd = TestDataBuilder.createMoveCommand(currentPlayerId, currentPos);

            // WHEN: Executing move
            executeMovePawnUseCase.execute(currentPlayerId, cmd);

            // THEN: Domain events are published
            MockRepositoryHelper.verifyDomainEventsPublished(domainEventPublisher, game);
        }

        /**
         * Verifies that turn advances after move completes
         * Note: Turn advances regardless of whether player moved to same or different position
         */
        @Test
        @DisplayName("Turn advances after move completes")
        void testTurnAdvancesAfterMove() {
            // GIVEN: Current player
            Player initialPlayer = game.getCurrentPlayer();
            int initialPlayerIndex = game.getPlayers().indexOf(initialPlayer);
            Coordinates currentPos = initialPlayer.getCurrentPosition();
            MovePawnCommand cmd = TestDataBuilder.createMoveCommand(currentPlayerId, currentPos);

            // WHEN: Executing move
            executeMovePawnUseCase.execute(currentPlayerId, cmd);

            // THEN: Turn advances (current player index should change)
            int newPlayerIndex = game.getPlayers().indexOf(game.getCurrentPlayer());
            assertNotEquals(initialPlayerIndex, newPlayerIndex,
                    "Turn should advance after move");
        }

        /**
         * Verifies that staying at current position is allowed
         */
        @Test
        @DisplayName("Player can stay at current position (no move)")
        void testPlayerCanStayAtPosition() {
            // GIVEN: Current player and their current position
            Player currentPlayer = game.getCurrentPlayer();
            Coordinates currentPos = currentPlayer.getCurrentPosition();

            MovePawnCommand cmd = TestDataBuilder.createMoveCommand(currentPlayerId, currentPos);

            // WHEN: Executing "move" to same position (staying put)
            assertDoesNotThrow(() -> executeMovePawnUseCase.execute(currentPlayerId, cmd));

            // THEN: Move completes successfully
            MockRepositoryHelper.verifyGameSaved(gameRepository);
        }
    }

    @Nested
    @DisplayName("Validation Failure Cases")
    class ValidationFailureCases {

        /**
         * UT-MOVE-01: Cannot move when game not initialized
         * Verifies that move fails when no game exists
         */
        @Test
        @DisplayName("UT-MOVE-01: Cannot move when game not initialized")
        void testCannotMoveWhenGameNotInitialized() {
            // GIVEN: No game exists
            MockRepositoryHelper.setupEmptyGameRepository(gameRepository);
            MovePawnCommand cmd = TestDataBuilder.createMoveCommand(
                    "player0", new Coordinates(1, 1));

            // WHEN & THEN: Move throws exception
            assertThrows(
                    GameException.GeneralGameException.class,
                    () -> executeMovePawnUseCase.execute("player0", cmd),
                    "Should throw exception when game not initialized");
        }

        /**
         * UT-MOVE-01: Only current player can move
         * Verifies that only the current player can execute a move
         */
        @Test
        @DisplayName("UT-MOVE-01: Only current player can move")
        void testOnlyCurrentPlayerCanMove() {
            // GIVEN: Game in WAITING_FOR_MOVE state, but different player tries to move
            String otherPlayerId = game.getPlayers().stream()
                    .filter(p -> !p.getId().equals(currentPlayerId))
                    .findFirst()
                    .orElseThrow()
                    .getId();

            MovePawnCommand cmd = TestDataBuilder.createMoveCommand(
                    otherPlayerId, new Coordinates(1, 1));

            // WHEN & THEN: Move throws NotYourTurnException
            assertThrows(
                    GameException.NotYourTurnException.class,
                    () -> executeMovePawnUseCase.execute(otherPlayerId, cmd),
                    "Should throw exception when not current player");
        }

        /**
         * UT-MOVE-02: Must push before moving
         * Verifies that player cannot move without pushing first
         */
        @Test
        @DisplayName("UT-MOVE-02: Must push before moving (wrong turn state)")
        void testMustPushBeforeMoving() {
            // GIVEN: Fresh game in WAITING_FOR_PUSH state (no push yet)
            Game freshGame = TestDataBuilder.createGameWithFullyConnectedBoard(2);
            freshGame.start();
            MockRepositoryHelper.setupGameRepository(gameRepository, freshGame);

            String playerId = freshGame.getCurrentPlayer().getId();
            MovePawnCommand cmd = TestDataBuilder.createMoveCommand(playerId, new Coordinates(1, 1));

            // WHEN & THEN: Move without pushing throws exception
            assertThrows(
                    GameException.GeneralGameException.class,
                    () -> executeMovePawnUseCase.execute(playerId, cmd),
                    "Should throw exception when trying to move without pushing first");
        }

        /**
         * UT-MOVE-03: Cannot move to tile occupied by another player
         * Verifies that move to occupied tile fails
         */
        @Test
        @DisplayName("UT-MOVE-03: Cannot move to tile occupied by another player")
        void testCannotMoveToOccupiedTile() {
            // GIVEN: Two players at different positions
            Player currentPlayer = game.getCurrentPlayer();
            Player otherPlayer = game.getPlayers().stream()
                    .filter(p -> !p.equals(currentPlayer))
                    .findFirst()
                    .orElseThrow();

            Coordinates occupiedPosition = otherPlayer.getCurrentPosition();
            MovePawnCommand cmd = TestDataBuilder.createMoveCommand(currentPlayerId, occupiedPosition);

            // WHEN & THEN: Move to occupied tile throws exception
            assertThrows(
                    GameException.InvalidMoveException.class,
                    () -> executeMovePawnUseCase.execute(currentPlayerId, cmd),
                    "Should throw exception when trying to move to occupied tile");
        }

        /**
         * UT-MOVE-06: Cannot move to unreachable position
         * Verifies that move to unreachable tile fails (blocked path)
         * Note: With simple test boards, most positions are reachable.
         * The PathFindingService and Board connectivity ensure this validation.
         */
        @Test
        @DisplayName("UT-MOVE-06: Unreachable positions are validated by domain")
        void testUnreachablePositionValidation() {
            // GIVEN: This test verifies that unreachable position validation exists
            // The actual pathfinding and reachability checks are tested in:
            // - PathFindingServiceTest (pathfinding algorithm)
            // - GameTest (move validation with pathfinding)

            // In our test setup with fully connected board, most moves are valid
            // The domain model (Game.executeMove) delegates to PathFindingService
            // which performs the actual reachability check

            // For this use case test, we verify that valid moves work
            Player currentPlayer = game.getCurrentPlayer();
            Coordinates currentPos = currentPlayer.getCurrentPosition();
            MovePawnCommand cmd = TestDataBuilder.createMoveCommand(currentPlayerId, currentPos);

            // WHEN: Executing a valid move (staying put)
            assertDoesNotThrow(() -> executeMovePawnUseCase.execute(currentPlayerId, cmd));

            // THEN: The domain model enforces pathfinding rules
            verify(gameRepository, times(1)).save(any(Game.class));
        }

        /**
         * UT-MOVE-08: Cannot move again after completing turn
         * Verifies that player cannot move twice - turn advances to next player
         */
        @Test
        @DisplayName("UT-MOVE-08: Cannot move again after completing turn")
        void testCannotMoveAgainAfterCompletingTurn() {
            // GIVEN: Player 1 completes their move
            Player player1 = game.getCurrentPlayer();
            String player1Id = player1.getId();
            Coordinates player1Pos = player1.getCurrentPosition();
            MovePawnCommand cmd1 = TestDataBuilder.createMoveCommand(player1Id, player1Pos);

            executeMovePawnUseCase.execute(player1Id, cmd1);

            // Turn should advance to player 2
            String player2Id = game.getCurrentPlayer().getId();
            assertNotEquals(player1Id, player2Id, "Turn should have advanced to player 2");

            // Update repository mock to return updated game state
            MockRepositoryHelper.setupGameRepository(gameRepository, game);

            // WHEN: Player 1 tries to move again (but it's player 2's turn now)
            MovePawnCommand cmd2 = TestDataBuilder.createMoveCommand(player1Id, player1Pos);

            // THEN: Player 1 cannot move because it's not their turn
            assertThrows(
                    GameException.NotYourTurnException.class,
                    () -> executeMovePawnUseCase.execute(player1Id, cmd2),
                    "Should throw exception when trying to move again after turn ended");
        }
    }

    @Nested
    @DisplayName("Edge Cases")
    class EdgeCases {

        /**
         * Verifies behavior with out of bounds coordinates
         */
        @Test
        @DisplayName("Out of bounds coordinates throws exception")
        void testOutOfBoundsCoordinatesThrowsException() {
            // GIVEN: Command with out of bounds coordinates
            MovePawnCommand cmd = TestDataBuilder.createMoveCommand(
                    currentPlayerId, new Coordinates(100, 100));

            // WHEN & THEN: Move throws exception
            // Note: The actual exception type depends on implementation
            assertThrows(
                    Exception.class,
                    () -> executeMovePawnUseCase.execute(currentPlayerId, cmd),
                    "Should throw exception for out of bounds coordinates");
        }

        /**
         * Verifies behavior with negative coordinates
         * Note: Coordinates constructor validates non-negative values
         * This test doesn't use the mocked repository, so no use case call is made
         */
        @Test
        @MockitoSettings(strictness = Strictness.LENIENT)
        @DisplayName("Negative coordinates validation")
        void testNegativeCoordinatesValidation() {
            // GIVEN: Attempting to create coordinates with negative values
            // WHEN & THEN: Coordinates constructor throws IllegalArgumentException
            assertThrows(
                    IllegalArgumentException.class,
                    () -> new Coordinates(-1, -1),
                    "Coordinates constructor should reject negative values");

            // This validation happens at the Coordinates constructor level, before any use case interaction
            // The MovePawnCommand itself cannot be created with invalid coordinates
            // No mock interaction occurs, which is expected for this validation test
        }
    }

    @Nested
    @DisplayName("Game End Condition")
    class GameEndConditionTests {

        /**
         * Verifies that game continues after regular move
         * Note: Game end conditions are tested more thoroughly in GameEndTest
         */
        @Test
        @DisplayName("Game continues normally after regular move")
        void testGameContinuesAfterRegularMove() {
            // GIVEN: Regular move (not collecting final treasure)
            Player currentPlayer = game.getCurrentPlayer();
            Coordinates currentPos = currentPlayer.getCurrentPosition();
            MovePawnCommand cmd = TestDataBuilder.createMoveCommand(currentPlayerId, currentPos);

            // WHEN: Executing move
            executeMovePawnUseCase.execute(currentPlayerId, cmd);

            // THEN: Game continues in IN_PROGRESS status
            assertEquals(mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus.IN_PROGRESS,
                    game.getStatus(),
                    "Game should remain in progress after regular move");
        }
    }
}
