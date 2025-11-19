package mci.dibse.crazylabyrinth.gameserver.service.lobbyservice;

import mci.dibse.crazylabyrinth.gameserver.model.PlayerInfo;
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
import static org.mockito.Mockito.when;

/**
 * Tests for LobbyService.getPlayer() method with various scenarios.
 */

@DisplayName("LobbyService - Get Player")
@ExtendWith(MockitoExtension.class)
class GetPlayerTest {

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
    }

    @Test
    @DisplayName("Should return player when player exists")
    void getPlayer_ExistingPlayer_ShouldReturnPlayer() {
        // Arrange
        when(gameService.isGameInProgress()).thenReturn(false);
        String playerId = lobbyService.addPlayer("session-1", "TestPlayer", null);

        // Act
        PlayerInfo player = lobbyService.getPlayer(playerId);

        // Assert
        assertNotNull(player);
        assertEquals(playerId, player.getId());
        assertEquals("TestPlayer", player.getName());
    }

    @Test
    @DisplayName("Should return null when player does not exist")
    void getPlayer_NonExistentPlayer_ShouldReturnNull() {
        // Arrange
        String nonExistentPlayerId = "non-existent-id";

        // Act
        PlayerInfo player = lobbyService.getPlayer(nonExistentPlayerId);

        // Assert
        assertNull(player);
    }

    @Test
    @DisplayName("Should return null when player ID is null")
    void getPlayer_NullPlayerId_ShouldReturnNull() {
        // Act
        PlayerInfo player = lobbyService.getPlayer(null);

        // Assert
        assertNull(player);
    }

    @Test
    @DisplayName("Should return null when player has been removed")
    void getPlayer_RemovedPlayer_ShouldReturnNull() {
        // Arrange
        when(gameService.isGameInProgress()).thenReturn(false);
        String playerId = lobbyService.addPlayer("session-1", "TestPlayer", null);
        lobbyService.removePlayer(playerId);

        // Act
        PlayerInfo player = lobbyService.getPlayer(playerId);

        // Assert
        assertNull(player);
    }

    @Test
    @DisplayName("Should return correct player info with all fields")
    void getPlayer_ShouldReturnCorrectPlayerInfo() {
        // Arrange
        when(gameService.isGameInProgress()).thenReturn(false);
        String playerId = lobbyService.addPlayer("session-1", "TestPlayer", null);

        // Act
        PlayerInfo player = lobbyService.getPlayer(playerId);

        // Assert
        assertNotNull(player);
        assertEquals("TestPlayer", player.getName());
        assertTrue(player.isReady());
        assertTrue(player.isAdmin()); // First player is admin
        assertNotNull(player.getColor());
    }
}

