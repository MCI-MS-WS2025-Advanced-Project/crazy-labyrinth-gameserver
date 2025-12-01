package mci.dibse.crazylabyrinth.gameserver.presentation.api;

import mci.dibse.crazylabyrinth.gameserver.application.dto.message.command.*;
import mci.dibse.crazylabyrinth.gameserver.application.exception.ApplicationException;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameplayService;
import mci.dibse.crazylabyrinth.gameserver.application.service.LobbyService;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.CommandType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Implementation of the game API boundary.
 * <p>
 * Provides centralized command execution, exception handling, and logging.
 * This single entry point enables consistent error handling and makes it
 * easy to add new presentation layers (REST, gRPC, etc.).
 * </p>
 * <p>
 * Addresses Issue #27: No Clear Application Boundary
 * </p>
 */
@Component
public class GameApiImpl implements GameApi {

    private static final Logger log = LoggerFactory.getLogger(GameApiImpl.class);

    private final GameplayService gameplayService;
    private final LobbyService lobbyService;

    /**
     * Constructs the API implementation with required services.
     * @param gameplayService the gameplay service
     * @param lobbyService the lobby service
     */
    public GameApiImpl(GameplayService gameplayService, LobbyService lobbyService) {
        this.gameplayService = gameplayService;
        this.lobbyService = lobbyService;
    }

    @Override
    public <T extends Command> ApiResponse<Void> executeCommand(ApiRequest<T> request) {
        String playerId = request.getPlayerId();
        T command = request.getPayload();
        String requestId = request.getRequestId();

        try {
            log.debug("Executing command: {} for player: {}", command.getType(), playerId);

            // Route command to appropriate service
            routeCommand(playerId, command);

            return ApiResponse.success();

        } catch (GameException e) {
            log.warn("Game exception for player {}: {}", playerId, e.getMessage());
            return ApiResponse.error(e.getClass().getSimpleName(), e.getMessage(), requestId);

        } catch (ApplicationException e) {
            log.warn("Application exception for player {}: {}", playerId, e.getMessage());
            return ApiResponse.error(e.getClass().getSimpleName(), e.getMessage(), requestId);

        } catch (Exception e) {
            log.error("Unexpected error executing command for player {}", playerId, e);
            return ApiResponse.error("INTERNAL_ERROR", "An unexpected error occurred", requestId);
        }
    }

    @Override
    public ApiResponse<Object> getGameState(String playerId) {
        // TODO: Implement for CQRS read model (Issue #25)
        log.debug("Get game state not yet implemented");
        return ApiResponse.error("NOT_IMPLEMENTED", "Query operations not yet implemented");
    }

    /**
     * Routes a command to the appropriate service method.
     * @param playerId the player ID
     * @param command the command to execute
     */
    private void routeCommand(String playerId, Command command) {
        CommandType type = command.getType();

        switch (type) {
            case CONNECT -> lobbyService.handleConnect((ConnectCommand) command);
            case DISCONNECT -> lobbyService.handleDisconnect(playerId);
            case START_GAME -> gameplayService.startGame(playerId, (StartGameCommand) command);
            case TOGGLE_AI -> gameplayService.toggleAi(playerId, ((ToggleAICommand) command).isEnabled());
            case PUSH_TILE -> gameplayService.pushTile(playerId, (PushTileCommand) command);
            case MOVE_PAWN -> gameplayService.movePawn(playerId, (MovePawnCommand) command);
            case USE_BEAM -> gameplayService.useBeamBonus(playerId, (UseBeamCommand) command);
            case USE_SWAP -> gameplayService.useSwapBonus(playerId, ((UseSwapCommand) command).getTargetPlayerId());
            case USE_PUSH_FIXED -> gameplayService.usePushFixedBonus(playerId, (UsePushFixedCommand) command);
            case USE_PUSH_TWICE -> gameplayService.usePushTwiceBonus(playerId);
            default -> throw new IllegalArgumentException("Unknown command type: " + type);
        }
    }
}

