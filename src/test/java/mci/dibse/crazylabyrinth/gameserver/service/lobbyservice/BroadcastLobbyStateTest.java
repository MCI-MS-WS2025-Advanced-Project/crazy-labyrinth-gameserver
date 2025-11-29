package mci.dibse.crazylabyrinth.gameserver.service.lobbyservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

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
 * Tests for LobbyService.broadcastLobbyState() method with various scenarios.
 */
@DisplayName("LobbyService - Broadcast Lobby State")
@ExtendWith(MockitoExtension.class)
class BroadcastLobbyStateTest {

    @Mock private SessionManager sessionManager;

    @Mock private EventMessageService messageService;

    @Mock private GameService gameService;

    private LobbyService lobbyService;

    @BeforeEach
    void setUp() {
        lobbyService = new LobbyServiceImpl(sessionManager, messageService, gameService, 4);
    }

    @Test
    @DisplayName("Should broadcast empty list when lobby is empty")
    void broadcastLobbyState_EmptyLobby_ShouldBroadcastEmptyList() {
        // Arrange
        ArgumentCaptor<LobbyStateEvent> eventCaptor =
                ArgumentCaptor.forClass(LobbyStateEvent.class);

        // Act
        lobbyService.broadcastLobbyState();

        // Assert
        verify(messageService).broadcastEvent(eventCaptor.capture());
        LobbyStateEvent event = eventCaptor.getValue();
        assertNotNull(event);
        assertTrue(event.getPlayers().isEmpty());
    }

    @Test
    @DisplayName("Should broadcast all players when lobby has players")
    void broadcastLobbyState_WithPlayers_ShouldBroadcastAllPlayers() {
        // Arrange
        when(gameService.isGameInProgress()).thenReturn(false);
        lobbyService.addPlayer("session-1", "Player1", null);
        lobbyService.addPlayer("session-2", "Player2", null);
        reset(messageService); // Clear previous broadcast calls
        ArgumentCaptor<LobbyStateEvent> eventCaptor =
                ArgumentCaptor.forClass(LobbyStateEvent.class);

        // Act
        lobbyService.broadcastLobbyState();

        // Assert
        verify(messageService).broadcastEvent(eventCaptor.capture());
        LobbyStateEvent event = eventCaptor.getValue();
        assertEquals(2, event.getPlayers().size());
    }

    @Test
    @DisplayName("Should call MessageService.broadcast exactly once")
    void broadcastLobbyState_ShouldCallMessageService() {
        // Act
        lobbyService.broadcastLobbyState();

        // Assert
        verify(messageService, times(1)).broadcastEvent(any(LobbyStateEvent.class));
    }
}
