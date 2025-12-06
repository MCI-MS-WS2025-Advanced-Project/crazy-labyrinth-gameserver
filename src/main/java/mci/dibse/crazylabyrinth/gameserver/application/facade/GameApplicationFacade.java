package mci.dibse.crazylabyrinth.gameserver.application.facade;

import mci.dibse.crazylabyrinth.gameserver.application.command.*;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.game.StartGameUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecuteBonusUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecuteMovePawnUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecutePushTileUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.lobby.ConnectPlayerLobbyUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.lobby.DisconnectPlayerLobbyUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.player.ReconnectPlayerGameUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.player.DisconnectPlayerGameUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.player.TogglePlayerAiControlUseCase;
import org.springframework.stereotype.Component;

/**
 * Unified Application Facade providing a single entry point to application use cases.
 * This facade establishes a clear application boundary, making the API explicit
 * and providing a stable interface for the presentation layer.
 */
@Component
public class GameApplicationFacade {

    private final ConnectPlayerLobbyUseCase connectPlayerLobbyUseCase;
    private final ReconnectPlayerGameUseCase reconnectPlayerGameUseCase;
    private final DisconnectPlayerLobbyUseCase disconnectPlayerLobbyUseCase;
    private final StartGameUseCase startGameUseCase;
    private final TogglePlayerAiControlUseCase togglePlayerAiControlUseCase;
    private final ExecutePushTileUseCase executePushTileUseCase;
    private final ExecuteMovePawnUseCase executeMovePawnUseCase;
    private final ExecuteBonusUseCase executeBonusUseCase;
    private final DisconnectPlayerGameUseCase disconnectPlayerGameUseCase;

    /**
     * Constructs the application facade with required use cases.
     */
    public GameApplicationFacade(
            ConnectPlayerLobbyUseCase connectPlayerLobbyUseCase,
            ReconnectPlayerGameUseCase reconnectPlayerGameUseCase,
            DisconnectPlayerLobbyUseCase disconnectPlayerLobbyUseCase,
            StartGameUseCase startGameUseCase,
            TogglePlayerAiControlUseCase togglePlayerAiControlUseCase,
            ExecutePushTileUseCase executePushTileUseCase,
            ExecuteMovePawnUseCase executeMovePawnUseCase,
            ExecuteBonusUseCase executeBonusUseCase,
            DisconnectPlayerGameUseCase disconnectPlayerGameUseCase) {
        this.connectPlayerLobbyUseCase = connectPlayerLobbyUseCase;
        this.reconnectPlayerGameUseCase = reconnectPlayerGameUseCase;
        this.disconnectPlayerLobbyUseCase = disconnectPlayerLobbyUseCase;
        this.startGameUseCase = startGameUseCase;
        this.togglePlayerAiControlUseCase = togglePlayerAiControlUseCase;
        this.executePushTileUseCase = executePushTileUseCase;
        this.executeMovePawnUseCase = executeMovePawnUseCase;
        this.executeBonusUseCase = executeBonusUseCase;
        this.disconnectPlayerGameUseCase = disconnectPlayerGameUseCase;
    }

    // ========== Lobby Operations ==========

    /**
     * Handles a player connecting or reconnecting to the game.
     * Routes to the appropriate use case based on whether an identifier token is provided.
     *
     * @param command the connect command with player details and optional identifier token
     * @return the player ID
     */
    public String connectPlayer(String playerIdToAssign, ConnectCommand command) {
        return connectPlayerLobbyUseCase.execute(playerIdToAssign, command);
    }

    public String reconnectPlayer(String identifierToken) {
        return reconnectPlayerGameUseCase.execute(identifierToken);
    }

    /**
     * Handles a player disconnecting from the game.
     *
     * @param playerId the ID of the disconnecting player
     */
    public void disconnectPlayer(String playerId) {
        disconnectPlayerLobbyUseCase.execute(playerId);
        disconnectPlayerGameUseCase.execute(playerId);
    }

    // ========== Game Management Operations ==========

    /**
     * Starts a new game with the provided configuration.
     *
     * @param adminId the ID of the admin player
     * @param command the start game command with configuration
     */
    public void startGame(String adminId, StartGameCommand command) {
        startGameUseCase.execute(adminId, command);
    }

    /**
     * Toggles AI control for a player.
     *
     * @param playerId the ID of the player
     * @param command the toggle AI command
     */
    public void toggleAiControl(String playerId, ToggleAICommand command) {
        togglePlayerAiControlUseCase.execute(playerId, command.enabled());
    }

    // ========== Gameplay Operations ==========

    /**
     * Handles a tile push action by a player.
     *
     * @param playerId the ID of the acting player
     * @param command the push tile command
     */
    public void pushTile(String playerId, PushTileCommand command) {
        executePushTileUseCase.execute(playerId, command);
    }

    /**
     * Handles a pawn move action by a player.
     *
     * @param playerId the ID of the acting player
     * @param command the move pawn command
     */
    public void movePawn(String playerId, MovePawnCommand command) {
        executeMovePawnUseCase.execute(playerId, command);
    }

    // ========== Bonus Operations ==========

    /**
     * Handles use of Beam bonus by a player.
     *
     * @param playerId the ID of the acting player
     * @param command the use beam command
     */
    public void useBeamBonus(String playerId, UseBeamCommand command) {
        executeBonusUseCase.executeBeam(playerId, command);
    }

    /**
     * Handles use of Swap bonus by a player.
     *
     * @param playerId the ID of the acting player
     * @param command the use swap command
     */
    public void useSwapBonus(String playerId, UseSwapCommand command) {
        executeBonusUseCase.executeSwap(playerId, command.targetPlayerId());
    }

    /**
     * Handles use of Push Fixed bonus by a player.
     *
     * @param playerId the ID of the acting player
     * @param command the use push fixed command
     */
    public void usePushFixedBonus(String playerId, UsePushFixedCommand command) {
        executeBonusUseCase.executePushFixed(playerId, command);
    }

    /**
     * Handles use of Push Twice bonus by a player.
     *
     * @param playerId the ID of the acting player
     */
    public void usePushTwiceBonus(String playerId) {
        executeBonusUseCase.executePushTwice(playerId);
    }
}
