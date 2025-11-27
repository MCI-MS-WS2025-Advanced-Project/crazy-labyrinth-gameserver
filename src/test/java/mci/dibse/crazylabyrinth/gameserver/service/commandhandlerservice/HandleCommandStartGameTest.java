package mci.dibse.crazylabyrinth.gameserver.service.commandhandlerservice;

import mci.dibse.crazylabyrinth.gameserver.message.command.StartGameCommand;
import mci.dibse.crazylabyrinth.gameserver.message.event.ActionErrorEvent;
import mci.dibse.crazylabyrinth.gameserver.model.BoardSize;
import mci.dibse.crazylabyrinth.gameserver.service.CommandHandlerService;
import mci.dibse.crazylabyrinth.gameserver.service.CommandHandlerServiceImpl;
import mci.dibse.crazylabyrinth.gameserver.service.GameService;
import mci.dibse.crazylabyrinth.gameserver.service.LobbyService;
import mci.dibse.crazylabyrinth.gameserver.service.EventMessageService;
import mci.dibse.crazylabyrinth.gameserver.websocket.SessionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests for CommandHandlerService.handleCommand() method with StartGameCommand scenarios.
 */

@DisplayName("CommandHandlerService - Handle StartGame Command")
@ExtendWith(MockitoExtension.class)
class HandleCommandStartGameTest {

    @Mock
    private LobbyService lobbyService;

    @Mock
    private GameService gameService;

    @Mock
    private EventMessageService messageService;

    @Mock
    private SessionManager sessionManager;

    private CommandHandlerService commandHandlerService;

    @BeforeEach
    void setUp() {
        commandHandlerService = new CommandHandlerServiceImpl(
            lobbyService, gameService, messageService, sessionManager
        );
    }

    @Test
    @DisplayName("Should start game when admin player sends StartGame command")
    void handleCommand_StartGameByAdmin_ShouldStartGame() {
        // Arrange
        String sessionId = "session-1";
        String playerId = "player-1";
        StartGameCommand command = new StartGameCommand();
        command.setBoardSize(new BoardSize(7, 7));
        command.setTreasureCardCount(12);
        command.setTotalBonusCount(5);
        command.setGameDurationInSeconds(600);

        when(sessionManager.getPlayerIdBySessionId(sessionId)).thenReturn(playerId);
        when(lobbyService.isAdmin(playerId)).thenReturn(true);

        // Act
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(gameService).startGame(
            eq(command.getBoardSize()),
            eq(12),
            eq(5),
            eq(600)
        );
    }

    @Test
    @DisplayName("Should send error when non-admin player tries to start game")
    void handleCommand_StartGameByNonAdmin_ShouldSendError() {
        // Arrange
        String sessionId = "session-1";
        String playerId = "player-1";
        StartGameCommand command = new StartGameCommand();
        command.setBoardSize(new BoardSize(7, 7));
        command.setTreasureCardCount(12);

        when(sessionManager.getPlayerIdBySessionId(sessionId)).thenReturn(playerId);
        when(lobbyService.isAdmin(playerId)).thenReturn(false);

        // Act
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(messageService).sendEventToSession(eq(sessionId), any(ActionErrorEvent.class));
        verify(gameService, never()).startGame(any(), anyInt(), anyInt(), any());
    }

    @Test
    @DisplayName("Should send error when no player found for StartGame command")
    void handleCommand_StartGameWithNoPlayer_ShouldSendError() {
        // Arrange
        String sessionId = "session-1";
        StartGameCommand command = new StartGameCommand();
        command.setBoardSize(new BoardSize(7, 7));

        when(sessionManager.getPlayerIdBySessionId(sessionId)).thenReturn(null);

        // Act
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(messageService).sendEventToSession(eq(sessionId), any(ActionErrorEvent.class));
        verify(gameService, never()).startGame(any(), anyInt(), anyInt(), any());
    }

    @Test
    @DisplayName("Should start game with small board size")
    void handleCommand_StartGameWithSmallBoard_ShouldStartGame() {
        // Arrange
        String sessionId = "session-1";
        String playerId = "player-1";
        StartGameCommand command = new StartGameCommand();
        command.setBoardSize(new BoardSize(5, 5));
        command.setTreasureCardCount(8);
        command.setTotalBonusCount(3);

        when(sessionManager.getPlayerIdBySessionId(sessionId)).thenReturn(playerId);
        when(lobbyService.isAdmin(playerId)).thenReturn(true);

        // Act
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(gameService).startGame(any(BoardSize.class), eq(8), eq(3), any());
    }

    @Test
    @DisplayName("Should start game when duration is null")
    void handleCommand_StartGameWithNullDuration_ShouldStartGame() {
        // Arrange
        String sessionId = "session-1";
        String playerId = "player-1";
        StartGameCommand command = new StartGameCommand();
        command.setBoardSize(new BoardSize(7, 7));
        command.setTreasureCardCount(12);
        command.setTotalBonusCount(5);
        command.setGameDurationInSeconds(null);

        when(sessionManager.getPlayerIdBySessionId(sessionId)).thenReturn(playerId);
        when(lobbyService.isAdmin(playerId)).thenReturn(true);

        // Act
        commandHandlerService.handleCommand(sessionId, command);

        // Assert
        verify(gameService).startGame(any(), eq(12), eq(5), isNull());
    }
}

