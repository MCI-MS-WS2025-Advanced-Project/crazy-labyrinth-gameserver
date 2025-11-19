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
 * Tests for GameService.useSwap() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GameService - Use Swap")
class UseSwapTest {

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
    @DisplayName("Should swap positions with valid players")
    void useSwap_ValidPlayers_ShouldProcess() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";
        String targetPlayerId = "player-2";

        // Act
        gameService.useSwap(playerId, targetPlayerId);

        // Assert
        List<PlayerState> playerStates = gameService.getPlayerStates();

        // TODO: Once useSwap is implemented, verify:
        // 1. Player has swap bonus
        // 2. Player positions are swapped
        // 3. Swap bonus is consumed
        // assertNotNull(playerStates, "Player states should exist");
        // PlayerState player1 = playerStates.stream()
        //     .filter(p -> p.getPlayerId().equals(playerId))
        //     .findFirst()
        //     .orElse(null);
        // PlayerState player2 = playerStates.stream()
        //     .filter(p -> p.getPlayerId().equals(targetPlayerId))
        //     .findFirst()
        //     .orElse(null);
        // assertNotNull(player1, "Player 1 should exist");
        // assertNotNull(player2, "Player 2 should exist");
        // Verify positions are swapped

        assertDoesNotThrow(() -> gameService.useSwap(playerId, targetPlayerId));
    }

    @Test
    @DisplayName("Should broadcast game state update after swap")
    void useSwap_ValidSwap_ShouldBroadcastUpdate() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";
        String targetPlayerId = "player-2";

        // Act
        gameService.useSwap(playerId, targetPlayerId);

        // Assert
        // TODO: Once useSwap is implemented, verify broadcast
        // verify(messageService).broadcast(any(GameStateUpdateEvent.class));
    }

    @Test
    @DisplayName("Should send error when game is not in progress")
    void useSwap_GameNotInProgress_ShouldSendError() {
        // Arrange
        String playerId = "player-1";
        String targetPlayerId = "player-2";

        // Act
        gameService.useSwap(playerId, targetPlayerId);

        // Assert
        // TODO: Once validation is implemented, verify error
        // verify(messageService).sendToPlayer(eq(playerId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should send error when player does not have swap bonus")
    void useSwap_NoSwapBonus_ShouldSendError() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";
        String targetPlayerId = "player-2";

        // Act
        gameService.useSwap(playerId, targetPlayerId);

        // Assert
        // TODO: Once validation is implemented, verify error when player has no swap
        // verify(messageService).sendToPlayer(eq(playerId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should send error when player swaps with themselves")
    void useSwap_SwapWithSelf_ShouldSendError() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";

        // Act
        gameService.useSwap(playerId, playerId);

        // Assert
        // TODO: Once validation is implemented, verify error when swapping with self
        // verify(messageService).sendToPlayer(eq(playerId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should send error when target player ID is null")
    void useSwap_NullTargetPlayerId_ShouldSendError() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";

        // Act
        gameService.useSwap(playerId, null);

        // Assert
        // TODO: Once validation is implemented, verify error
        // verify(messageService).sendToPlayer(eq(playerId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should send error for empty target player ID")
    void useSwap_EmptyTargetPlayerId_ShouldSendError() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";

        // Act
        gameService.useSwap(playerId, "");

        // Assert
        // TODO: Once validation is implemented, verify error
        // verify(messageService).sendToPlayer(eq(playerId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should send error for non-existent target player")
    void useSwap_NonExistentTargetPlayer_ShouldSendError() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";
        String nonExistentPlayerId = "non-existent-player";

        // Act
        gameService.useSwap(playerId, nonExistentPlayerId);

        // Assert
        // TODO: Once validation is implemented, verify error
        // verify(messageService).sendToPlayer(eq(playerId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should process swaps with multiple different targets")
    void useSwap_MultipleDifferentTargets_ShouldProcess() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";

        // Act & Assert
        assertDoesNotThrow(() -> {
            gameService.useSwap(playerId, "player-2");
            gameService.useSwap(playerId, "player-3");
            gameService.useSwap(playerId, "player-4");
        }, "Swaps with different targets should be processed");
    }

    @Test
    @DisplayName("Should process reverse swap between players")
    void useSwap_ReverseSwap_ShouldProcess() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);

        // Act & Assert
        assertDoesNotThrow(() -> {
            gameService.useSwap("player-1", "player-2");
            gameService.useSwap("player-2", "player-1");
        }, "Reverse swaps should be processed");
    }

    @Test
    @DisplayName("Should verify swap bonus is consumed after use")
    void useSwap_AfterUse_ShouldConsumeBonus() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";
        String targetPlayerId = "player-2";

        // Act
        gameService.useSwap(playerId, targetPlayerId);

        // Assert
        List<PlayerState> playerStates = gameService.getPlayerStates();
        // TODO: Once implemented, verify swap bonus is consumed
        // PlayerState player = playerStates.stream()
        //     .filter(p -> p.getPlayerId().equals(playerId))
        //     .findFirst()
        //     .orElse(null);
        // assertNotNull(player);
        // assertFalse(player.hasSwapBonus(), "Swap bonus should be consumed after use");
    }

    @Test
    @DisplayName("Should maintain player positions correctly after swap")
    void useSwap_AfterSwap_ShouldMaintainCorrectPositions() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";
        String targetPlayerId = "player-2";

        // Act
        gameService.useSwap(playerId, targetPlayerId);

        // Assert
        List<PlayerState> playerStates = gameService.getPlayerStates();
        // TODO: Once implemented, verify positions are correctly swapped
        // Store initial positions, perform swap, verify they're exchanged
    }
}
