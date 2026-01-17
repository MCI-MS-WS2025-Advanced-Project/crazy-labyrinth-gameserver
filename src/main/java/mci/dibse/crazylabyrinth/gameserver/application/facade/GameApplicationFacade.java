package mci.dibse.crazylabyrinth.gameserver.application.facade;

import mci.dibse.crazylabyrinth.gameserver.application.command.*;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.game.StartGameUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecuteBonusUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecuteMovePawnUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecutePushTileUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay.ExecuteRotateTileUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.lobby.ConnectPlayerLobbyUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.lobby.DisconnectPlayerLobbyUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.player.ReconnectPlayerGameUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.player.DisconnectPlayerGameUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.player.TogglePlayerAiControlUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Unified Application Facade providing a single entry point to application use cases.
 * This facade establishes a clear application boundary, making the API explicit
 * and providing a stable interface for the presentation layer.
 */
@Component
public class GameApplicationFacade {

    private static final Logger log = LoggerFactory.getLogger(GameApplicationFacade.class);

    private final ConnectPlayerLobbyUseCase connectPlayerLobbyUseCase;
    private final ReconnectPlayerGameUseCase reconnectPlayerGameUseCase;
    private final DisconnectPlayerLobbyUseCase disconnectPlayerLobbyUseCase;
    private final StartGameUseCase startGameUseCase;
    private final TogglePlayerAiControlUseCase togglePlayerAiControlUseCase;
    private final ExecuteRotateTileUseCase executeRotateTileUseCase;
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
            ExecuteRotateTileUseCase executeRotateTileUseCase,
            ExecutePushTileUseCase executePushTileUseCase,
            ExecuteMovePawnUseCase executeMovePawnUseCase,
            ExecuteBonusUseCase executeBonusUseCase,
            DisconnectPlayerGameUseCase disconnectPlayerGameUseCase) {
        this.connectPlayerLobbyUseCase = connectPlayerLobbyUseCase;
        this.reconnectPlayerGameUseCase = reconnectPlayerGameUseCase;
        this.disconnectPlayerLobbyUseCase = disconnectPlayerLobbyUseCase;
        this.startGameUseCase = startGameUseCase;
        this.togglePlayerAiControlUseCase = togglePlayerAiControlUseCase;
        this.executeRotateTileUseCase = executeRotateTileUseCase;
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
        log.info("Connecting player: username={}", command.username());
        String playerId = connectPlayerLobbyUseCase.execute(playerIdToAssign, command);
        log.info("Player connected successfully: playerId={}", playerId);
        return playerId;
    }

    /**
     * Handles a player reconnecting to an ongoing game.
     *
     * @param identifierToken the identifier token for reconnection
     * @return the player ID associated with the token
     */
    public String reconnectPlayer(String identifierToken) {
        log.info("Attempting player reconnection with token");
        String playerId = reconnectPlayerGameUseCase.execute(identifierToken);
        log.info("Player reconnected successfully: playerId={}", playerId);
        return playerId;
    }

    /**
     * Handles a player disconnecting from the game.
     *
     * @param command the disconnect command with player ID and intentional flag
     */
    public void disconnectPlayer(DisconnectCommand command) {
        log.info("Disconnecting player: playerId={}, intentional={}", command.playerId(), command.intentional());
        disconnectPlayerLobbyUseCase.execute(command.playerId());
        disconnectPlayerGameUseCase.execute(command.playerId(), command.intentional());
    }

    // ========== Game Management Operations ==========

    /**
     * Starts a new game with the provided configuration.
     *
     * @param command the start game command with admin player ID and configuration
     */
    public void startGame(StartGameCommand command) {
        log.info("Starting game: adminPlayerId={}, boardSize={}x{}",
                command.adminPlayerId(), command.boardSize().rows(), command.boardSize().cols());
        startGameUseCase.execute(command.adminPlayerId(), command);
        log.info("Game started successfully");
    }

    /**
     * Toggles AI control for a player.
     *
     * @param command the toggle AI command with player ID
     */
    public void toggleAiControl(ToggleAICommand command) {
        log.info("Toggling AI control: playerId={}, enabled={}", command.playerId(), command.enabled());
        togglePlayerAiControlUseCase.execute(command.playerId(), command.enabled());
    }

    // ========== Gameplay Operations ==========

    /**
     * Handles a tile rotation action by a player.
     *
     * @param command the rotate tile command with player ID
     */
    public void rotateTile(RotateTileCommand command) {
        log.debug("Rotating tile: playerId={}", command.playerId());
        executeRotateTileUseCase.execute(command.playerId());
    }

    /**
     * Handles a tile push action by a player.
     *
     * @param command the push tile command with player ID
     */
    public void pushTile(PushTileCommand command) {
        log.debug("Pushing tile: playerId={}, index={}, direction={}",
                command.playerId(), command.rowOrColIndex(), command.direction());
        executePushTileUseCase.execute(command.playerId(), command);
    }

    /**
     * Handles a pawn move action by a player.
     *
     * @param command the move pawn command with player ID
     */
    public void movePawn(MovePawnCommand command) {
        log.debug("Moving pawn: playerId={}, target={}", command.playerId(), command.targetCoordinates());
        executeMovePawnUseCase.execute(command.playerId(), command);
    }

    // ========== Bonus Operations ==========

    /**
     * Handles use of Beam bonus by a player.
     *
     * @param command the use beam command with player ID
     */
    public void useBeamBonus(UseBeamCommand command) {
        log.info("Using BEAM bonus: playerId={}, target={}", command.playerId(), command.targetCoordinates());
        executeBonusUseCase.executeBeam(command.playerId(), command);
    }

    /**
     * Handles use of Swap bonus by a player.
     *
     * @param command the use swap command with player ID
     */
    public void useSwapBonus(UseSwapCommand command) {
        log.info("Using SWAP bonus: playerId={}, targetPlayerId={}", command.playerId(), command.targetPlayerId());
        executeBonusUseCase.executeSwap(command.playerId(), command.targetPlayerId());
    }

    /**
     * Handles use of Push Fixed bonus by a player.
     *
     * @param command the use push fixed command with player ID
     */
    public void usePushFixedBonus(UsePushFixedCommand command) {
        log.info("Using PUSH_FIXED bonus: playerId={}, index={}, direction={}",
                command.playerId(), command.rowOrColIndex(), command.direction());
        executeBonusUseCase.executePushFixed(command.playerId(), command);
    }

    /**
     * Handles use of Push Twice bonus by a player.
     *
     * @param command the use push twice command with player ID
     */
    public void usePushTwiceBonus(UsePushTwiceCommand command) {
        log.info("Using PUSH_TWICE bonus: playerId={}", command.playerId());
        executeBonusUseCase.executePushTwice(command.playerId());
    }
}