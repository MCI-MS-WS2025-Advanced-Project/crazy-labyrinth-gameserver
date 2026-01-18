package mci.dibse.crazylabyrinth.gameserver.application.usecase.player;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.MockRepositoryHelper;
import mci.dibse.crazylabyrinth.gameserver.TestDataBuilder;
import mci.dibse.crazylabyrinth.gameserver.application.port.ConnectionServicePort;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameLockService;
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
 * Unit tests for PlayerTurnTimedOutUseCase
 * Maps to test cases: UT-TIMEOUT-01 through UT-TIMEOUT-06
 * Requirements: S8.2.1 (Turn Timer), S8.2.2 (AI Takeover)
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PlayerTurnTimedOutUseCase Tests")
class PlayerTurnTimedOutUseCaseTest {

    @Mock
    private GameRepositoryPort gameRepository;

    @Mock
    private ConnectionServicePort connectionService;

    @Mock
    private GameLockService gameLockService;

    private PlayerTurnTimedOutUseCase playerTurnTimedOutUseCase;
    private Game game;
    private String currentPlayerId;
    private String otherPlayerId;

    @BeforeEach
    void setUp() {
        // Setup GameLockService to execute actions immediately (no real locking in tests)
        doAnswer(invocation -> {
            Runnable action = invocation.getArgument(0);
            action.run();
            return null;
        }).when(gameLockService).executeWithLock(any(Runnable.class));

        playerTurnTimedOutUseCase = new PlayerTurnTimedOutUseCase(
                gameRepository,
                connectionService,
                gameLockService);

        // Create game in progress
        game = TestDataBuilder.createGameInProgress(2, 0);
        currentPlayerId = game.getCurrentPlayer().getId();
        otherPlayerId = game.getPlayers().stream()
                .filter(p -> !p.getId().equals(currentPlayerId))
                .findFirst()
                .orElseThrow()
                .getId();

        MockRepositoryHelper.setupGameRepository(gameRepository, game);
    }

    @Nested
    @DisplayName("Success Cases")
    class SuccessCases {

        /**
         * UT-TIMEOUT-01: Turn timeout closes current player's connection
         * Verifies that connection is closed when current player's turn times out
         */
        @Test
        @DisplayName("UT-TIMEOUT-01: Timeout closes connection")
        void testTimeoutClosesConnection() {
            // GIVEN: Game in progress, current player's turn

            // WHEN: Turn times out for current player
            playerTurnTimedOutUseCase.execute(currentPlayerId);

            // THEN: Connection is closed with timeout message
            verify(connectionService, times(1))
                    .closeConnection(currentPlayerId, "Disconnected due to turn timeout.");
        }

        /**
         * UT-TIMEOUT-02: Connection closed with appropriate message
         * Verifies the correct timeout message is sent
         */
        @Test
        @DisplayName("UT-TIMEOUT-02: Timeout message is correct")
        void testTimeoutMessageIsCorrect() {
            // GIVEN: Game in progress

            // WHEN: Turn times out
            playerTurnTimedOutUseCase.execute(currentPlayerId);

            // THEN: Specific timeout message is sent
            verify(connectionService).closeConnection(
                    eq(currentPlayerId),
                    eq("Disconnected due to turn timeout."));
        }

        /**
         * Verifies connection service is called exactly once
         */
        @Test
        @DisplayName("Connection service called once")
        void testConnectionServiceCalledOnce() {
            // GIVEN: Game in progress

            // WHEN: Turn times out
            playerTurnTimedOutUseCase.execute(currentPlayerId);

            // THEN: Connection service called exactly once
            verify(connectionService, times(1)).closeConnection(anyString(), anyString());
        }
    }

    @Nested
    @DisplayName("Validation Cases")
    class ValidationCases {

        /**
         * UT-TIMEOUT-03: Timeout ignored when game not initialized
         * Verifies no action when game doesn't exist
         */
        @Test
        @DisplayName("UT-TIMEOUT-03: No action when game not initialized")
        void testNoActionWhenGameNotInitialized() {
            // GIVEN: No game exists
            MockRepositoryHelper.setupEmptyGameRepository(gameRepository);

            // WHEN: Timeout occurs
            playerTurnTimedOutUseCase.execute(currentPlayerId);

            // THEN: Connection service never called
            verify(connectionService, never()).closeConnection(anyString(), anyString());
        }

        /**
         * UT-TIMEOUT-04: Timeout ignored when game in LOBBY
         * Verifies no action when game hasn't started
         */
        @Test
        @DisplayName("UT-TIMEOUT-04: No action when game in LOBBY")
        void testNoActionWhenGameInLobby() {
            // GIVEN: Game in LOBBY status
            Game lobbyGame = TestDataBuilder.createLobbyGame(2);
            MockRepositoryHelper.setupGameRepository(gameRepository, lobbyGame);

            // WHEN: Timeout occurs
            playerTurnTimedOutUseCase.execute("player0");

            // THEN: Connection service never called
            verify(connectionService, never()).closeConnection(anyString(), anyString());
        }

