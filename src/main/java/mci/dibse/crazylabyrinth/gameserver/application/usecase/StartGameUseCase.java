package mci.dibse.crazylabyrinth.gameserver.application.usecase;

import mci.dibse.crazylabyrinth.gameserver.application.dto.message.command.StartGameCommand;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameStartService;
import org.springframework.stereotype.Component;

/**
 * Use case for starting a game.
 * Encapsulates the business logic for transitioning from lobby to active game.
 */
@Component
public class StartGameUseCase implements UseCase<StartGameUseCase.Request, StartGameUseCase.Response> {

    private final GameStartService gameStartService;

    public StartGameUseCase(GameStartService gameStartService) {
        this.gameStartService = gameStartService;
    }

    @Override
    public Response execute(Request request) {
        gameStartService.startGame(request.adminId(), request.command());
        return new Response(true, "Game started successfully");
    }

    /**
     * Request object for starting a game.
     */
    public record Request(String adminId, StartGameCommand command) {}

    /**
     * Response object after starting a game.
     */
    public record Response(boolean success, String message) {}
}

