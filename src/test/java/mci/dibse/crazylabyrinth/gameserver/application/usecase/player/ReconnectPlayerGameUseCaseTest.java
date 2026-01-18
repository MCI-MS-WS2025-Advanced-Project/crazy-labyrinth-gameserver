package mci.dibse.crazylabyrinth.gameserver.application.usecase.player;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.MockRepositoryHelper;
import mci.dibse.crazylabyrinth.gameserver.TestDataBuilder;
import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerConnectedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerInfoChangedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerReconnectedToGameEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.exception.ApplicationException;
import mci.dibse.crazylabyrinth.gameserver.application.exception.PlayerNotFoundException;
import mci.dibse.crazylabyrinth.gameserver.application.port.ConnectionTimeoutPort;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameLockService;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerContextService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/**
 * Unit tests for ReconnectPlayerGameUseCase
 * Tests player reconnection with identifier tokens
 * Maps to test cases: UT-RECON-01 through UT-RECON-09
 * Requirements: S7.4.1 (Player Reconnection)
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("ReconnectPlayerGameUseCase Tests")
class ReconnectPlayerGameUseCaseTest {

    @Mock
    private GameRepositoryPort gameRepository;

    @Mock
    private PlayerContextService playerContextService;

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @Mock
    private ConnectionTimeoutPort connectionTimeoutPort;

    @Mock
    private GameLockService gameLockService;

    private ReconnectPlayerGameUseCase reconnectPlayerGameUseCase;

    private Game game;
    private String playerId;
    private String token;

    @BeforeEach
    void setUp() {
        // Mock both Runnable and Supplier versions of executeWithLock
        doAnswer(invocation -> {
            Runnable action = invocation.getArgument(0);
            action.run();
            return null;
        }).when(gameLockService).executeWithLock(any(Runnable.class));

        doAnswer(invocation -> {
            java.util.function.Supplier<?> action = invocation.getArgument(0);
            return action.get();
        }).when(gameLockService).executeWithLock(any(java.util.function.Supplier.class));

        reconnectPlayerGameUseCase = new ReconnectPlayerGameUseCase(
                gameRepository,
                playerContextService,
                applicationEventPublisher,
                connectionTimeoutPort,
                gameLockService
        );

        // Create game in progress
        game = TestDataBuilder.createGameInProgress(2, 0);
        playerId = game.getPlayers().get(0).getId();
        token = "reconnect-token-123";
    }

    @Nested
    @DisplayName("Success Cases")
    class SuccessCases {

        @Test
        @DisplayName("UT-RECON-01: Player reconnects successfully")
        void testPlayerReconnectsSuccessfully() {
            // GIVEN: Valid token, game in progress, player exists
            MockRepositoryHelper.setupGameRepository(gameRepository, game);
            when(playerContextService.getPlayerIdByToken(token)).thenReturn(playerId);

            // WHEN: Player reconnects
            String result = reconnectPlayerGameUseCase.execute(token);

            // THEN: Player ID returned
            assertEquals(playerId, result);
        }

        @Test
        @DisplayName("UT-RECON-02: Player marked as connected on reconnect")
        void testPlayerMarkedAsConnected() {
            // GIVEN: Valid token, game in progress, player exists
            MockRepositoryHelper.setupGameRepository(gameRepository, game);
            when(playerContextService.getPlayerIdByToken(token)).thenReturn(playerId);

            // WHEN: Player reconnects
            reconnectPlayerGameUseCase.execute(token);

            // THEN: Player marked connected
            verify(playerContextService).setConnected(playerId, true);
        }

        @Test
        @DisplayName("UT-RECON-03: Events published on reconnect")
        void testEventsPublishedOnReconnect() {
            // GIVEN: Valid token, game in progress, player exists
            MockRepositoryHelper.setupGameRepository(gameRepository, game);
            when(playerContextService.getPlayerIdByToken(token)).thenReturn(playerId);

            // WHEN: Player reconnects
            reconnectPlayerGameUseCase.execute(token);

            // THEN: All reconnection events published
            verify(applicationEventPublisher).publish(any(PlayerConnectedEvent.class));
            verify(applicationEventPublisher).publish(any(PlayerInfoChangedEvent.class));
            verify(applicationEventPublisher).publish(any(PlayerReconnectedToGameEvent.class));
        }

        @Test
        @DisplayName("UT-RECON-04: Multiple players can reconnect")
        void testMultiplePlayersCanReconnect() {
            // GIVEN: Game with 2 players
            MockRepositoryHelper.setupGameRepository(gameRepository, game);
            String player1Id = game.getPlayers().get(0).getId();
            String player2Id = game.getPlayers().get(1).getId();
            String token1 = "token-1";
            String token2 = "token-2";

            when(playerContextService.getPlayerIdByToken(token1)).thenReturn(player1Id);
            when(playerContextService.getPlayerIdByToken(token2)).thenReturn(player2Id);

            // WHEN: Both players reconnect
            String result1 = reconnectPlayerGameUseCase.execute(token1);
            String result2 = reconnectPlayerGameUseCase.execute(token2);

            // THEN: Both players reconnected
            assertEquals(player1Id, result1);
            assertEquals(player2Id, result2);
            verify(playerContextService).setConnected(player1Id, true);
            verify(playerContextService).setConnected(player2Id, true);
        }
    }

    @Nested
    @DisplayName("Validation Failure Cases")
    class ValidationFailureCases {

        @Test
        @DisplayName("UT-RECON-05: Fails with invalid token")
        void testFailsWithInvalidToken() {
            // GIVEN: Invalid token
            when(playerContextService.getPlayerIdByToken(token)).thenReturn(null);

            // WHEN: Reconnect with invalid token
            PlayerNotFoundException exception = assertThrows(
                    PlayerNotFoundException.class,
                    () -> reconnectPlayerGameUseCase.execute(token)
            );

            // THEN: Exception thrown with message about invalid token
            assertTrue(exception.getMessage().contains("Invalid or expired reconnection token"));
            verify(playerContextService, never()).setConnected(any(), anyBoolean());
        }

        @Test
        @DisplayName("UT-RECON-06: Fails when no game exists")
        void testFailsWhenNoGameExists() {
            // GIVEN: Valid token but no game
            when(playerContextService.getPlayerIdByToken(token)).thenReturn(playerId);
            when(gameRepository.getGame()).thenReturn(null);

            // WHEN: Reconnect with no game
            ApplicationException exception = assertThrows(
                    ApplicationException.class,
                    () -> reconnectPlayerGameUseCase.execute(token)
            );

            // THEN: Exception thrown
            assertTrue(exception.getMessage().contains("Reconnection token can only be used for running games"));
            verify(playerContextService, never()).setConnected(any(), anyBoolean());
        }

        @Test
        @DisplayName("UT-RECON-07: Fails when game in LOBBY")
        void testFailsWhenGameInLobby() {
            // GIVEN: Valid token but game in LOBBY
            game = TestDataBuilder.createLobbyGame(2);
            MockRepositoryHelper.setupGameRepository(gameRepository, game);
            when(playerContextService.getPlayerIdByToken(token)).thenReturn(playerId);

            // WHEN: Reconnect to lobby game
            ApplicationException exception = assertThrows(
                    ApplicationException.class,
                    () -> reconnectPlayerGameUseCase.execute(token)
            );

            // THEN: Exception thrown
            assertTrue(exception.getMessage().contains("Reconnection token can only be used for running games"));
            verify(playerContextService, never()).setConnected(any(), anyBoolean());
        }

        @Test
        @DisplayName("UT-RECON-08: Fails when player not in game")
        void testFailsWhenPlayerNotInGame() {
            // GIVEN: Valid token but player not in current game
            MockRepositoryHelper.setupGameRepository(gameRepository, game);
            String differentPlayerId = "different-player";
            when(playerContextService.getPlayerIdByToken(token)).thenReturn(differentPlayerId);

            // WHEN: Reconnect with token for player not in game
            PlayerNotFoundException exception = assertThrows(
                    PlayerNotFoundException.class,
                    () -> reconnectPlayerGameUseCase.execute(token)
            );

            // THEN: Exception thrown
            assertTrue(exception.getMessage().contains("Player not found in the current game"));
            verify(playerContextService, never()).setConnected(any(), anyBoolean());
        }
    }

    @Nested
    @DisplayName("Edge Cases")
    class EdgeCases {

        @Test
        @DisplayName("UT-RECON-09: Player can reconnect multiple times")
        void testPlayerCanReconnectMultipleTimes() {
            // GIVEN: Player already connected
            MockRepositoryHelper.setupGameRepository(gameRepository, game);
            when(playerContextService.getPlayerIdByToken(token)).thenReturn(playerId);

            // WHEN: Player reconnects twice
            String result1 = reconnectPlayerGameUseCase.execute(token);
            String result2 = reconnectPlayerGameUseCase.execute(token);

            // THEN: Both reconnections succeed
            assertEquals(playerId, result1);
            assertEquals(playerId, result2);
            verify(playerContextService, times(2)).setConnected(playerId, true);
        }
    }
}
