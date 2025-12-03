package mci.dibse.crazylabyrinth.gameserver.application.usecase.gameplay;

import mci.dibse.crazylabyrinth.gameserver.application.command.UseBeamCommand;
import mci.dibse.crazylabyrinth.gameserver.application.command.UsePushFixedCommand;
import mci.dibse.crazylabyrinth.gameserver.application.event.GameStateChangedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.springframework.stereotype.Service;

/**
 * Use case for executing bonus actions.
 * Handles all bonus types (Beam, Swap, Push Fixed, Push Twice).
 * Delegates business logic to domain model and publishes appropriate events.
 * Follows single responsibility: orchestrates the bonus execution flow.
 */
@Service
public class ExecuteBonusUseCase {

    private final GameRepositoryPort gameRepository;
    private final DomainEventPublisher domainEventPublisher;
    private final ApplicationEventPublisher applicationEventPublisher;

    public ExecuteBonusUseCase(
            GameRepositoryPort gameRepository,
            DomainEventPublisher domainEventPublisher,
            ApplicationEventPublisher applicationEventPublisher) {
        this.gameRepository = gameRepository;
        this.domainEventPublisher = domainEventPublisher;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    /**
     * Executes the Beam bonus use case.
     * @param playerId ID of the player
     * @param cmd Use beam command
     * @throws GameException.GeneralGameException if game not initialized
     */
    public void executeBeam(String playerId, UseBeamCommand cmd) {
        Game game = getGameOrThrow();

        game.executeBeamBonus(playerId, cmd.targetCoordinates());

        saveAndPublishEvents(game);
    }

    /**
     * Executes the Swap bonus use case.
     * @param playerId ID of the acting player
     * @param targetPlayerId ID of the target player
     * @throws GameException.GeneralGameException if game not initialized
     */
    public void executeSwap(String playerId, String targetPlayerId) {
        Game game = getGameOrThrow();

        game.executeSwapBonus(playerId, targetPlayerId);

        saveAndPublishEvents(game);
    }

    /**
     * Executes the Push Fixed bonus use case.
     * @param playerId ID of the player
     * @param cmd Use push fixed command
     * @throws GameException.GeneralGameException if game not initialized
     */
    public void executePushFixed(String playerId, UsePushFixedCommand cmd) {
        Game game = getGameOrThrow();

        game.executePushFixedBonus(playerId, cmd.rowOrColIndex(), cmd.direction(), cmd.tileEntrances());

        saveAndPublishEvents(game);
    }

    /**
     * Executes the Push Twice bonus use case.
     * @param playerId ID of the player
     * @throws GameException.GeneralGameException if game not initialized
     */
    public void executePushTwice(String playerId) {
        Game game = getGameOrThrow();

        game.executePushTwiceBonus(playerId);

        saveAndPublishEvents(game);
    }

    private Game getGameOrThrow() {
        Game game = gameRepository.getGame();
        if (game == null) {
            throw new GameException.GeneralGameException("Game not initialized.");
        }
        return game;
    }

    private void saveAndPublishEvents(Game game) {
        gameRepository.save(game);
        domainEventPublisher.publishEventsFrom(game);
        applicationEventPublisher.publish(new GameStateChangedEvent(game.getId()));
    }
}

