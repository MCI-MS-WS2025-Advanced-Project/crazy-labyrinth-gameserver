package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.command.MovePawnCommand;
import mci.dibse.crazylabyrinth.gameserver.application.command.PushTileCommand;
import mci.dibse.crazylabyrinth.gameserver.application.command.UseBeamCommand;
import mci.dibse.crazylabyrinth.gameserver.application.command.UsePushFixedCommand;
import mci.dibse.crazylabyrinth.gameserver.application.event.GameStateChangedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Coordinates;
import org.springframework.stereotype.Service;

/**
 * Application service responsible for handling player actions during gameplay.
 * Delegates business logic to the domain model and coordinates with other services.
 * Emits application events for UI/notification coordination after actions complete.
 */
@Service
public class PlayerActionService {

    private final GameRepositoryPort gameRepository;
    private final PathFindingService pathFinder;
    private final DomainEventPublisher domainEventPublisher;
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * Constructs a PlayerActionService with required dependencies.
     * Domain events are handled by DomainEventHandler.
     * Application events are handled by ApplicationEventHandler for notifications.
     */
    public PlayerActionService(
            GameRepositoryPort gameRepository,
            PathFindingService pathFinder,
            DomainEventPublisher domainEventPublisher,
            ApplicationEventPublisher applicationEventPublisher) {
        this.gameRepository = gameRepository;
        this.pathFinder = pathFinder;
        this.domainEventPublisher = domainEventPublisher;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    /**
     * Handles tile push action for a player.
     * Delegates to domain model, publishes domain events, then signals UI update needed.
     * @param playerId ID of the player
     * @param cmd Push tile command
     */
    public void pushTile(String playerId, PushTileCommand cmd) {
        Game game = getGameOrThrow();

        game.executePush(playerId, cmd.rowOrColIndex(), cmd.direction(), cmd.tileEntrances());

        gameRepository.save(game);
        domainEventPublisher.publishEventsFrom(game);

        applicationEventPublisher.publish(new GameStateChangedEvent(game.getId()));
    }

    /**
     * Handles pawn movement for a player.
     * Delegates to domain model. Game handles its own turn advancement and win detection.
     * @param playerId ID of the player
     * @param cmd Move pawn command
     */
    public void movePawn(String playerId, MovePawnCommand cmd) {
        Game game = getGameOrThrow();

        Coordinates target = cmd.targetCoordinates();
        game.executeMove(playerId, target, pathFinder::isPathValid);

        gameRepository.save(game);
        domainEventPublisher.publishEventsFrom(game);

        applicationEventPublisher.publish(new GameStateChangedEvent(game.getId()));
    }

    /**
     * Handles use of Beam bonus for a player.
     * Delegates to domain model. Game finishes itself if win condition is met.
     * Does not advance turn - player continues with normal push/move actions.
     * @param playerId ID of the player
     * @param cmd Use beam command
     */
    public void useBeamBonus(String playerId, UseBeamCommand cmd) {
        Game game = getGameOrThrow();

        game.executeBeamBonus(playerId, cmd.targetCoordinates());

        gameRepository.save(game);
        domainEventPublisher.publishEventsFrom(game);

        applicationEventPublisher.publish(new GameStateChangedEvent(game.getId()));
    }

    /**
     * Handles use of Swap bonus for a player.
     * Delegates to domain model. Game finishes itself if win condition is met.
     * Does not advance turn - player continues with normal push/move actions.
     * @param playerId ID of the acting player
     * @param targetPlayerId ID of the target player
     */
    public void useSwapBonus(String playerId, String targetPlayerId) {
        Game game = getGameOrThrow();

        game.executeSwapBonus(playerId, targetPlayerId);

        gameRepository.save(game);
        domainEventPublisher.publishEventsFrom(game);

        applicationEventPublisher.publish(new GameStateChangedEvent(game.getId()));
    }

    /**
     * Handles use of Push Fixed bonus for a player.
     * Delegates to domain model and publishes events.
     * @param playerId ID of the player
     * @param cmd Use push fixed command
     */
    public void usePushFixedBonus(String playerId, UsePushFixedCommand cmd) {
        Game game = getGameOrThrow();

        game.executePushFixedBonus(playerId, cmd.rowOrColIndex(), cmd.direction(), cmd.tileEntrances());

        gameRepository.save(game);
        domainEventPublisher.publishEventsFrom(game);

        applicationEventPublisher.publish(new GameStateChangedEvent(game.getId()));
    }

    /**
     * Handles use of Push Twice bonus for a player.
     * Delegates to domain model and publishes events.
     * @param playerId ID of the player
     */
    public void usePushTwiceBonus(String playerId) {
        Game game = getGameOrThrow();

        game.executePushTwiceBonus(playerId);

        gameRepository.save(game);
        domainEventPublisher.publishEventsFrom(game);

        applicationEventPublisher.publish(new GameStateChangedEvent(game.getId()));
    }

    /**
     * Retrieves the current game instance.
     * @return the current game
     * @throws GameException.GeneralGameException if no game exists
     */
    private Game getGameOrThrow() {
        Game game = gameRepository.getGame();
        if (game == null) {
            throw new GameException.GeneralGameException("Game not initialized.");
        }
        return game;
    }
}

