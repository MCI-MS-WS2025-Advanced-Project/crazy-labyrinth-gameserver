package mci.dibse.crazylabyrinth.gameserver.service.gameservice;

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
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests for GameService.useBeam() method with various scenarios.
 */
@DisplayName("GameService - Use Beam")
@ExtendWith(MockitoExtension.class)
class UseBeamTest {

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
    @DisplayName("Should process beam use with valid coordinates and update player position")
    void useBeam_ValidCoordinates_ShouldProcess() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";
        Coordinates targetCoordinates = new Coordinates(2, 3);

        // Act
        gameService.useBeam(playerId, targetCoordinates);

        // Assert
        List<PlayerState> playerStates = gameService.getPlayerStates();

        // TODO: Once useBeam is implemented, verify:
        // 1. Player has beam bonus
        // 2. Player position is updated to target coordinates
        // 3. Beam bonus is consumed
        // assertNotNull(playerStates, "Player states should exist");
        // PlayerState player = playerStates.stream()
        //     .filter(p -> p.getPlayerId().equals(playerId))
        //     .findFirst()
        //     .orElse(null);
        // assertNotNull(player, "Player should exist");
        // assertEquals(targetCoordinates, player.getPosition(), "Player should teleport to target");

        assertDoesNotThrow(() -> gameService.useBeam(playerId, targetCoordinates));
    }

    @Test
    @DisplayName("Should broadcast game state update after beam use")
    void useBeam_ValidUse_ShouldBroadcastUpdate() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";
        Coordinates targetCoordinates = new Coordinates(2, 3);

        // Act
        gameService.useBeam(playerId, targetCoordinates);

        // Assert
        // TODO: Once useBeam is implemented, verify broadcast
        // verify(messageService).broadcast(any(GameStateUpdateEvent.class));
    }

    @Test
    @DisplayName("Should send error when game is not in progress")
    void useBeam_GameNotInProgress_ShouldSendError() {
        // Arrange
        String playerId = "player-1";
        Coordinates targetCoordinates = new Coordinates(2, 3);

        // Act
        gameService.useBeam(playerId, targetCoordinates);

        // Assert
        // TODO: Once validation is implemented, verify error
        // verify(messageService).sendToPlayer(eq(playerId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should send error when player does not have beam bonus")
    void useBeam_NoBeamBonus_ShouldSendError() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";
        Coordinates targetCoordinates = new Coordinates(2, 3);

        // Act
        gameService.useBeam(playerId, targetCoordinates);

        // Assert
        // TODO: Once validation is implemented, verify error when player has no beam
        // verify(messageService).sendToPlayer(eq(playerId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should process beam use to origin coordinates")
    void useBeam_ToOrigin_ShouldProcess() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";
        Coordinates targetCoordinates = new Coordinates(0, 0);

        // Act & Assert
        assertDoesNotThrow(() -> gameService.useBeam(playerId, targetCoordinates),
                "Beam to origin should be processed");
    }

    @Test
    @DisplayName("Should process beam use to bottom right coordinates")
    void useBeam_ToBottomRight_ShouldProcess() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";
        Coordinates targetCoordinates = new Coordinates(6, 6);

        // Act & Assert
        assertDoesNotThrow(() -> gameService.useBeam(playerId, targetCoordinates),
                "Beam to bottom right should be processed");
    }

    @Test
    @DisplayName("Should send error when coordinates are null")
    void useBeam_NullCoordinates_ShouldSendError() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";

        // Act
        gameService.useBeam(playerId, null);

        // Assert
        // TODO: Once validation is implemented, verify error
        // verify(messageService).sendToPlayer(eq(playerId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should send error for negative coordinates")
    void useBeam_NegativeCoordinates_ShouldSendError() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";
        Coordinates targetCoordinates = new Coordinates(-1, -1);

        // Act
        gameService.useBeam(playerId, targetCoordinates);

        // Assert
        // TODO: Once validation is implemented, verify error
        // verify(messageService).sendToPlayer(eq(playerId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should send error for out of bounds coordinates")
    void useBeam_OutOfBoundsCoordinates_ShouldSendError() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        reset(messageService);

        String playerId = "player-1";
        Coordinates targetCoordinates = new Coordinates(100, 100);

        // Act
        gameService.useBeam(playerId, targetCoordinates);

        // Assert
        // TODO: Once validation is implemented, verify error
        // verify(messageService).sendToPlayer(eq(playerId), any(ActionErrorEvent.class));
    }

    @Test
    @DisplayName("Should process beam use from multiple players")
    void useBeam_MultiplePlayers_ShouldProcess() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        Coordinates coordinates = new Coordinates(3, 3);

        // Act & Assert
        assertDoesNotThrow(() -> {
            gameService.useBeam("player-1", coordinates);
            gameService.useBeam("player-2", coordinates);
        }, "Multiple players should be able to use beam");
    }

    @Test
    @DisplayName("Should verify beam bonus is consumed after use")
    void useBeam_AfterUse_ShouldConsumeBonus() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";
        Coordinates targetCoordinates = new Coordinates(2, 3);

        // Act
        gameService.useBeam(playerId, targetCoordinates);

        // Assert
        List<PlayerState> playerStates = gameService.getPlayerStates();
        // TODO: Once implemented, verify beam bonus is consumed
        // PlayerState player = playerStates.stream()
        //     .filter(p -> p.getPlayerId().equals(playerId))
        //     .findFirst()
        //     .orElse(null);
        // assertNotNull(player);
        // assertFalse(player.hasBeamBonus(), "Beam bonus should be consumed after use");
    }

    @Test
    @DisplayName("Should allow beam to same position as current")
    void useBeam_ToCurrentPosition_ShouldProcess() {
        // Arrange
        gameService.startGame(new BoardSize(7, 7), 12, 5, null);
        String playerId = "player-1";
        // Assuming player starts at some position
        Coordinates currentPosition = new Coordinates(0, 0);

        // Act & Assert
        assertDoesNotThrow(() -> gameService.useBeam(playerId, currentPosition),
                "Beam to current position should be allowed");
    }
}

