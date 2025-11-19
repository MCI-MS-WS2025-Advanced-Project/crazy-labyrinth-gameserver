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
import static org.mockito.Mockito.when;

/**
 * Tests for LobbyService.clear() method with various scenarios.
 */

@DisplayName("LobbyService - Clear Lobby")
@ExtendWith(MockitoExtension.class)
class ClearTest {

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
    @DisplayName("Should not fail when clearing empty lobby")
    void clear_EmptyLobby_ShouldNotFail() {
        // Act & Assert
        assertDoesNotThrow(() -> lobbyService.clear());
        assertEquals(0, lobbyService.getPlayerCount());
    }

    @Test
    @DisplayName("Should remove all players when clearing lobby with players")
    void clear_WithPlayers_ShouldRemoveAllPlayers() {
        // Arrange
        when(gameService.isGameInProgress()).thenReturn(false);
        lobbyService.addPlayer("session-1", "Player1", null);
        lobbyService.addPlayer("session-2", "Player2", null);
        assertEquals(2, lobbyService.getPlayerCount());

        // Act
        lobbyService.clear();

        // Assert
        assertEquals(0, lobbyService.getPlayerCount());
        assertTrue(lobbyService.getAllPlayers().isEmpty());
    }

    @Test
    @DisplayName("Should make all player IDs invalid after clearing")
    void clear_ShouldMakeAllPlayerIdsInvalid() {
        // Arrange
        when(gameService.isGameInProgress()).thenReturn(false);
        String playerId = lobbyService.addPlayer("session-1", "TestPlayer", null);
        assertNotNull(lobbyService.getPlayer(playerId));

        // Act
        lobbyService.clear();

        // Assert
        assertNull(lobbyService.getPlayer(playerId));
    }
}

