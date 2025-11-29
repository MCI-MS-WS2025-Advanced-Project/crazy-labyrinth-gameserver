package mci.dibse.crazylabyrinth.gameserver.service.commandhandlerservice;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.command.MovePawnCommand;
import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.event.ActionErrorEvent;
import mci.dibse.crazylabyrinth.gameserver.model.Coordinates;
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
 * Tests for CommandHandlerService.handleCommand() method with MovePawnCommand scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CommandHandlerService - Handle MovePawn Command")
class HandleCommandMovePawnTest {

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
    @DisplayName("Should call GameService.movePawn when valid player moves pawn")
    void handleCommand_MovePawnWithValidPlayer_ShouldCallGameService() {
        // Arrange
        String sessionId = "session-1";
        String playerId = "player-1";
        MovePawnCommand command = new MovePawnCommand();
        command.setTargetCoordinates(new Coordinates(2, 3));

        when(sessionManager.getPlayerIdBySessionId(sessionId)).thenReturn(playerId);

        // Act
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(gameService).movePawn(eq(playerId), any(Coordinates.class));
    }

    @Test
    @DisplayName("Should send error when player is not found for MovePawn command")
    void handleCommand_MovePawnWithNoPlayer_ShouldSendError() {
        // Arrange
        String sessionId = "session-1";
        MovePawnCommand command = new MovePawnCommand();
        command.setTargetCoordinates(new Coordinates(2, 3));

        when(sessionManager.getPlayerIdBySessionId(sessionId)).thenReturn(null);

        // Act
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(messageService).sendEventToSession(eq(sessionId), any(ActionErrorEvent.class));
        verify(gameService, never()).movePawn(anyString(), any());
    }

    @Test
    @DisplayName("Should call GameService.movePawn when moving pawn to origin coordinates")
    void handleCommand_MovePawnToOrigin_ShouldCallGameService() {
        // Arrange
        String sessionId = "session-1";
        String playerId = "player-1";
        MovePawnCommand command = new MovePawnCommand();
        command.setTargetCoordinates(new Coordinates(0, 0));

        when(sessionManager.getPlayerIdBySessionId(sessionId)).thenReturn(playerId);

        // Act
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(gameService).movePawn(eq(playerId), any(Coordinates.class));
    }

    @Test
    @DisplayName(
            "Should call GameService.movePawn multiple times when moving pawn to different"
                    + " locations")
    void handleCommand_MovePawnToDifferentLocations_ShouldCallGameService() {
        // Arrange
        String sessionId = "session-1";
        String playerId = "player-1";
        when(sessionManager.getPlayerIdBySessionId(sessionId)).thenReturn(playerId);

        // Act
        MovePawnCommand command1 = new MovePawnCommand();
        command1.setTargetCoordinates(new Coordinates(1, 1));
        commandHandlerService.handleCommand(sessionId, command1);

        MovePawnCommand command2 = new MovePawnCommand();
        command2.setTargetCoordinates(new Coordinates(5, 5));
        commandHandlerService.handleCommand(sessionId, command2);

        // Assert
        verify(gameService, times(2)).movePawn(eq(playerId), any(Coordinates.class));
    }
}
