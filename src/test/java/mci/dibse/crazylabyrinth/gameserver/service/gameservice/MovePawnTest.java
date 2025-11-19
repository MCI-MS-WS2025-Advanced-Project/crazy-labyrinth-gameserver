package mci.dibse.crazylabyrinth.gameserver.service.gameservice;

import mci.dibse.crazylabyrinth.gameserver.message.event.ActionErrorEvent;
import mci.dibse.crazylabyrinth.gameserver.model.BoardSize;
import mci.dibse.crazylabyrinth.gameserver.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerState;
import mci.dibse.crazylabyrinth.gameserver.service.GameService;
import mci.dibse.crazylabyrinth.gameserver.service.GameServiceImpl;
import mci.dibse.crazylabyrinth.gameserver.service.EventMessageService;
import mci.dibse.crazylabyrinth.gameserver.service.PathfindingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Tests for GameService.movePawn() method with various scenarios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GameService - Move Pawn")
class MovePawnTest {

    @Mock
    private EventMessageService messageService;

    @Mock
    private PathfindingService pathfindingService;

    private GameService gameService;

    @BeforeEach
    void setUp() {
        gameService = new GameServiceImpl(messageService, pathfindingService);
        reset(messageService, pathfindingService);
    }

    @Test
    @DisplayName("Should send error when game is not in progress")
    void movePawn_GameNotInProgress_ShouldSendError() {
        // Arrange
        String playerId = "player-1";
        Coordinates targetCoordinates = new Coordinates(2, 3);

        // Act
        gameService.movePawn(playerId, targetCoordinates);

        // Assert
        ArgumentCaptor<ActionErrorEvent> errorCaptor = ArgumentCaptor.forClass(ActionErrorEvent.class);
        verify(messageService).sendEventToPlayer(eq(playerId), errorCaptor.capture());

        ActionErrorEvent errorEvent = errorCaptor.getValue();
        assertNotNull(errorEvent, "Error event should not be null");
        assertEquals("Game not in progress", errorEvent.getMessage(), "Error message should indicate game not in progress");

        // Verify no broadcast was made
        verify(messageService, never()).broadcastEvent(any());
    }

    @Test
    @DisplayName("Should process valid move and update player position")
    void movePawn_ValidMove_ShouldProcess() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";
        Coordinates targetCoordinates = new Coordinates(2, 3);

        // Act
        gameService.movePawn(playerId, targetCoordinates);

        // Assert
        List<PlayerState> playerStates = gameService.getPlayerStates();

        // TODO: Once movePawn is implemented, verify:
        // 1. Player position has been updated
        // 2. Game state has been updated
        // assertNotNull(playerStates, "Player states should exist");
        // PlayerState player = playerStates.stream()
        //     .filter(p -> p.getPlayerId().equals(playerId))
        //     .findFirst()
        //     .orElse(null);
        // assertNotNull(player, "Player should exist in game");
        // assertEquals(targetCoordinates, player.getPosition(), "Player position should be updated");

