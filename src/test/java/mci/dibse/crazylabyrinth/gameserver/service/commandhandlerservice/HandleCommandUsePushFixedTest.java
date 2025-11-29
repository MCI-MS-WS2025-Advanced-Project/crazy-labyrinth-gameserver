package mci.dibse.crazylabyrinth.gameserver.service.commandhandlerservice;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.command.UsePushFixedCommand;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event.ActionErrorEvent;
import mci.dibse.crazylabyrinth.gameserver.model.enums.Direction;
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
 * Tests for CommandHandlerService.handleCommand() method with UsePushFixedCommand scenarios.
 */
@DisplayName("CommandHandlerService - Handle UsePushFixed Command")
@ExtendWith(MockitoExtension.class)
class HandleCommandUsePushFixedTest {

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
    @DisplayName("Should call GameService.usePushFixed when valid player uses push fixed bonus")
    void handleCommand_UsePushFixedWithValidPlayer_ShouldCallGameService() {
        // Arrange
        String sessionId = "session-1";
        String playerId = "player-1";
        UsePushFixedCommand command = new UsePushFixedCommand();
        command.setRowOrColIndex(1);
        command.setDirection(Direction.DOWN);
        command.setTileEntrances(Arrays.asList(Direction.UP, Direction.DOWN));

        when(sessionManager.getPlayerIdBySessionId(sessionId)).thenReturn(playerId);

        // Act
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(gameService).usePushFixed(eq(playerId), eq(1), eq(Direction.DOWN), anyList());
    }

    @Test
    @DisplayName("Should send error when player is not found for UsePushFixed command")
    void handleCommand_UsePushFixedWithNoPlayer_ShouldSendError() {
        // Arrange
        String sessionId = "session-1";
        UsePushFixedCommand command = new UsePushFixedCommand();
        command.setRowOrColIndex(1);
        command.setDirection(Direction.DOWN);

        when(sessionManager.getPlayerIdBySessionId(sessionId)).thenReturn(null);

        // Act
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(messageService).sendEventToSession(eq(sessionId), any(ActionErrorEvent.class));
        verify(gameService, never()).usePushFixed(anyString(), anyInt(), any(), any());
    }

    @Test
    @DisplayName("Should call GameService.usePushFixed for all directions")
    void handleCommand_UsePushFixedAllDirections_ShouldCallGameService() {
        // Arrange
        String sessionId = "session-1";
        String playerId = "player-1";
        when(sessionManager.getPlayerIdBySessionId(sessionId)).thenReturn(playerId);

        // Act
        for (Direction direction : Direction.values()) {
            UsePushFixedCommand command = new UsePushFixedCommand();
            command.setRowOrColIndex(1);
            command.setDirection(direction);
            command.setTileEntrances(Arrays.asList(Direction.UP, Direction.DOWN));

            commandHandlerService.handleCommand(sessionId, command);
        }

        // Assert
        verify(gameService, times(4))
                .usePushFixed(anyString(), anyInt(), any(Direction.class), anyList());
    }
}
