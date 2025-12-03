package mci.dibse.crazylabyrinth.gameserver.application.usecase.player;

import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerDisconnectedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.model.enums.PlayerControlStrategy;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerSessionService;
import mci.dibse.crazylabyrinth.gameserver.application.port.TimerServicePort;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.springframework.stereotype.Service;

/**
 * Use case for handling player disconnection during active gameplay.
 * Switches player to AI control and cancels game if all players disconnect.
 * Follows single responsibility: orchestrates the player disconnection flow during gameplay.
 */
@Service
public class HandlePlayerDisconnectionUseCase {

    private final GameRepositoryPort gameRepository;
    private final TimerServicePort timerService;
    private final PlayerSessionService playerSessionService;
    private final DomainEventPublisher domainEventPublisher;
    private final ApplicationEventPublisher applicationEventPublisher;

    public HandlePlayerDisconnectionUseCase(
            GameRepositoryPort gameRepository,
            TimerServicePort timerService,
            PlayerSessionService playerSessionService,
            DomainEventPublisher domainEventPublisher,
            ApplicationEventPublisher applicationEventPublisher) {
        this.gameRepository = gameRepository;
        this.timerService = timerService;
        this.playerSessionService = playerSessionService;
        this.domainEventPublisher = domainEventPublisher;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    /**
     * Executes the player disconnection use case during active gameplay.
     * @param playerId ID of the disconnected player
     */
    public void execute(String playerId) {
        Game game = gameRepository.getGame();

        if (game == null || game.getStatus() != GameStatus.IN_PROGRESS) {
            return;
        }

        if (playerSessionService.isAiControlled(playerId)) {
            return;
        }

        playerSessionService.setControlStrategy(playerId, PlayerControlStrategy.AI);
        applicationEventPublisher.publish(new PlayerDisconnectedEvent(playerId));

        if (shouldCancelGame(game)) {
            cancelGameDueToAllPlayersDisconnected(game);
        } else {
            gameRepository.save(game);
        }
    }

    private boolean shouldCancelGame(Game game) {
        return playerSessionService.areAllPlayersAiControlled();
    }

    private void cancelGameDueToAllPlayersDisconnected(Game game) {
        game.cancel("All players disconnected");
        timerService.stopTurnTimer();
        timerService.stopGameTimer();
        playerSessionService.clearAll();
        domainEventPublisher.publishEventsFrom(game);
        gameRepository.save(game);
    }
}