        // For now, just verify it doesn't throw
        assertDoesNotThrow(() -> gameService.movePawn(playerId, targetCoordinates));
    }

    @Test
    @DisplayName("Should broadcast game state update after valid move")
    void movePawn_ValidMove_ShouldBroadcastUpdate() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";
        Coordinates targetCoordinates = new Coordinates(2, 3);

        // Act
        gameService.movePawn(playerId, targetCoordinates);

        // Assert
        // TODO: Once movePawn is implemented, verify broadcast
        // verify(messageService).broadcast(any(GameStateUpdateEvent.class));
    }

    @Test
    @DisplayName("Should process move to origin")
    void movePawn_MoveToOrigin_ShouldProcess() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";
        Coordinates targetCoordinates = new Coordinates(0, 0);

        // Act & Assert
        assertDoesNotThrow(() -> gameService.movePawn(playerId, targetCoordinates),
                "Move to origin should be processed");
    }

    @Test
    @DisplayName("Should process move to bottom right")
    void movePawn_MoveToBottomRight_ShouldProcess() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";
        Coordinates targetCoordinates = new Coordinates(6, 6);

        // Act & Assert
        assertDoesNotThrow(() -> gameService.movePawn(playerId, targetCoordinates),
                "Move to bottom right should be processed");
    }

    @Test
    @DisplayName("Should process move to center coordinates")
    void movePawn_MoveToCenter_ShouldProcess() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";
        Coordinates targetCoordinates = new Coordinates(3, 3);

        // Act & Assert
        assertDoesNotThrow(() -> gameService.movePawn(playerId, targetCoordinates),
                "Move to center should be processed");
    }

    @Test
    @DisplayName("Should send error for negative coordinates")
    void movePawn_NegativeCoordinates_ShouldSendError() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";
        Coordinates targetCoordinates = new Coordinates(-1, -1);

        // Act
        gameService.movePawn(playerId, targetCoordinates);

        // Assert
        // TODO: Once validation is implemented, verify error is sent
        // verify(messageService).sendToPlayer(eq(playerId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should send error for out of bounds coordinates")
    void movePawn_OutOfBoundsCoordinates_ShouldSendError() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";
        Coordinates targetCoordinates = new Coordinates(100, 100);

        // Act
        gameService.movePawn(playerId, targetCoordinates);

        // Assert
        // TODO: Once validation is implemented, verify error is sent
        // verify(messageService).sendToPlayer(eq(playerId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should send error when coordinates are null")
    void movePawn_NullCoordinates_ShouldSendError() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";

        // Act
        gameService.movePawn(playerId, null);

        // Assert
        // TODO: Once validation is implemented, verify error is sent
        // verify(messageService).sendToPlayer(eq(playerId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should process moves from different players")
    void movePawn_DifferentPlayers_ShouldProcess() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        Coordinates coordinates = new Coordinates(2, 3);

        // Act & Assert
        assertDoesNotThrow(() -> {
            gameService.movePawn("player-1", coordinates);
            gameService.movePawn("player-2", coordinates);
            gameService.movePawn("player-3", coordinates);
        }, "Moves from different players should be processed");
    }

    @Test
    @DisplayName("Should process multiple moves to same coordinates")
    void movePawn_SameCoordinatesMultipleTimes_ShouldProcess() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";
        Coordinates targetCoordinates = new Coordinates(2, 3);

        // Act & Assert
        assertDoesNotThrow(() -> {
            gameService.movePawn(playerId, targetCoordinates);
            gameService.movePawn(playerId, targetCoordinates);
        }, "Multiple moves to same coordinates should be processed");
    }

    @Test
    @DisplayName("Should validate move is reachable via pathfinding")
    void movePawn_UnreachablePosition_ShouldSendError() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";
        // This would be a position not reachable from the player's current location
        Coordinates unreachableCoordinates = new Coordinates(6, 6);

        // Act
        gameService.movePawn(playerId, unreachableCoordinates);

        // Assert
        // TODO: Once pathfinding validation is implemented, verify error is sent
        // verify(messageService).sendToPlayer(eq(playerId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should check if treasure is collected after move")
    void movePawn_MoveToTreasure_ShouldCollectTreasure() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";
        // Assume this is a coordinate with a treasure
        Coordinates treasureCoordinates = new Coordinates(2, 3);

        // Act
        gameService.movePawn(playerId, treasureCoordinates);

        // Assert
        List<PlayerState> playerStates = gameService.getPlayerStates();
        // TODO: Once treasure collection is implemented, verify:
        // PlayerState player = playerStates.stream()
        //     .filter(p -> p.getPlayerId().equals(playerId))
        //     .findFirst()
        //     .orElse(null);
        // assertNotNull(player);
        // Verify treasure count increased if appropriate
    }
}


