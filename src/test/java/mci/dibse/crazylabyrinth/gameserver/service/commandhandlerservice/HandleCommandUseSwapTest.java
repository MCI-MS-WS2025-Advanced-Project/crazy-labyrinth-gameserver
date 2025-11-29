package mci.dibse.crazylabyrinth.gameserver.service.commandhandlerservice;

import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.idea.application.dto.message.command.UseSwapCommand;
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
 * Tests for CommandHandlerService.handleCommand() method with UseSwapCommand scenarios.
 */
@DisplayName("CommandHandlerService - Handle UseSwap Command")
@ExtendWith(MockitoExtension.class)
class HandleCommandUseSwapTest {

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
    void handleCommand_UseSwapWithValidPlayer_ShouldCallGameService() {
        // Arrange
        String sessionId = "session-1";
        String playerId = "player-1";
        String targetPlayerId = "player-2";
        UseSwapCommand command = new UseSwapCommand();
        command.setTargetPlayerId(targetPlayerId);

        when(sessionManager.getPlayerIdBySessionId(sessionId)).thenReturn(playerId);

        // Act
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(gameService).useSwap(eq(playerId), eq(targetPlayerId));
    }

    @Test
    void handleCommand_UseSwapWithNoPlayer_ShouldSendError() {
        // Arrange
        String sessionId = "session-1";
        UseSwapCommand command = new UseSwapCommand();
        command.setTargetPlayerId("player-2");

        when(sessionManager.getPlayerIdBySessionId(sessionId)).thenReturn(null);

        // Act
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(messageService).sendEventToSession(eq(sessionId), any(ActionErrorEvent.class));
        verify(gameService, never()).useSwap(anyString(), anyString());
    }

    @Test
    void handleCommand_UseSwapWithDifferentTargets_ShouldCallGameService() {
        // Arrange
        String sessionId = "session-1";
        String playerId = "player-1";

        when(sessionManager.getPlayerIdBySessionId(sessionId)).thenReturn(playerId);

        // Act
        UseSwapCommand command1 = new UseSwapCommand();
        command1.setTargetPlayerId("player-2");
        commandHandlerService.handleCommand(sessionId, command1);

        UseSwapCommand command2 = new UseSwapCommand();
        command2.setTargetPlayerId("player-3");
        commandHandlerService.handleCommand(sessionId, command2);

        // Assert
        verify(gameService).useSwap(eq(playerId), eq("player-2"));
        verify(gameService).useSwap(eq(playerId), eq("player-3"));
    }

    @Test
    @DisplayName("Should call GameService.useSwap when player targets themselves")
    void handleCommand_UseSwapWithSelf_ShouldCallGameService() {
        // Arrange
        String sessionId = "session-1";
        String playerId = "player-1";
        UseSwapCommand command = new UseSwapCommand();
        command.setTargetPlayerId(playerId);

        when(sessionManager.getPlayerIdBySessionId(sessionId)).thenReturn(playerId);

        // Act
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(gameService).useSwap(eq(playerId), eq(playerId));
    }
}
