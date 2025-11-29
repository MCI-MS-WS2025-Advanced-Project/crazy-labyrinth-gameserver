package mci.dibse.crazylabyrinth.gameserver.service.commandhandlerservice;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.command.UsePushTwiceCommand;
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
 * Tests for CommandHandlerService.handleCommand() method with UsePushTwiceCommand scenarios.
 */
@DisplayName("CommandHandlerService - Handle UsePushTwice Command")
@ExtendWith(MockitoExtension.class)
class HandleCommandUsePushTwiceTest {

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
    @DisplayName("Should call GameService.usePushTwice when valid player uses push twice bonus")
    void handleCommand_UsePushTwiceWithValidPlayer_ShouldCallGameService() {
        // Arrange
        String sessionId = "session-1";
        String playerId = "player-1";
        UsePushTwiceCommand command = new UsePushTwiceCommand();

        when(sessionManager.getPlayerIdBySessionId(sessionId)).thenReturn(playerId);

        // Act
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(gameService).usePushTwice(eq(playerId));
    }

    @Test
    @DisplayName("Should send error when player is not found for UsePushTwice command")
    void handleCommand_UsePushTwiceWithNoPlayer_ShouldSendError() {
        // Arrange
        String sessionId = "session-1";
        UsePushTwiceCommand command = new UsePushTwiceCommand();

        when(sessionManager.getPlayerIdBySessionId(sessionId)).thenReturn(null);

        // Act
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(messageService).sendEventToSession(eq(sessionId), any(ActionErrorEvent.class));
        verify(gameService, never()).usePushTwice(anyString());
    }

    @Test
    @DisplayName("Should call GameService.usePushTwice multiple times when used repeatedly")
    void handleCommand_UsePushTwiceMultipleTimes_ShouldCallGameService() {
        // Arrange
        String sessionId = "session-1";
        String playerId = "player-1";
        UsePushTwiceCommand command = new UsePushTwiceCommand();

        when(sessionManager.getPlayerIdBySessionId(sessionId)).thenReturn(playerId);

        // Act
        commandHandlerService.handleCommand(sessionId, command);
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(gameService, times(2)).usePushTwice(eq(playerId));
    }
}
