package mci.dibse.crazylabyrinth.gameserver.presentation.api;

import mci.dibse.crazylabyrinth.gameserver.application.dto.message.command.*;
import mci.dibse.crazylabyrinth.gameserver.application.exception.ApplicationException;
import mci.dibse.crazylabyrinth.gameserver.application.facade.GameApplicationFacade;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.shared.model.enums.CommandType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Implementation of the game API boundary (Presentation Layer).
 * <p>
 * Provides centralized command execution, exception handling, and logging.
 * This single entry point enables consistent error handling and makes it
 * easy to add new presentation layers (REST, gRPC, etc.).
 * </p>
 * <p>
 * Delegates to {@link GameApplicationFacade} for proper DDD layering:
 * <pre>
 * Presentation (GameApiImpl) → Application (GameApplicationFacade) → Domain Services
 * </pre>
 * </p>
 * <p>
 * Addresses Issue #27: No Clear Application Boundary
 * </p>
 */
@Component
public class GameApiImpl implements GameApi {

    private static final Logger log = LoggerFactory.getLogger(GameApiImpl.class);

    private final GameApplicationFacade applicationFacade;

    /**
     * Constructs the API implementation with the application facade.
     * @param applicationFacade the application facade for delegating commands
     */
    public GameApiImpl(GameApplicationFacade applicationFacade) {
        this.applicationFacade = applicationFacade;
    }

    @Override
    public <T extends Command> ApiResponse<String> executeCommand(ApiRequest<T> request) {
        String playerId = request.getPlayerId();
        T command = request.getPayload();
        String requestId = request.getRequestId();

        try {
            log.debug("Executing command: {} for player: {}", command.getType(), playerId);

            String result = routeCommand(playerId, command);

            return ApiResponse.success(result);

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
        log.debug("Get game state not yet implemented");
        return ApiResponse.error("NOT_IMPLEMENTED", "Query operations not yet implemented");
    }

    /**
     * Routes a command to the appropriate application facade method.
     * @param playerId the player ID
     * @param command the command to execute
     * @return optional result data (e.g., assigned playerId for CONNECT command)
     */
    private String routeCommand(String playerId, Command command) {
        CommandType type = command.getType();

        return switch (type) {
            case CONNECT -> applicationFacade.connectPlayer((ConnectCommand) command);
            case DISCONNECT -> {
                applicationFacade.disconnectPlayer(playerId);
                yield null;
            }
            case START_GAME -> {
                applicationFacade.startGame(playerId, (StartGameCommand) command);
                yield null;
            }
            case TOGGLE_AI -> {
                applicationFacade.toggleAiControl(playerId, ((ToggleAICommand) command).enabled());
                yield null;
            }
            case PUSH_TILE -> {
                applicationFacade.pushTile(playerId, (PushTileCommand) command);
                yield null;
            }
            case MOVE_PAWN -> {
                applicationFacade.movePawn(playerId, (MovePawnCommand) command);
                yield null;
            }
            case USE_BEAM -> {
                applicationFacade.useBeamBonus(playerId, (UseBeamCommand) command);
                yield null;
            }
            case USE_SWAP -> {
                applicationFacade.useSwapBonus(playerId, ((UseSwapCommand) command).targetPlayerId());
                yield null;
            }
            case USE_PUSH_FIXED -> {
                applicationFacade.usePushFixedBonus(playerId, (UsePushFixedCommand) command);
                yield null;
            }
            case USE_PUSH_TWICE -> {
                applicationFacade.usePushTwiceBonus(playerId);
                yield null;
            }
            default -> throw new IllegalArgumentException("Unknown command type: " + type);
        };
    }
}

