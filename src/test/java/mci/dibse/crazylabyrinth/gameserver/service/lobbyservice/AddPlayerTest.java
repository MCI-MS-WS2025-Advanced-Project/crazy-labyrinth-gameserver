package mci.dibse.crazylabyrinth.gameserver.service.lobbyservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event.ConnectAckEvent;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event.LobbyStateEvent;
import mci.dibse.crazylabyrinth.gameserver.service.EventMessageService;
import mci.dibse.crazylabyrinth.gameserver.service.GameService;
import mci.dibse.crazylabyrinth.gameserver.service.LobbyService;
import mci.dibse.crazylabyrinth.gameserver.service.LobbyServiceImpl;
import mci.dibse.crazylabyrinth.gameserver.websocket.SessionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for LobbyService.addPlayer() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("LobbyService - Add Player")
class AddPlayerTest {

    @Mock private SessionManager sessionManager;

    @Mock private EventMessageService messageService;

    @Mock private GameService gameService;

    private LobbyService lobbyService;

    @BeforeEach
    void setUp() {
        lobbyService = new LobbyServiceImpl(sessionManager, messageService, gameService, 4);
        when(gameService.isGameInProgress()).thenReturn(false);
    }

    @Test
    void addPlayer_ValidUsername_ShouldSucceed() {
        // Arrange
        String sessionId = "session-1";
        String username = "TestPlayer";

        // Act
        String playerId = lobbyService.addPlayer(sessionId, username, null);

        // Assert
        assertNotNull(playerId);
        verify(sessionManager).associatePlayerWithSession(eq(playerId), eq(sessionId));
        verify(messageService).sendEventToSession(eq(sessionId), any(ConnectAckEvent.class));
        verify(messageService).broadcastEvent(any(LobbyStateEvent.class));
    }

    @Test
    void addPlayer_FirstPlayer_ShouldBeAdmin() {
        // Arrange
        String sessionId = "session-1";
        String username = "FirstPlayer";

        // Act
        String playerId = lobbyService.addPlayer(sessionId, username, null);

        // Assert
        assertNotNull(playerId);
        assertTrue(lobbyService.isAdmin(playerId));
    }

    @Test
    void addPlayer_SecondPlayer_ShouldNotBeAdmin() {
        // Arrange
        lobbyService.addPlayer("session-1", "FirstPlayer", null);
        String sessionId = "session-2";
        String username = "SecondPlayer";

        // Act
        String playerId = lobbyService.addPlayer(sessionId, username, null);

        // Assert
        assertNotNull(playerId);
        assertFalse(lobbyService.isAdmin(playerId));
    }

    @Test
    void addPlayer_NullUsername_ShouldFail() {
        // Arrange
        String sessionId = "session-1";

        // Act
        String playerId = lobbyService.addPlayer(sessionId, null, null);

        // Assert
        assertNull(playerId);
        verify(messageService, never()).sendEventToSession(anyString(), any());
        verify(messageService, never()).broadcastEvent(any());
    }

    @Test
    void addPlayer_EmptyUsername_ShouldFail() {
        // Arrange
        String sessionId = "session-1";

        // Act
        String playerId = lobbyService.addPlayer(sessionId, "", null);

        // Assert
        assertNull(playerId);
        verify(messageService, never()).sendEventToSession(anyString(), any());
        verify(messageService, never()).broadcastEvent(any());
    }

    @Test
    void addPlayer_WhitespaceUsername_ShouldFail() {
        // Arrange
        String sessionId = "session-1";

        // Act
        String playerId = lobbyService.addPlayer(sessionId, "   ", null);

        // Assert
        assertNull(playerId);
        verify(messageService, never()).sendEventToSession(anyString(), any());
        verify(messageService, never()).broadcastEvent(any());
    }

    @Test
    void addPlayer_UsernameTooLong_ShouldFail() {
        // Arrange
        String sessionId = "session-1";
        String username = "a".repeat(101); // 101 characters

        // Act
        String playerId = lobbyService.addPlayer(sessionId, username, null);

        // Assert
        assertNull(playerId);
        verify(messageService, never()).sendEventToSession(anyString(), any());
        verify(messageService, never()).broadcastEvent(any());
    }

    @Test
    void addPlayer_UsernameWithInvalidCharacters_ShouldFail() {
        // Arrange
        String sessionId = "session-1";
        String username = "Player@123!"; // Contains invalid characters

        // Act
        String playerId = lobbyService.addPlayer(sessionId, username, null);

        // Assert
        assertNull(playerId);
        verify(messageService, never()).sendEventToSession(anyString(), any());
        verify(messageService, never()).broadcastEvent(any());
    }

