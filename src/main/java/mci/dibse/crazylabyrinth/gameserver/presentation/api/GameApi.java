package mci.dibse.crazylabyrinth.gameserver.presentation.api;

import mci.dibse.crazylabyrinth.gameserver.application.dto.message.command.Command;

/**
 * Interface defining the clear boundary for game API operations.
 * <p>
 * This interface provides a single entry point to the application layer,
 * enabling clean separation of concerns, centralized exception handling,
 * and future extensibility (e.g., adding REST API alongside WebSocket).
 * </p>
 * <p>
 * Addresses Issue #27: No Clear Application Boundary
 * </p>
 */
public interface GameApi {

    /**
     * Executes a game command from a player.
     * <p>
     * This is the single entry point for all game commands. The implementation
     * handles routing to appropriate services, exception handling, and
     * cross-cutting concerns like logging and validation.
     * </p>
     * @param request the API request containing player ID and command
     * @param <T> the type of the command
     * @return ApiResponse indicating success or failure, with optional data (e.g., playerId for CONNECT)
     */
    <T extends Command> ApiResponse<String> executeCommand(ApiRequest<T> request);

    /**
     * Gets the current game state for a player.
     * <p>
     * Future enhancement for read operations (CQRS pattern).
     * </p>
     * @param playerId the player ID
     * @return ApiResponse with game state data
     */
    ApiResponse<Object> getGameState(String playerId);
}

