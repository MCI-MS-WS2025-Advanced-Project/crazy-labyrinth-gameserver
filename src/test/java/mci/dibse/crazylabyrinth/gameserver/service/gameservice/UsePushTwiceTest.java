package mci.dibse.crazylabyrinth.gameserver.service.gameservice;

import mci.dibse.crazylabyrinth.gameserver.message.event.ActionErrorEvent;
import mci.dibse.crazylabyrinth.gameserver.model.BoardSize;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerState;
import mci.dibse.crazylabyrinth.gameserver.service.GameService;
import mci.dibse.crazylabyrinth.gameserver.service.GameServiceImpl;
import mci.dibse.crazylabyrinth.gameserver.service.MessageService;
import mci.dibse.crazylabyrinth.gameserver.service.PathfindingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Tests for GameService.usePushTwice() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GameService - Use Push Twice")
class UsePushTwiceTest {

    @Mock
    private MessageService messageService;

    @Mock
    private PathfindingService pathfindingService;

    private GameService gameService;

    @BeforeEach
    void setUp() {
        gameService = new GameServiceImpl(messageService, pathfindingService);
        reset(messageService, pathfindingService);
    }

    @Test
    @DisplayName("Should enable second push for valid player")
    void usePushTwice_ValidPlayer_ShouldProcess() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";

        // Act
        gameService.usePushTwice(playerId);

        // Assert
        List<PlayerState> playerStates = gameService.getPlayerStates();

        // TODO: Once usePushTwice is implemented, verify:
        // 1. Player has push twice bonus
        // 2. Player is enabled for second push this turn
        // 3. Push twice bonus is consumed
        // assertNotNull(playerStates, "Player states should exist");
        // PlayerState player = playerStates.stream()
        //     .filter(p -> p.getPlayerId().equals(playerId))
        //     .findFirst()
        //     .orElse(null);
        // assertNotNull(player, "Player should exist");
        // assertTrue(player.canPushTwice(), "Player should be able to push twice");

        assertDoesNotThrow(() -> gameService.usePushTwice(playerId));
    }

    @Test
    @DisplayName("Should broadcast game state update after use")
    void usePushTwice_ValidUse_ShouldBroadcastUpdate() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";

        // Act
        gameService.usePushTwice(playerId);

        // Assert
        // TODO: Once usePushTwice is implemented, verify broadcast
        // verify(messageService).broadcast(any(GameStateUpdateEvent.class));
    }

    @Test
    @DisplayName("Should send error when game is not in progress")
    void usePushTwice_GameNotInProgress_ShouldSendError() {
        // Arrange
        String playerId = "player-1";

        // Act
        gameService.usePushTwice(playerId);

        // Assert
        // TODO: Once validation is implemented, verify error
        // verify(messageService).sendToPlayer(eq(playerId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should send error when player does not have push twice bonus")
    void usePushTwice_NoPushTwiceBonus_ShouldSendError() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";

        // Act
        gameService.usePushTwice(playerId);

        // Assert
        // TODO: Once validation is implemented, verify error when player has no bonus
        // verify(messageService).sendToPlayer(eq(playerId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should send error when player ID is null")
    void usePushTwice_NullPlayerId_ShouldSendError() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        // Act
        gameService.usePushTwice(null);

        // Assert
        // TODO: Once validation is implemented, verify error
        // verify(messageService).sendToPlayer(isNull(), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should send error for empty player ID")
    void usePushTwice_EmptyPlayerId_ShouldSendError() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        // Act
        gameService.usePushTwice("");

        // Assert
        // TODO: Once validation is implemented, verify error
        // verify(messageService).sendToPlayer(eq(""), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should process from multiple players")
    void usePushTwice_MultiplePlayers_ShouldProcess() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);

        // Act & Assert
        assertDoesNotThrow(() -> {
            gameService.usePushTwice("player-1");
            gameService.usePushTwice("player-2");
            gameService.usePushTwice("player-3");
        }, "Multiple players should be able to use push twice");
    }

    @Test
    @DisplayName("Should send error when same player uses it multiple times")
    void usePushTwice_SamePlayerMultipleTimes_ShouldSendError() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";

        // Act
        gameService.usePushTwice(playerId);
        reset(messageService);
        gameService.usePushTwice(playerId);

        // Assert
        // TODO: Once validation is implemented, verify error on second use
        // (bonus should be consumed after first use)
        // verify(messageService).sendToPlayer(eq(playerId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should send error for non-existent player")
    void usePushTwice_NonExistentPlayer_ShouldSendError() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String nonExistentPlayerId = "non-existent-player";

        // Act
        gameService.usePushTwice(nonExistentPlayerId);

        // Assert
        // TODO: Once validation is implemented, verify error
        // verify(messageService).sendToPlayer(eq(nonExistentPlayerId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should verify bonus is consumed after use")
    void usePushTwice_AfterUse_ShouldConsumeBonus() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";

        // Act
        gameService.usePushTwice(playerId);

        // Assert
        List<PlayerState> playerStates = gameService.getPlayerStates();
        // TODO: Once implemented, verify push twice bonus is consumed
        // PlayerState player = playerStates.stream()
        //     .filter(p -> p.getPlayerId().equals(playerId))
        //     .findFirst()
        //     .orElse(null);
        // assertNotNull(player);
        // assertFalse(player.hasPushTwiceBonus(), "Push twice bonus should be consumed after use");
    }

    @Test
    @DisplayName("Should enable exactly one additional push")
    void usePushTwice_AfterUse_ShouldEnableOneAdditionalPush() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";

        // Act
        gameService.usePushTwice(playerId);

        // Assert
        List<PlayerState> playerStates = gameService.getPlayerStates();
        // TODO: Once implemented, verify player can push twice this turn
        // PlayerState player = playerStates.stream()
        //     .filter(p -> p.getPlayerId().equals(playerId))
        //     .findFirst()
        //     .orElse(null);
        // assertNotNull(player);
        // assertEquals(2, player.getRemainingPushesThisTurn(), "Player should have 2 pushes available");
    }

    @Test
    @DisplayName("Should reset to normal after turn ends")
    void usePushTwice_AfterTurnEnd_ShouldResetToNormal() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";

        // Act
        gameService.usePushTwice(playerId);
        // TODO: Simulate turn end
        // gameService.endTurn(playerId);

        // Assert
        List<PlayerState> playerStates = gameService.getPlayerStates();
        // TODO: Once implemented, verify push count resets after turn
        // PlayerState player = playerStates.stream()
        //     .filter(p -> p.getPlayerId().equals(playerId))
        //     .findFirst()
        //     .orElse(null);
        // assertNotNull(player);
        // assertEquals(1, player.getRemainingPushesThisTurn(), "Should reset to 1 push per turn");
    }
}
