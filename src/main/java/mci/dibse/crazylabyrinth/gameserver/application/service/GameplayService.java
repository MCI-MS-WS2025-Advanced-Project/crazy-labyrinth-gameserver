package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.dto.message.command.*;
import org.springframework.stereotype.Service;

/**
 * Facade service for handling gameplay operations.
 * Delegates to specialized services for game start, player actions, and player connections.
 * <p>
 * This service maintains backward compatibility while internally using a more modular architecture.
 * </p>
 */
@Service
public class GameplayService {

    private final GameStartService gameStartService;
    private final PlayerActionService playerActionService;
    private final PlayerConnectionService playerConnectionService;

    /**
     * Constructs a GameplayService with required dependencies.
     * @param gameStartService Service for game initialization and starting
     * @param playerActionService Service for player actions during gameplay
     * @param playerConnectionService Service for AI and connection management
     */
    public GameplayService(
            GameStartService gameStartService,
            PlayerActionService playerActionService,
            PlayerConnectionService playerConnectionService) {
        this.gameStartService = gameStartService;
        this.playerActionService = playerActionService;
        this.playerConnectionService = playerConnectionService;
    }

    /**
     * Starts a new game with the provided configuration.
     * @param adminId ID of the admin player
     * @param config Game configuration command
     */
    public void startGame(String adminId, StartGameCommand config) {
        gameStartService.startGame(adminId, config);
    }

    /**
     * Toggles AI control for a player.
     * @param playerId ID of the player
     * @param enabled true to enable AI, false to disable
     */
    public void toggleAi(String playerId, boolean enabled) {
        playerConnectionService.toggleAi(playerId, enabled);
    }

    /**
     * Handles tile push action for a player.
     * @param playerId ID of the player
     * @param cmd Push tile command
     */
    public void pushTile(String playerId, PushTileCommand cmd) {
        playerActionService.pushTile(playerId, cmd);
    }

    /**
     * Handles pawn movement for a player.
     * @param playerId ID of the player
     * @param cmd Move pawn command
     */
    public void movePawn(String playerId, MovePawnCommand cmd) {
        playerActionService.movePawn(playerId, cmd);
    }

    /**
     * Handles use of Beam bonus for a player.
     * @param playerId ID of the player
     * @param cmd Use beam command
     */
    public void useBeamBonus(String playerId, UseBeamCommand cmd) {
        playerActionService.useBeamBonus(playerId, cmd);
    }

    /**
     * Handles use of Swap bonus for a player.
     * @param playerId ID of the acting player
     * @param targetPlayerId ID of the target player
     */
    public void useSwapBonus(String playerId, String targetPlayerId) {
        playerActionService.useSwapBonus(playerId, targetPlayerId);
    }

    /**
     * Handles use of Push Fixed bonus for a player.
     * @param playerId ID of the player
     * @param cmd Use push fixed command
     */
    public void usePushFixedBonus(String playerId, UsePushFixedCommand cmd) {
        playerActionService.usePushFixedBonus(playerId, cmd);
    }

    /**
     * Handles use of Push Twice bonus for a player.
     * @param playerId ID of the player
     */
    public void usePushTwiceBonus(String playerId) {
        playerActionService.usePushTwiceBonus(playerId);
    }

    /**
     * Handles player disconnection during the game.
     * @param playerId ID of the disconnected player
     */
    public void handlePlayerDisconnect(String playerId) {
        playerConnectionService.handlePlayerDisconnect(playerId);
    }
}
