package mci.dibse.crazylabyrinth.gameserver.service.lobbyservice;

import mci.dibse.crazylabyrinth.gameserver.service.GameService;
import mci.dibse.crazylabyrinth.gameserver.service.LobbyService;
import mci.dibse.crazylabyrinth.gameserver.service.LobbyServiceImpl;
import mci.dibse.crazylabyrinth.gameserver.service.EventMessageService;
import mci.dibse.crazylabyrinth.gameserver.websocket.SessionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.lenient;

/**
 * Tests for LobbyService.isAdmin() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("LobbyService - Is Admin")
class IsAdminTest {

    @Mock
    private SessionManager sessionManager;

    @Mock
    private EventMessageService messageService;

    @Mock
    private GameService gameService;

    private LobbyService lobbyService;

    @BeforeEach
    void setUp() {
        lobbyService = new LobbyServiceImpl(sessionManager, messageService, gameService, 4);
        lenient().when(gameService.isGameInProgress()).thenReturn(false);
    }

    @Test
    @DisplayName("Should return true when first player is admin")
    void isAdmin_FirstPlayer_ShouldReturnTrue() {
        // Arrange
        String playerId = lobbyService.addPlayer("session-1", "FirstPlayer", null);

        // Act & Assert
        assertTrue(lobbyService.isAdmin(playerId));
    }

    @Test
    @DisplayName("Should return false when second player is not admin")
    void isAdmin_SecondPlayer_ShouldReturnFalse() {
        // Arrange
        lobbyService.addPlayer("session-1", "FirstPlayer", null);
        String secondPlayerId = lobbyService.addPlayer("session-2", "SecondPlayer", null);

        // Act & Assert
        assertFalse(lobbyService.isAdmin(secondPlayerId));
    }

    @Test
    @DisplayName("Should return false for non-existent player")
    void isAdmin_NonExistentPlayer_ShouldReturnFalse() {
        // Arrange
        String nonExistentPlayerId = "non-existent-id";

        // Act & Assert
        assertFalse(lobbyService.isAdmin(nonExistentPlayerId));
    }

    @Test
    @DisplayName("Should return false for null player ID")
    void isAdmin_NullPlayerId_ShouldReturnFalse() {
        // Act & Assert
        assertFalse(lobbyService.isAdmin(null));
    }

    @Test
    @DisplayName("Should assign admin to next player after admin removal")
    void isAdmin_AfterAdminRemoval_NewPlayerShouldBeAdmin() {
        // Arrange
        String firstAdmin = lobbyService.addPlayer("session-1", "Admin1", null);
        String player2 = lobbyService.addPlayer("session-2", "Player2", null);

        assertFalse(lobbyService.isAdmin(player2));

        // Act
        lobbyService.removePlayer(firstAdmin);

        // Assert
        assertTrue(lobbyService.isAdmin(player2));
    }

    @Test
    @DisplayName("Should return false for removed player")
    void isAdmin_RemovedPlayer_ShouldReturnFalse() {
        // Arrange
        String playerId = lobbyService.addPlayer("session-1", "Admin", null);
        assertTrue(lobbyService.isAdmin(playerId));

        lobbyService.removePlayer(playerId);

        // Act & Assert
        assertFalse(lobbyService.isAdmin(playerId));
    }
}

