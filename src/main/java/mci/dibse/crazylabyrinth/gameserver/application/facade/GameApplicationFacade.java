package mci.dibse.crazylabyrinth.gameserver.application.facade;

import mci.dibse.crazylabyrinth.gameserver.application.command.*;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.game.StartGameUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecuteBonusUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecuteMovePawnUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecutePushTileUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.lobby.ConnectPlayerUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.lobby.DisconnectPlayerUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.player.HandlePlayerDisconnectionUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.player.TogglePlayerAiControlUseCase;
import org.springframework.stereotype.Component;

/**
 * Unified Application Facade providing a single entry point to application use cases.
 * <p>
 * This facade establishes a clear application boundary, making the API explicit
 * and providing a stable interface for the presentation layer.
 * Delegates to focused use cases following DDD and hexagonal architecture principles.
 * </p>
 * <p>
 * Benefits:
 * - Single point of entry for all application operations
 * - Encapsulates use case orchestration
 * - Provides API versioning foundation
 * - Easier to add cross-cutting concerns (logging, security, rate limiting)
 * - Clear contract for external consumers
 * - Explicit use case pattern makes operations discoverable
 * </p>
 */
@Component
public class GameApplicationFacade {

    private final ConnectPlayerUseCase connectPlayerUseCase;
    private final DisconnectPlayerUseCase disconnectPlayerUseCase;
    private final StartGameUseCase startGameUseCase;
    private final TogglePlayerAiControlUseCase togglePlayerAiControlUseCase;
    private final ExecutePushTileUseCase executePushTileUseCase;
    private final ExecuteMovePawnUseCase executeMovePawnUseCase;
    private final ExecuteBonusUseCase executeBonusUseCase;
    private final HandlePlayerDisconnectionUseCase handlePlayerDisconnectionUseCase;

    /**
     * Constructs the application facade with required use cases.
     */
    public GameApplicationFacade(
            ConnectPlayerUseCase connectPlayerUseCase,
            DisconnectPlayerUseCase disconnectPlayerUseCase,
            StartGameUseCase startGameUseCase,
            TogglePlayerAiControlUseCase togglePlayerAiControlUseCase,
            ExecutePushTileUseCase executePushTileUseCase,
            ExecuteMovePawnUseCase executeMovePawnUseCase,
            ExecuteBonusUseCase executeBonusUseCase,
            HandlePlayerDisconnectionUseCase handlePlayerDisconnectionUseCase) {
        this.connectPlayerUseCase = connectPlayerUseCase;
        this.disconnectPlayerUseCase = disconnectPlayerUseCase;
        this.startGameUseCase = startGameUseCase;
        this.togglePlayerAiControlUseCase = togglePlayerAiControlUseCase;
        this.executePushTileUseCase = executePushTileUseCase;
        this.executeMovePawnUseCase = executeMovePawnUseCase;
        this.executeBonusUseCase = executeBonusUseCase;
        this.handlePlayerDisconnectionUseCase = handlePlayerDisconnectionUseCase;
    }

    // ========== Lobby Operations ==========

    /**
     * Handles a player connecting to the game lobby.
     * @param command the connect command with player details
     * @return the assigned player ID
     */
    public String connectPlayer(ConnectCommand command) {
        return connectPlayerUseCase.execute(command);
    }

    /**
     * Handles a player disconnecting from the game.
     * Delegates to lobby disconnect for lobby phase and gameplay disconnect for active game.
     * @param playerId the ID of the disconnecting player
     */
    public void disconnectPlayer(String playerId) {
        disconnectPlayerUseCase.execute(playerId);
        handlePlayerDisconnectionUseCase.execute(playerId);
    }

    // ========== Game Management Operations ==========

    /**
     * Starts a new game with the provided configuration.
     * @param adminId the ID of the admin player
     * @param command the start game command with configuration
     */
    public void startGame(String adminId, StartGameCommand command) {
        startGameUseCase.execute(adminId, command);
    }

    /**
     * Toggles AI control for a player.
     * @param playerId the ID of the player
     * @param command the toggle AI command
     */
    public void toggleAiControl(String playerId, ToggleAICommand command) {
        togglePlayerAiControlUseCase.execute(playerId, command.enabled());
    }

    // ========== Gameplay Operations ==========

    /**
     * Handles a tile push action by a player.
     * @param playerId the ID of the acting player
     * @param command the push tile command
     */
    public void pushTile(String playerId, PushTileCommand command) {
        executePushTileUseCase.execute(playerId, command);
    }

    /**
     * Handles a pawn move action by a player.
     * @param playerId the ID of the acting player
     * @param command the move pawn command
     */
    public void movePawn(String playerId, MovePawnCommand command) {
        executeMovePawnUseCase.execute(playerId, command);
    }

    // ========== Bonus Operations ==========

    /**
     * Handles use of Beam bonus by a player.
     * @param playerId the ID of the acting player
     * @param command the use beam command
     */
    public void useBeamBonus(String playerId, UseBeamCommand command) {
        executeBonusUseCase.executeBeam(playerId, command);
    }

    /**
     * Handles use of Swap bonus by a player.
     * @param playerId the ID of the acting player
     * @param command the use swap command
     */
    public void useSwapBonus(String playerId, UseSwapCommand command) {
        executeBonusUseCase.executeSwap(playerId, command.targetPlayerId());
    }

    /**
     * Handles use of Push Fixed bonus by a player.
     * @param playerId the ID of the acting player
     * @param command the use push fixed command
     */
    public void usePushFixedBonus(String playerId, UsePushFixedCommand command) {
        executeBonusUseCase.executePushFixed(playerId, command);
    }

    /**
     * Handles use of Push Twice bonus by a player.
     * @param playerId the ID of the acting player
     * @param command the use push twice command
     */
    public void usePushTwiceBonus(String playerId, UsePushTwiceCommand command) {
        executeBonusUseCase.executePushTwice(playerId);
    }
}

