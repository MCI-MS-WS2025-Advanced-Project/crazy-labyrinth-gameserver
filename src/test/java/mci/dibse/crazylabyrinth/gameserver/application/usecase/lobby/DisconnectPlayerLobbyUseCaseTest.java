package mci.dibse.crazylabyrinth.gameserver.application.usecase.lobby;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.MockRepositoryHelper;
import mci.dibse.crazylabyrinth.gameserver.TestDataBuilder;
import mci.dibse.crazylabyrinth.gameserver.application.event.LobbyStateChangedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.mapper.ApplicationDTOMapper;
import mci.dibse.crazylabyrinth.gameserver.application.service.ApplicationLifecycleService;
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

/**
 * Unit tests for DisconnectPlayerLobbyUseCase
 * Tests player disconnection from lobby
 * Maps to test cases: UT-DISCLOBBY-01 through UT-DISCLOBBY-08
 * Requirements: S6.2.1 (Lobby Disconnection)
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("DisconnectPlayerLobbyUseCase Tests")
class DisconnectPlayerLobbyUseCaseTest {

    @Mock
    private GameRepositoryPort gameRepository;

    @Mock
    private PlayerContextService playerContextService;

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @Mock
    private ApplicationDTOMapper applicationDtoMapper;

    @Mock
    private ApplicationLifecycleService lifecycleService;

    private DisconnectPlayerLobbyUseCase disconnectPlayerLobbyUseCase;

    private Game lobbyGame;
    private String playerId;

    @BeforeEach
    void setUp() {
        disconnectPlayerLobbyUseCase = new DisconnectPlayerLobbyUseCase(
                gameRepository,
                playerContextService,
                applicationEventPublisher,
                applicationDtoMapper,
                lifecycleService
        );

        lobbyGame = TestDataBuilder.createLobbyGame(2);
        playerId = lobbyGame.getPlayers().get(0).getId();
    }

    @Nested
    @DisplayName("Success Cases")
    class SuccessCases {

        @Test
        @DisplayName("UT-DISCLOBBY-01: Player removed from lobby")
        void testPlayerRemovedFromLobby() {
            // GIVEN: Lobby with 2 players, others still connected
            MockRepositoryHelper.setupGameRepository(gameRepository, lobbyGame);
            when(applicationDtoMapper.getPlayerWithSessionState(any())).thenReturn(java.util.List.of());
            when(playerContextService.areAllPlayersDisconnected()).thenReturn(false);

            // WHEN: Player disconnects
            disconnectPlayerLobbyUseCase.execute(playerId);

            // THEN: Player unregistered
            verify(playerContextService).unregisterPlayer(playerId);
        }

        @Test
        @DisplayName("UT-DISCLOBBY-02: Token invalidated on disconnect")
        void testTokenInvalidatedOnDisconnect() {
            // GIVEN: Lobby with player, others still connected
            MockRepositoryHelper.setupGameRepository(gameRepository, lobbyGame);
            when(playerContextService.areAllPlayersDisconnected()).thenReturn(false);

            // WHEN: Player disconnects
            disconnectPlayerLobbyUseCase.execute(playerId);

            // THEN: Token invalidated
            verify(playerContextService).invalidateTokenForPlayer(playerId);
        }

        @Test
        @DisplayName("UT-DISCLOBBY-03: Lifecycle handler invoked")
        void testLifecycleHandlerInvoked() {
            // GIVEN: Lobby with player, others still connected
            MockRepositoryHelper.setupGameRepository(gameRepository, lobbyGame);
            when(playerContextService.areAllPlayersDisconnected()).thenReturn(false);

            // WHEN: Player disconnects
            disconnectPlayerLobbyUseCase.execute(playerId);

            // THEN: Lifecycle service called
            verify(lifecycleService).handlePlayerDisconnect();
        }

        @Test
        @DisplayName("UT-DISCLOBBY-04: Lobby state event published")
        void testLobbyStateEventPublished() {
            // GIVEN: Lobby with player, others still connected
            MockRepositoryHelper.setupGameRepository(gameRepository, lobbyGame);
            when(playerContextService.areAllPlayersDisconnected()).thenReturn(false);

            // WHEN: Player disconnects
            disconnectPlayerLobbyUseCase.execute(playerId);

            // THEN: LobbyStateChanged event published
            verify(applicationEventPublisher).publish(any(LobbyStateChangedEvent.class));
        }

        @Test
        @DisplayName("UT-DISCLOBBY-05: Multiple players can disconnect")
        void testMultiplePlayersCanDisconnect() {
            // GIVEN: Lobby with 2 players
            MockRepositoryHelper.setupGameRepository(gameRepository, lobbyGame);
            when(applicationDtoMapper.getPlayerWithSessionState(any())).thenReturn(java.util.List.of());
            String player1Id = lobbyGame.getPlayers().get(0).getId();
            String player2Id = lobbyGame.getPlayers().get(1).getId();
            when(playerContextService.areAllPlayersDisconnected()).thenReturn(false);

            // WHEN: Both disconnect
            disconnectPlayerLobbyUseCase.execute(player1Id);
            disconnectPlayerLobbyUseCase.execute(player2Id);

            // THEN: Both unregistered
            verify(playerContextService).unregisterPlayer(player1Id);
            verify(playerContextService).unregisterPlayer(player2Id);
        }
    }

    @Nested
    @DisplayName("Validation Cases")
    class ValidationCases {

        @Test
        @DisplayName("UT-DISCLOBBY-06: No action when no game exists")
        void testNoActionWhenNoGameExists() {
            // GIVEN: No game
            when(gameRepository.getGame()).thenReturn(null);

            // WHEN: Disconnect called
            disconnectPlayerLobbyUseCase.execute(playerId);

            // THEN: No state changes
            verify(playerContextService, never()).unregisterPlayer(any());
            verify(applicationEventPublisher, never()).publish(any());
        }

        @Test
        @DisplayName("UT-DISCLOBBY-07: No action when game in progress")
        void testNoActionWhenGameInProgress() {
            // GIVEN: Game in progress
            Game game = TestDataBuilder.createGameInProgress(2, 0);
            MockRepositoryHelper.setupGameRepository(gameRepository, game);

            // WHEN: Disconnect called
            disconnectPlayerLobbyUseCase.execute(playerId);

            // THEN: No state changes
            verify(playerContextService, never()).unregisterPlayer(any());
            verify(applicationEventPublisher, never()).publish(any());
        }

        @Test
        @DisplayName("UT-DISCLOBBY-08: No event when all players disconnected")
        void testNoEventWhenAllPlayersDisconnected() {
            // GIVEN: Last player about to disconnect
            MockRepositoryHelper.setupGameRepository(gameRepository, lobbyGame);
            when(playerContextService.areAllPlayersDisconnected()).thenReturn(true);

            // WHEN: Last player disconnects
            disconnectPlayerLobbyUseCase.execute(playerId);

            // THEN: Player unregistered but NO event published
            verify(playerContextService).unregisterPlayer(playerId);
            verify(applicationEventPublisher, never()).publish(any());
        }
    }
}
