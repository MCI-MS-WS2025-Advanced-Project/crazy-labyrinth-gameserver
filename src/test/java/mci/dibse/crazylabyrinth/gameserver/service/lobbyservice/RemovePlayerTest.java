package mci.dibse.crazylabyrinth.gameserver.service.lobbyservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event.PlayerDisconnectedEvent;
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
 * Tests for LobbyService.removePlayer() method with various scenarios.
 */
@DisplayName("LobbyService - Remove Player")
@ExtendWith(MockitoExtension.class)
class RemovePlayerTest {

    @Mock private SessionManager sessionManager;

    @Mock private EventMessageService messageService;

    @Mock private GameService gameService;

    private LobbyService lobbyService;

    @BeforeEach
    void setUp() {
        lobbyService = new LobbyServiceImpl(sessionManager, messageService, gameService, 4);
        lenient().when(gameService.isGameInProgress()).thenReturn(false);
    }

    @Test
    void removePlayer_ExistingPlayer_ShouldRemoveSuccessfully() {
        // Arrange
        String playerId = lobbyService.addPlayer("session-1", "TestPlayer", null);
        reset(messageService); // Clear the messages from addPlayer

        // Act
        lobbyService.removePlayer(playerId);

        // Assert
        assertNull(lobbyService.getPlayer(playerId));
        verify(messageService).broadcastEvent(any(PlayerDisconnectedEvent.class));
    }

    @Test
    void removePlayer_NonExistentPlayer_ShouldNotFail() {
        // Arrange
        String nonExistentPlayerId = "non-existent-player";

        // Act & Assert (should not throw exception)
        assertDoesNotThrow(() -> lobbyService.removePlayer(nonExistentPlayerId));
        verify(messageService, never()).broadcastEvent(any());
    }

    @Test
    void removePlayer_AdminPlayer_ShouldAssignNewAdmin() {
        // Arrange
        String adminId = lobbyService.addPlayer("session-1", "Admin", null);
        String player2Id = lobbyService.addPlayer("session-2", "Player2", null);

        assertTrue(lobbyService.isAdmin(adminId));
        assertFalse(lobbyService.isAdmin(player2Id));

        // Act
        lobbyService.removePlayer(adminId);

        // Assert
        assertNull(lobbyService.getPlayer(adminId));
        assertTrue(lobbyService.isAdmin(player2Id));
    }

    @Test
    void removePlayer_LastPlayer_ShouldEndGame() {
        // Arrange
        String playerId = lobbyService.addPlayer("session-1", "LastPlayer", null);

        // Act
        lobbyService.removePlayer(playerId);

        // Assert
        verify(gameService).endGame();
    }

    @Test
    void removePlayer_NotLastPlayer_ShouldNotEndGame() {
        // Arrange
        String player1Id = lobbyService.addPlayer("session-1", "Player1", null);
        lobbyService.addPlayer("session-2", "Player2", null);

        // Act
        lobbyService.removePlayer(player1Id);

        // Assert
        verify(gameService, never()).endGame();
    }

    @Test
    @DisplayName("Should broadcast PlayerDisconnectedEvent when removing player")
    void removePlayer_ShouldBroadcastPlayerDisconnected() {
        // Arrange
        String playerId = lobbyService.addPlayer("session-1", "TestPlayer", null);
        reset(messageService);
        ArgumentCaptor<PlayerDisconnectedEvent> eventCaptor =
                ArgumentCaptor.forClass(PlayerDisconnectedEvent.class);

        // Act
        lobbyService.removePlayer(playerId);

        // Assert
        verify(messageService).broadcastEvent(eventCaptor.capture());
        assertEquals(playerId, eventCaptor.getValue().getPlayerId());
    }

    @Test
    @DisplayName("Should decrease player count when removing player")
    void removePlayer_ShouldDecreasePlayerCount() {
        // Arrange
        String playerId = lobbyService.addPlayer("session-1", "TestPlayer", null);
        assertEquals(1, lobbyService.getPlayerCount());

        // Act
        lobbyService.removePlayer(playerId);

        // Assert
        assertEquals(0, lobbyService.getPlayerCount());
    }

    @Test
    @DisplayName("Should transfer admin correctly through multiple removals")
    void removePlayer_MultipleAdminTransfers_ShouldWorkCorrectly() {
        // Arrange
        String admin1 = lobbyService.addPlayer("session-1", "Admin1", null);
        String player2 = lobbyService.addPlayer("session-2", "Player2", null);
        String player3 = lobbyService.addPlayer("session-3", "Player3", null);

        // Act & Assert - First admin transfer
        assertTrue(lobbyService.isAdmin(admin1));
        assertFalse(lobbyService.isAdmin(player2));
        assertFalse(lobbyService.isAdmin(player3));

        lobbyService.removePlayer(admin1);

        boolean hasNewAdmin = lobbyService.isAdmin(player2) || lobbyService.isAdmin(player3);
        assertTrue(hasNewAdmin, "One of the remaining players should be admin");

        assertFalse(
                lobbyService.isAdmin(player2) && lobbyService.isAdmin(player3),
                "Only one player should be admin");

        String currentAdmin = lobbyService.isAdmin(player2) ? player2 : player3;
        String otherPlayer = currentAdmin.equals(player2) ? player3 : player2;

        lobbyService.removePlayer(currentAdmin);

        assertTrue(lobbyService.isAdmin(otherPlayer), "Remaining player should be admin");
    }
}
