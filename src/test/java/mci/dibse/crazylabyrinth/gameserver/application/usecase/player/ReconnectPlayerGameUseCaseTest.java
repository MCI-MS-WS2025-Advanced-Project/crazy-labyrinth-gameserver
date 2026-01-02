package mci.dibse.crazylabyrinth.gameserver.application.usecase.player;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.MockRepositoryHelper;
import mci.dibse.crazylabyrinth.gameserver.TestDataBuilder;
import mci.dibse.crazylabyrinth.gameserver.application.event.LobbyStateChangedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerConnectedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.mapper.ApplicationDTOMapper;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerContextService;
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
 * Unit tests for ReconnectPlayerGameUseCase
 * Tests player reconnection with identifier tokens
 * Maps to test cases: UT-RECON-01 through UT-RECON-09
 * Requirements: S7.4.1 (Player Reconnection)
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ReconnectPlayerGameUseCase Tests")
class ReconnectPlayerGameUseCaseTest {

    @Mock
    private GameRepositoryPort gameRepository;

    @Mock
    private PlayerContextService playerContextService;

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @Mock
    private ApplicationDTOMapper applicationDtoMapper;

    private ReconnectPlayerGameUseCase reconnectPlayerGameUseCase;

    private Game game;
    private String playerId;
    private String token;

    @BeforeEach
    void setUp() {
        reconnectPlayerGameUseCase = new ReconnectPlayerGameUseCase(
                gameRepository,
                playerContextService,
                applicationEventPublisher,
                applicationDtoMapper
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
            when(applicationDtoMapper.getPlayerWithSessionState(game)).thenReturn(java.util.List.of());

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
            when(applicationDtoMapper.getPlayerWithSessionState(game)).thenReturn(java.util.List.of());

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
            when(applicationDtoMapper.getPlayerWithSessionState(game)).thenReturn(java.util.List.of());

            // WHEN: Player reconnects
            reconnectPlayerGameUseCase.execute(token);

            // THEN: Both events published
            verify(applicationEventPublisher).publish(any(PlayerConnectedEvent.class));
            verify(applicationEventPublisher).publish(any(LobbyStateChangedEvent.class));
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
            when(applicationDtoMapper.getPlayerWithSessionState(game)).thenReturn(java.util.List.of());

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
            GameException.GeneralGameException exception = assertThrows(
                    GameException.GeneralGameException.class,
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
            GameException.GeneralGameException exception = assertThrows(
                    GameException.GeneralGameException.class,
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
            GameException.GeneralGameException exception = assertThrows(
                    GameException.GeneralGameException.class,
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
            GameException.GeneralGameException exception = assertThrows(
                    GameException.GeneralGameException.class,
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
            when(applicationDtoMapper.getPlayerWithSessionState(game)).thenReturn(java.util.List.of());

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
