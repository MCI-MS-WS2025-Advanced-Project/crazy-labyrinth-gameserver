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

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * Tests for LobbyService.getAllPlayers() method with various scenarios.
 */

@DisplayName("LobbyService - Get All Players")
@ExtendWith(MockitoExtension.class)
class GetAllPlayersTest {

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
    @DisplayName("Should return empty list when lobby is empty")
    void getAllPlayers_EmptyLobby_ShouldReturnEmptyList() {
        // Act
        List<PlayerInfo> players = lobbyService.getAllPlayers();

        // Assert
        assertNotNull(players);
        assertTrue(players.isEmpty());
    }

    @Test
    @DisplayName("Should return one player when lobby has single player")
    void getAllPlayers_SinglePlayer_ShouldReturnOnePlayer() {
        // Arrange
        when(gameService.isGameInProgress()).thenReturn(false);
        lobbyService.addPlayer("session-1", "Player1", null);

        // Act
        List<PlayerInfo> players = lobbyService.getAllPlayers();

        // Assert
        assertEquals(1, players.size());
        assertEquals("Player1", players.get(0).getName());
    }

    @Test
    @DisplayName("Should return all players when lobby has multiple players")
    void getAllPlayers_MultiplePlayers_ShouldReturnAllPlayers() {
        // Arrange
        when(gameService.isGameInProgress()).thenReturn(false);
        lobbyService.addPlayer("session-1", "Player1", null);
        lobbyService.addPlayer("session-2", "Player2", null);
        lobbyService.addPlayer("session-3", "Player3", null);

        // Act
        List<PlayerInfo> players = lobbyService.getAllPlayers();

        // Assert
        assertEquals(3, players.size());
    }

    @Test
    @DisplayName("Should return remaining players after player removal")
    void getAllPlayers_AfterRemoval_ShouldReturnRemainingPlayers() {
        // Arrange
        when(gameService.isGameInProgress()).thenReturn(false);
        String player1Id = lobbyService.addPlayer("session-1", "Player1", null);
        lobbyService.addPlayer("session-2", "Player2", null);
        lobbyService.removePlayer(player1Id);

        // Act
        List<PlayerInfo> players = lobbyService.getAllPlayers();

        // Assert
        assertEquals(1, players.size());
        assertEquals("Player2", players.get(0).getName());
    }

    @Test
    @DisplayName("Should return a copy that does not affect original when modified")
    void getAllPlayers_ShouldReturnCopy_NotAffectOriginal() {
        // Arrange
        when(gameService.isGameInProgress()).thenReturn(false);
        lobbyService.addPlayer("session-1", "Player1", null);
        List<PlayerInfo> players = lobbyService.getAllPlayers();

        // Act
        players.clear();

        // Assert
        assertEquals(1, lobbyService.getPlayerCount());
    }
}

