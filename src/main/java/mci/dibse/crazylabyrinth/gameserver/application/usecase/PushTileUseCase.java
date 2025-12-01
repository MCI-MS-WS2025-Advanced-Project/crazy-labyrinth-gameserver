package mci.dibse.crazylabyrinth.gameserver.application.usecase;

import mci.dibse.crazylabyrinth.gameserver.application.dto.message.command.PushTileCommand;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerActionService;
import org.springframework.stereotype.Component;

/**
 * Use case for pushing a tile on the board.
 * Encapsulates the business logic for tile pushing during gameplay.
 */
@Component
public class PushTileUseCase implements UseCase<PushTileUseCase.Request, PushTileUseCase.Response> {

    private final PlayerActionService playerActionService;

    public PushTileUseCase(PlayerActionService playerActionService) {
        this.playerActionService = playerActionService;
    }

    @Override
    public Response execute(Request request) {
        playerActionService.pushTile(request.playerId(), request.command());
        return new Response(true, "Tile pushed successfully");
    }

    /**
     * Request object for pushing a tile.
     */
    public record Request(String playerId, PushTileCommand command) {}

    /**
     * Response object after pushing a tile.
     */
    public record Response(boolean success, String message) {}
}