    @Test
    void addPlayer_UsernameWithValidSpecialCharacters_ShouldSucceed() {
        // Arrange
        String sessionId = "session-1";
        String username = "Player_123-test";

        // Act
        String playerId = lobbyService.addPlayer(sessionId, username, null);

        // Assert
        assertNotNull(playerId);
    }

    @Test
    void addPlayer_DuplicateUsername_ShouldFail() {
        // Arrange
        lobbyService.addPlayer("session-1", "TestPlayer", null);
        String sessionId = "session-2";

        // Act
        String playerId = lobbyService.addPlayer(sessionId, "TestPlayer", null);

        // Assert
        assertNull(playerId);
    }

    @Test
    @DisplayName("Should fail when game is in progress")
    void addPlayer_GameInProgress_ShouldFail() {
        // Arrange
        when(gameService.isGameInProgress()).thenReturn(true);
        String sessionId = "session-1";
        String username = "TestPlayer";

        // Act
        String playerId = lobbyService.addPlayer(sessionId, username, null);

        // Assert
        assertNull(playerId);
    }

    @Test
    @DisplayName("Should fail when lobby is full")
    void addPlayer_LobbyFull_ShouldFail() {
        // Arrange
        lobbyService.addPlayer("session-1", "Player1", null);
        lobbyService.addPlayer("session-2", "Player2", null);
        lobbyService.addPlayer("session-3", "Player3", null);
        lobbyService.addPlayer("session-4", "Player4", null);

        // Act
        String playerId = lobbyService.addPlayer("session-5", "Player5", null);

        // Assert
        assertNull(playerId);
    }

    @Test
    @DisplayName("Should fail when session already has a player")
    void addPlayer_SessionAlreadyHasPlayer_ShouldFail() {
        // Arrange
        String sessionId = "session-1";
        String firstPlayerId = lobbyService.addPlayer(sessionId, "FirstAttempt", null);

        // Stub sessionManager to return the first player ID when checking the session
        when(sessionManager.getPlayerIdBySessionId(sessionId)).thenReturn(firstPlayerId);

        // Act
        String playerId = lobbyService.addPlayer(sessionId, "SecondAttempt", null);

        // Assert
        assertNull(playerId);
    }

    @Test
    @DisplayName("Should succeed when reconnecting with valid player ID")
    void addPlayer_ReconnectWithValidPlayerId_ShouldSucceed() {
        // Arrange
        String firstSessionId = "session-1";
        String username = "TestPlayer";
        String existingPlayerId = lobbyService.addPlayer(firstSessionId, username, null);
        // Player is still in lobby (not removed), simulating a session change/reconnection

        String newSessionId = "session-2";

        // Act
        String reconnectedPlayerId =
                lobbyService.addPlayer(newSessionId, username, existingPlayerId);

        // Assert
        assertNotNull(reconnectedPlayerId);
        assertEquals(existingPlayerId, reconnectedPlayerId);
        verify(sessionManager, atLeastOnce())
                .associatePlayerWithSession(eq(existingPlayerId), anyString());
    }

    @Test
    @DisplayName("Should create new player when reconnecting with invalid player ID")
    void addPlayer_ReconnectWithInvalidPlayerId_ShouldCreateNewPlayer() {
        // Arrange
        String sessionId = "session-1";
        String username = "TestPlayer";
        String invalidPlayerId = "non-existent-player-id";

        // Act
        String playerId = lobbyService.addPlayer(sessionId, username, invalidPlayerId);

        // Assert
        assertNotNull(playerId);
        assertNotEquals(invalidPlayerId, playerId);
    }

    @Test
    @DisplayName("Should assign different colors to multiple players")
    void addPlayer_MultiplePlayers_ShouldAssignDifferentColors() {
        // Arrange & Act
        String player1Id = lobbyService.addPlayer("session-1", "Player1", null);
        String player2Id = lobbyService.addPlayer("session-2", "Player2", null);
        String player3Id = lobbyService.addPlayer("session-3", "Player3", null);

        // Assert
        assertNotNull(player1Id);
        assertNotNull(player2Id);
        assertNotNull(player3Id);

        assertNotEquals(
                lobbyService.getPlayer(player1Id).getColor(),
                lobbyService.getPlayer(player2Id).getColor());
    }

    @Test
    @DisplayName("Should broadcast lobby state after adding player")
    void addPlayer_ShouldBroadcastLobbyState() {
        // Arrange
        String sessionId = "session-1";
        String username = "TestPlayer";
        ArgumentCaptor<LobbyStateEvent> eventCaptor =
                ArgumentCaptor.forClass(LobbyStateEvent.class);

        // Act
        lobbyService.addPlayer(sessionId, username, null);

        // Assert
        verify(messageService).broadcastEvent(eventCaptor.capture());
        LobbyStateEvent event = eventCaptor.getValue();
        assertNotNull(event);
        assertEquals(1, event.getPlayers().size());
    }
}
