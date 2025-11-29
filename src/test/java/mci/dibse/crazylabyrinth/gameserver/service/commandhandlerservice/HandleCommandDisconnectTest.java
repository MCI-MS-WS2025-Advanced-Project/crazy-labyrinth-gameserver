package mci.dibse.crazylabyrinth.gameserver.service.commandhandlerservice;

import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.command.DisconnectCommand;
import mci.dibse.crazylabyrinth.gameserver.service.CommandHandlerService;
import mci.dibse.crazylabyrinth.gameserver.service.CommandHandlerServiceImpl;
import mci.dibse.crazylabyrinth.gameserver.service.EventMessageService;
import mci.dibse.crazylabyrinth.gameserver.service.GameService;
import mci.dibse.crazylabyrinth.gameserver.service.LobbyService;
import mci.dibse.crazylabyrinth.gameserver.websocket.SessionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for CommandHandlerService.handleCommand() method with DisconnectCommand scenarios.
 */
@DisplayName("CommandHandlerService - Handle Disconnect Command")
@ExtendWith(MockitoExtension.class)
class HandleCommandDisconnectTest {

    @Mock private LobbyService lobbyService;

    @Mock private GameService gameService;

    @Mock private EventMessageService messageService;

    @Mock private SessionManager sessionManager;

    private CommandHandlerService commandHandlerService;

    @BeforeEach
    void setUp() {
        commandHandlerService =
                new CommandHandlerServiceImpl(
                        lobbyService, gameService, messageService, sessionManager);
    }

    @Test
    @DisplayName("Should remove player when valid player disconnects")
    void handleCommand_DisconnectWithValidPlayer_ShouldRemovePlayer() {
        // Arrange
        String sessionId = "session-1";
        String playerId = "player-1";
        DisconnectCommand command = new DisconnectCommand();
        when(sessionManager.getPlayerIdBySessionId(sessionId)).thenReturn(playerId);

        // Act
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(sessionManager).getPlayerIdBySessionId(sessionId);
        verify(lobbyService).removePlayer(playerId);
    }

    @Test
    @DisplayName("Should not fail when disconnecting with no associated player")
    void handleCommand_DisconnectWithNoPlayer_ShouldNotFail() {
        // Arrange
        String sessionId = "session-1";
        DisconnectCommand command = new DisconnectCommand();
        when(sessionManager.getPlayerIdBySessionId(sessionId)).thenReturn(null);

        // Act
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(sessionManager).getPlayerIdBySessionId(sessionId);
        verify(lobbyService, never()).removePlayer(anyString());
    }

    @Test
    @DisplayName("Should handle gracefully when disconnecting multiple times")
    void handleCommand_DisconnectMultipleTimes_ShouldHandleGracefully() {
        // Arrange
        String sessionId = "session-1";
        String playerId = "player-1";
        DisconnectCommand command = new DisconnectCommand();
        when(sessionManager.getPlayerIdBySessionId(sessionId))
                .thenReturn(playerId)
                .thenReturn(null);

        // Act
        commandHandlerService.handleCommand(sessionId, command);
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(lobbyService, times(1)).removePlayer(playerId);
    }
}
