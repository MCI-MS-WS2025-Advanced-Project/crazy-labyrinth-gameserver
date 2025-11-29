package mci.dibse.crazylabyrinth.gameserver.service.commandhandlerservice;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.command.ConnectCommand;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event.ActionErrorEvent;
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
 * Tests for CommandHandlerService.handleCommand() method with ConnectCommand scenarios.
 */
@DisplayName("CommandHandlerService - Handle Connect Command")
@ExtendWith(MockitoExtension.class)
class HandleCommandConnectTest {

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
    void handleCommand_ConnectWithValidUsername_ShouldAddPlayer() {
        // Arrange
        String sessionId = "session-1";
        ConnectCommand command = new ConnectCommand();
        command.setUsername("TestPlayer");
        when(lobbyService.addPlayer(eq(sessionId), eq("TestPlayer"), isNull()))
                .thenReturn("player-1");

        // Act
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(lobbyService).addPlayer(eq(sessionId), eq("TestPlayer"), isNull());
    }

    @Test
    void handleCommand_ConnectWithNullUsername_ShouldSendError() {
        // Arrange
        String sessionId = "session-1";
        ConnectCommand command = new ConnectCommand();
        command.setUsername(null);

        // Act
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(messageService).sendEventToSession(eq(sessionId), any(ActionErrorEvent.class));
        verify(lobbyService, never()).addPlayer(anyString(), anyString(), anyString());
    }

    @Test
    void handleCommand_ConnectWithEmptyUsername_ShouldSendError() {
        // Arrange
        String sessionId = "session-1";
        ConnectCommand command = new ConnectCommand();
        command.setUsername("");

        // Act
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(messageService).sendEventToSession(eq(sessionId), any(ActionErrorEvent.class));
        verify(lobbyService, never()).addPlayer(anyString(), anyString(), anyString());
    }

    @Test
    void handleCommand_ConnectWithWhitespaceUsername_ShouldSendError() {
        // Arrange
        String sessionId = "session-1";
        ConnectCommand command = new ConnectCommand();
        command.setUsername("   ");

        // Act
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(messageService).sendEventToSession(eq(sessionId), any(ActionErrorEvent.class));
        verify(lobbyService, never()).addPlayer(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("Should reconnect player when existing player ID is provided")
    void handleCommand_ConnectWithExistingPlayerId_ShouldReconnect() {
        // Arrange
        String sessionId = "session-1";
        String existingPlayerId = "existing-player-123";
        ConnectCommand command = new ConnectCommand();
        command.setUsername("TestPlayer");
        command.setPlayerId(existingPlayerId);
        when(lobbyService.addPlayer(eq(sessionId), eq("TestPlayer"), eq(existingPlayerId)))
                .thenReturn(existingPlayerId);

        // Act
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(lobbyService).addPlayer(eq(sessionId), eq("TestPlayer"), eq(existingPlayerId));
    }

    @Test
    @DisplayName("Should send error when connection fails")
    void handleCommand_ConnectFailed_ShouldSendError() {
        // Arrange
        String sessionId = "session-1";
        ConnectCommand command = new ConnectCommand();
        command.setUsername("TestPlayer");
        when(lobbyService.addPlayer(anyString(), anyString(), any())).thenReturn(null);

        // Act
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(messageService).sendEventToSession(eq(sessionId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should attempt to add player with long username")
    void handleCommand_ConnectWithLongUsername_ShouldAttemptToAdd() {
        // Arrange
        String sessionId = "session-1";
        String longUsername = "A".repeat(50);
        ConnectCommand command = new ConnectCommand();
        command.setUsername(longUsername);
        when(lobbyService.addPlayer(anyString(), anyString(), any())).thenReturn("player-1");

        // Act
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(lobbyService).addPlayer(eq(sessionId), eq(longUsername), isNull());
    }
}
