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
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * Tests for LobbyService.getPlayerCount() method with various scenarios.
 */

@DisplayName("LobbyService - Get Player Count")
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class GetPlayerCountTest {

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
        when(gameService.isGameInProgress()).thenReturn(false);
    }

    @Test
    @DisplayName("Should return zero when lobby is empty")
    void getPlayerCount_EmptyLobby_ShouldReturnZero() {
        // Act & Assert
        assertEquals(0, lobbyService.getPlayerCount());
    }

    @Test
    @DisplayName("Should return one when lobby has one player")
    void getPlayerCount_OnePlayer_ShouldReturnOne() {
        // Arrange
        lobbyService.addPlayer("session-1", "Player1", null);

        // Act & Assert
        assertEquals(1, lobbyService.getPlayerCount());
    }

    @Test
    @DisplayName("Should return correct count when lobby has multiple players")
    void getPlayerCount_MultiplePlayers_ShouldReturnCorrectCount() {
        // Arrange
        lobbyService.addPlayer("session-1", "Player1", null);
        lobbyService.addPlayer("session-2", "Player2", null);
        lobbyService.addPlayer("session-3", "Player3", null);

        // Act & Assert
        assertEquals(3, lobbyService.getPlayerCount());
    }

    @Test
    @DisplayName("Should decrement count after removing player")
    void getPlayerCount_AfterRemoval_ShouldDecrement() {
        // Arrange
        String playerId = lobbyService.addPlayer("session-1", "Player1", null);
        lobbyService.addPlayer("session-2", "Player2", null);
        assertEquals(2, lobbyService.getPlayerCount());

        // Act
        lobbyService.removePlayer(playerId);

        // Assert
        assertEquals(1, lobbyService.getPlayerCount());
    }

    @Test
    @DisplayName("Should return zero after clearing lobby")
    void getPlayerCount_AfterClear_ShouldReturnZero() {
        // Arrange
        lobbyService.addPlayer("session-1", "Player1", null);
        lobbyService.addPlayer("session-2", "Player2", null);

        // Act
        lobbyService.clear();

        // Assert
        assertEquals(0, lobbyService.getPlayerCount());
    }

    @Test
    @DisplayName("Should return four when lobby has maximum players")
    void getPlayerCount_MaxPlayers_ShouldReturnFour() {
        // Arrange
        lobbyService.addPlayer("session-1", "Player1", null);
        lobbyService.addPlayer("session-2", "Player2", null);
        lobbyService.addPlayer("session-3", "Player3", null);
        lobbyService.addPlayer("session-4", "Player4", null);

        // Act & Assert
        assertEquals(4, lobbyService.getPlayerCount());
    }
}

