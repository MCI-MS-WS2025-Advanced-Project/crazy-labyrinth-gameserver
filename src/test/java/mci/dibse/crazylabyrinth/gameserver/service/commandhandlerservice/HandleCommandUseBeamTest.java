package mci.dibse.crazylabyrinth.gameserver.service.commandhandlerservice;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.command.UseBeamCommand;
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
 * Tests for CommandHandlerService.handleCommand() method with UseBeamCommand scenarios.
 */
@DisplayName("CommandHandlerService - Handle UseBeam Command")
@ExtendWith(MockitoExtension.class)
class HandleCommandUseBeamTest {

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
    @DisplayName("Should call GameService.useBeam when valid player uses beam bonus")
    void handleCommand_UseBeamWithValidPlayer_ShouldCallGameService() {
        // Arrange
        String sessionId = "session-1";
        String playerId = "player-1";
        UseBeamCommand command = new UseBeamCommand();
        command.setTargetCoordinates(new Coordinates(3, 4));

        when(sessionManager.getPlayerIdBySessionId(sessionId)).thenReturn(playerId);

        // Act
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(gameService).useBeam(eq(playerId), any(Coordinates.class));
    }

    @Test
    @DisplayName("Should send error when player is not found for UseBeam command")
    void handleCommand_UseBeamWithNoPlayer_ShouldSendError() {
        // Arrange
        String sessionId = "session-1";
        UseBeamCommand command = new UseBeamCommand();
        command.setTargetCoordinates(new Coordinates(3, 4));

        when(sessionManager.getPlayerIdBySessionId(sessionId)).thenReturn(null);

        // Act
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(messageService).sendEventToSession(eq(sessionId), any(ActionErrorEvent.class));
        verify(gameService, never()).useBeam(anyString(), any());
    }

    @Test
    @DisplayName("Should call GameService.useBeam when targeting different locations")
    void handleCommand_UseBeamToDifferentLocations_ShouldCallGameService() {
        // Arrange
        String sessionId = "session-1";
        String playerId = "player-1";
        when(sessionManager.getPlayerIdBySessionId(sessionId)).thenReturn(playerId);

        // Act
        UseBeamCommand command1 = new UseBeamCommand();
        command1.setTargetCoordinates(new Coordinates(0, 0));
        commandHandlerService.handleCommand(sessionId, command1);

        UseBeamCommand command2 = new UseBeamCommand();
        command2.setTargetCoordinates(new Coordinates(6, 6));
        commandHandlerService.handleCommand(sessionId, command2);

        // Assert
        verify(gameService, times(2)).useBeam(eq(playerId), any(Coordinates.class));
    }
}