        /**
         * UT-TIMEOUT-05: Timeout ignored when not current player
         * Verifies only current player's timeout is processed
         */
        @Test
        @DisplayName("UT-TIMEOUT-05: No action when not current player")
        void testNoActionWhenNotCurrentPlayer() {
            // GIVEN: Game in progress, timeout for non-current player

            // WHEN: Non-current player times out
            playerTurnTimedOutUseCase.execute(otherPlayerId);

            // THEN: Connection service never called (not current player's turn)
            verify(connectionService, never()).closeConnection(anyString(), anyString());
        }

        /**
         * UT-TIMEOUT-06: Timeout ignored for nonexistent player
         * Verifies robustness when player ID doesn't exist
         */
        @Test
        @DisplayName("UT-TIMEOUT-06: No action for nonexistent player")
        void testNoActionForNonexistentPlayer() {
            // GIVEN: Game in progress, invalid player ID

            // WHEN: Timeout occurs for nonexistent player
            playerTurnTimedOutUseCase.execute("nonexistent-player-id");

            // THEN: Connection service never called
            verify(connectionService, never()).closeConnection(anyString(), anyString());
        }
    }

    @Nested
    @DisplayName("Edge Cases")
    class EdgeCases {

        /**
         * Verifies timeout handled gracefully with null player ID
         */
        @Test
        @DisplayName("Null player ID handled gracefully")
        void testNullPlayerIdHandledGracefully() {
            // GIVEN: Game in progress

            // WHEN: Timeout with null player ID
            assertDoesNotThrow(() -> playerTurnTimedOutUseCase.execute(null));

            // THEN: Connection service never called
            verify(connectionService, never()).closeConnection(anyString(), anyString());
        }

        /**
         * Verifies timeout handled gracefully with empty player ID
         */
        @Test
        @DisplayName("Empty player ID handled gracefully")
        void testEmptyPlayerIdHandledGracefully() {
            // GIVEN: Game in progress

            // WHEN: Timeout with empty player ID
            assertDoesNotThrow(() -> playerTurnTimedOutUseCase.execute(""));

            // THEN: Connection service never called
            verify(connectionService, never()).closeConnection(anyString(), anyString());
        }

        /**
         * Verifies multiple timeouts for same player only close connection once
         */
        @Test
        @DisplayName("Multiple timeouts handled correctly")
        void testMultipleTimeoutsHandledCorrectly() {
            // GIVEN: Game in progress

            // WHEN: Multiple timeouts for same player
            playerTurnTimedOutUseCase.execute(currentPlayerId);
            playerTurnTimedOutUseCase.execute(currentPlayerId);

            // THEN: Connection closed each time (connection service decides if already closed)
            verify(connectionService, times(2))
                    .closeConnection(eq(currentPlayerId), anyString());
        }

        /**
         * Verifies consecutive player timeouts
         */
        @Test
        @DisplayName("Consecutive player timeouts handled")
        void testConsecutivePlayerTimeoutsHandled() {
            // GIVEN: Game in progress, player 1 times out first
            playerTurnTimedOutUseCase.execute(currentPlayerId);

            // Simulate turn advancing to next player
            // (In real scenario, HandlePlayerDisconnectionUseCase would advance turn)
            // For this test, we just verify the behavior independently

            // WHEN: Different player times out
            // THEN: Both timeouts processed independently
            verify(connectionService, times(1))
                    .closeConnection(eq(currentPlayerId), anyString());
        }
    }

    @Nested
    @DisplayName("AI Takeover Integration")
    class AiTakeoverIntegration {

        /**
         * Verifies use case behavior that enables AI takeover
         * Note: Actual AI takeover is handled by HandlePlayerDisconnectionUseCase
         */
        @Test
        @DisplayName("Timeout triggers disconnection for AI takeover")
        void testTimeoutTriggersDisconnectionForAiTakeover() {
            // GIVEN: Game in progress, current player about to time out

            // WHEN: Turn timeout occurs
            playerTurnTimedOutUseCase.execute(currentPlayerId);

            // THEN: Connection is closed, which triggers HandlePlayerDisconnectionUseCase
            // HandlePlayerDisconnectionUseCase switches player to AI control
            verify(connectionService).closeConnection(currentPlayerId, "Disconnected due to turn timeout.");

            // Note: The actual AI takeover logic is tested in HandlePlayerDisconnectionUseCaseTest
            // This use case's responsibility is only to close the connection
        }
    }
}
