package mci.dibse.crazylabyrinth.gameserver.application.usecase.player;

import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerTurnStartedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.mapper.ApplicationDTOMapper;
import mci.dibse.crazylabyrinth.gameserver.application.port.TimerServicePort;
import mci.dibse.crazylabyrinth.gameserver.application.service.AIPlayerService;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerSessionService;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.springframework.stereotype.Service;

/**
 * Starts a new player turn by setting up timers, sending notifications, and triggering AI if needed.
 * This use case is triggered when a turn begins (game start or turn advance).
 */
@Service
public class StartPlayerTurnUseCase {

    private final GameRepositoryPort gameRepository;
    private final TimerServicePort timerService;
    private final AIPlayerService aiPlayerService;
    private final PlayerSessionService playerSessionService;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final ApplicationDTOMapper applicationDtoMapper;

    public StartPlayerTurnUseCase(
            GameRepositoryPort gameRepository,
            TimerServicePort timerService,
            AIPlayerService aiPlayerService,
            PlayerSessionService playerSessionService,
            ApplicationEventPublisher applicationEventPublisher,
            ApplicationDTOMapper applicationDtoMapper) {
        this.gameRepository = gameRepository;
        this.timerService = timerService;
        this.aiPlayerService = aiPlayerService;
        this.playerSessionService = playerSessionService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.applicationDtoMapper = applicationDtoMapper;
    }

    /**
     * Executes the start player turn use case.
     * Sets up turn infrastructure (timer, notifications) and triggers AI if applicable.
     *
     * @param playerId the unique identifier of the player whose turn is starting
     */
    public void execute(String playerId) {
        Game game = getGameOrThrow();

        timerService.startTurnTimer(playerId);

        var currentPlayer = game.getCurrentPlayer();
        Tile spareTile = applicationDtoMapper.mapToTileDTO(game.getBoard().getSpareTile());

        applicationEventPublisher.publish(
                new PlayerTurnStartedEvent(
                        currentPlayer.getId(),
                        currentPlayer.getName(),
                        spareTile,
                        timerService.getTotalTurnTimeSeconds()
                )
        );

        if (playerSessionService.isAiControlled(playerId)) {
            aiPlayerService.executeFullTurn(game, playerId);
        }
    }

    private Game getGameOrThrow() {
        Game game = gameRepository.getGame();
        if (game == null) {
            throw new GameException.GeneralGameException("Game not initialized.");
        }
        return game;
    }
}

