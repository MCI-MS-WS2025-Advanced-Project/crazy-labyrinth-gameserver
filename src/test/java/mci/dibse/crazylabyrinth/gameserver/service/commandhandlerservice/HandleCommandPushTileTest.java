package mci.dibse.crazylabyrinth.gameserver.service.commandhandlerservice;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.command.PushTileCommand;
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
 * Tests for CommandHandlerService.handleCommand() method with PushTileCommand scenarios.
 */
@DisplayName("CommandHandlerService - Handle PushTile Command")
@ExtendWith(MockitoExtension.class)
class HandleCommandPushTileTest {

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
    void handleCommand_PushTileWithValidPlayer_ShouldCallGameService() {
        // Arrange
        String sessionId = "session-1";
        String playerId = "player-1";
        PushTileCommand command = new PushTileCommand();
        command.setRowOrColIndex(1);
        command.setDirection(Direction.DOWN);
        command.setTileEntrances(Arrays.asList(Direction.UP, Direction.DOWN));

        when(sessionManager.getPlayerIdBySessionId(sessionId)).thenReturn(playerId);

        // Act
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(gameService).pushTile(eq(playerId), eq(1), eq(Direction.DOWN), anyList());
    }

    @Test
    void handleCommand_PushTileWithNoPlayer_ShouldSendError() {
        // Arrange
        String sessionId = "session-1";
        PushTileCommand command = new PushTileCommand();
        command.setRowOrColIndex(1);
        command.setDirection(Direction.DOWN);

        when(sessionManager.getPlayerIdBySessionId(sessionId)).thenReturn(null);

        // Act
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(messageService).sendEventToSession(eq(sessionId), any(ActionErrorEvent.class));
        verify(gameService, never()).pushTile(anyString(), anyInt(), any(), any());
    }

    @Test
    void handleCommand_PushTileAllDirections_ShouldCallGameService() {
        // Arrange
        String sessionId = "session-1";
        String playerId = "player-1";
        when(sessionManager.getPlayerIdBySessionId(sessionId)).thenReturn(playerId);

        // Act & Assert
        for (Direction direction : Direction.values()) {
            PushTileCommand command = new PushTileCommand();
            command.setRowOrColIndex(1);
            command.setDirection(direction);
            command.setTileEntrances(Arrays.asList(Direction.UP, Direction.DOWN));

            commandHandlerService.handleCommand(sessionId, command);
        }

        verify(gameService, times(4))
                .pushTile(anyString(), anyInt(), any(Direction.class), anyList());
    }

    @Test
    @DisplayName("Should call GameService.pushTile when tile has empty entrances")
    void handleCommand_PushTileWithEmptyEntrances_ShouldCallGameService() {
        // Arrange
        String sessionId = "session-1";
        String playerId = "player-1";
        PushTileCommand command = new PushTileCommand();
        command.setRowOrColIndex(1);
        command.setDirection(Direction.DOWN);
        command.setTileEntrances(Collections.emptyList());

        when(sessionManager.getPlayerIdBySessionId(sessionId)).thenReturn(playerId);

        // Act
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(gameService)
                .pushTile(eq(playerId), eq(1), eq(Direction.DOWN), eq(Collections.emptyList()));
    }
}
