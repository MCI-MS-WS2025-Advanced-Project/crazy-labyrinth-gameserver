package mci.dibse.crazylabyrinth.gameserver.application.usecase;

import mci.dibse.crazylabyrinth.gameserver.application.dto.message.command.MovePawnCommand;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerActionService;
import org.springframework.stereotype.Component;

/**
 * Use case for moving a player's pawn.
 * Encapsulates the business logic for pawn movement during gameplay.
 */
@Component
public class MovePawnUseCase implements UseCase<MovePawnUseCase.Request, MovePawnUseCase.Response> {

    private final PlayerActionService playerActionService;

    public MovePawnUseCase(PlayerActionService playerActionService) {
        this.playerActionService = playerActionService;
    }

    @Override
    public Response execute(Request request) {
        playerActionService.movePawn(request.playerId(), request.command());
        return new Response(true, "Pawn moved successfully");
    }

    /**
     * Request object for moving a pawn.
     */
    public record Request(String playerId, MovePawnCommand command) {}

    /**
     * Response object after moving a pawn.
     */
    public record Response(boolean success, String message) {}
}

