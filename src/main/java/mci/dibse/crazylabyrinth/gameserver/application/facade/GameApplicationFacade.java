package mci.dibse.crazylabyrinth.gameserver.application.facade;

import mci.dibse.crazylabyrinth.gameserver.application.command.*;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameplayService;
import mci.dibse.crazylabyrinth.gameserver.application.service.LobbyService;
import org.springframework.stereotype.Component;

/**
 * Unified Application Facade providing a single entry point to application services.
 * <p>
 * This facade establishes a clear application boundary, making the API explicit
 * and providing a stable interface for the presentation layer.
 * </p>
 * <p>
 * Benefits:
 * - Single point of entry for all application operations
 * - Encapsulates service orchestration
 * - Provides API versioning foundation
 * - Easier to add cross-cutting concerns (logging, security, rate limiting)
 * - Clear contract for external consumers
 * </p>
 * <p>
 * Addresses Issue #27: No Clear Application Boundary
 * </p>
 */
@Component
public class GameApplicationFacade {

    private final LobbyService lobbyService;
    private final GameplayService gameplayService;

    /**
     * Constructs the application facade with required services.
     * @param lobbyService service for lobby operations
     * @param gameplayService service for gameplay operations
     */
    public GameApplicationFacade(LobbyService lobbyService, GameplayService gameplayService) {
        this.lobbyService = lobbyService;
        this.gameplayService = gameplayService;
    }

    // ========== Lobby Operations ==========

    /**
     * Handles a player connecting to the game lobby.
     * @param command the connect command with player details
     * @return the assigned player ID
     */
    public String connectPlayer(ConnectCommand command) {
        return lobbyService.handleConnect(command);
    }

    /**
     * Handles a player disconnecting from the game.
     * @param playerId the ID of the disconnecting player
     */
    public void disconnectPlayer(String playerId) {
        lobbyService.handleDisconnect(playerId);
        gameplayService.handlePlayerDisconnect(playerId);
    }

    // ========== Game Management Operations ==========

    /**
     * Starts a new game with the provided configuration.
     * @param adminId the ID of the admin player
     * @param command the start game command with configuration
     */
    public void startGame(String adminId, StartGameCommand command) {
        gameplayService.startGame(adminId, command);
    }

    /**
     * Toggles AI control for a player.
     * @param playerId the ID of the player
     * @param command the toggle AI command
     */
    public void toggleAiControl(String playerId, ToggleAICommand command) {
        gameplayService.toggleAi(playerId, command.enabled());
    }

    // ========== Gameplay Operations ==========

    /**
     * Handles a tile push action by a player.
     * @param playerId the ID of the acting player
     * @param command the push tile command
     */
    public void pushTile(String playerId, PushTileCommand command) {
        gameplayService.pushTile(playerId, command);
    }

    /**
     * Handles a pawn move action by a player.
     * @param playerId the ID of the acting player
     * @param command the move pawn command
     */
    public void movePawn(String playerId, MovePawnCommand command) {
        gameplayService.movePawn(playerId, command);
    }

    // ========== Bonus Operations ==========

    /**
     * Handles use of Beam bonus by a player.
     * @param playerId the ID of the acting player
     * @param command the use beam command
     */
    public void useBeamBonus(String playerId, UseBeamCommand command) {
        gameplayService.useBeamBonus(playerId, command);
    }

    /**
     * Handles use of Swap bonus by a player.
     * @param playerId the ID of the acting player
     * @param command the use swap command
     */
    public void useSwapBonus(String playerId, UseSwapCommand command) {
        gameplayService.useSwapBonus(playerId, command.targetPlayerId());
    }

    /**
     * Handles use of Push Fixed bonus by a player.
     * @param playerId the ID of the acting player
     * @param command the use push fixed command
     */
    public void usePushFixedBonus(String playerId, UsePushFixedCommand command) {
        gameplayService.usePushFixedBonus(playerId, command);
    }

    /**
     * Handles use of Push Twice bonus by a player.
     * @param playerId the ID of the acting player
     * @param command the use push twice command
     */
    public void usePushTwiceBonus(String playerId, UsePushTwiceCommand command) {
        gameplayService.usePushTwiceBonus(playerId);
    }
}

