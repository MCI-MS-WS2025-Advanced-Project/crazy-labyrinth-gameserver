package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.dto.message.command.*;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepository;
import mci.dibse.crazylabyrinth.gameserver.domain.service.PathFindingService;
import mci.dibse.crazylabyrinth.gameserver.shared.model.Coordinates;
import mci.dibse.crazylabyrinth.gameserver.shared.model.Treasure;
import org.springframework.stereotype.Service;

/**
 * Application service responsible for handling player actions during gameplay.
 * Delegates business logic to the domain model and coordinates with other services.
 */
@Service
public class PlayerActionService {

    private final GameRepository gameRepository;
    private final PathFindingService pathFinder;
    private final NotificationService notificationService;
    private final TurnManagementService turnManagementService;
    private final mci.dibse.crazylabyrinth.gameserver.application.event.DomainEventPublisher eventPublisher;
    private final GameStateDTOMapper dtoMapper;

    /**
     * Constructs a PlayerActionService with required dependencies.
     */
    public PlayerActionService(
            GameRepository gameRepository,
            PathFindingService pathFinder,
            NotificationService notificationService,
            TurnManagementService turnManagementService,
            mci.dibse.crazylabyrinth.gameserver.application.event.DomainEventPublisher eventPublisher,
            GameStateDTOMapper dtoMapper) {
        this.gameRepository = gameRepository;
        this.pathFinder = pathFinder;
        this.notificationService = notificationService;
        this.turnManagementService = turnManagementService;
        this.eventPublisher = eventPublisher;
        this.dtoMapper = dtoMapper;
    }

    /**
     * Handles tile push action for a player.
     * Delegates to domain model and updates clients.
     * @param playerId ID of the player
     * @param cmd Push tile command
     */
    public void pushTile(String playerId, PushTileCommand cmd) {
        Game game = getGameOrThrow();

        game.executePush(playerId, cmd.getRowOrColIndex(), cmd.getDirection(), cmd.getTileEntrances());

        gameRepository.save(game);
        eventPublisher.publishEventsFrom(game);
        notificationService.notifyGameStateUpdate(dtoMapper.mapToGameStateDTO(game));
    }

    /**
     * Handles pawn movement for a player.
     * Delegates to domain model and handles turn completion.
     * @param playerId ID of the player
     * @param cmd Move pawn command
     */
    public void movePawn(String playerId, MovePawnCommand cmd) {
        Game game = getGameOrThrow();

        Coordinates target = cmd.getTargetCoordinates();
        Treasure nextTreasure = game.executeMove(playerId, target, pathFinder::isPathValid);

        gameRepository.save(game);
        eventPublisher.publishEventsFrom(game);
        notificationService.notifyGameStateUpdate(dtoMapper.mapToGameStateDTO(game));

        turnManagementService.handleMoveCompletion(game, nextTreasure);
    }

    /**
     * Handles use of Beam bonus for a player.
     * Delegates to domain model and handles turn completion.
     * @param playerId ID of the player
     * @param cmd Use beam command
     */
    public void useBeamBonus(String playerId, UseBeamCommand cmd) {
        Game game = getGameOrThrow();

        Treasure nextTreasure = game.executeBeamBonus(playerId, cmd.getTargetCoordinates());

        gameRepository.save(game);
        eventPublisher.publishEventsFrom(game);
        notificationService.notifyGameStateUpdate(dtoMapper.mapToGameStateDTO(game));

        turnManagementService.handleMoveCompletion(game, nextTreasure);
    }

    /**
     * Handles use of Swap bonus for a player.
     * Delegates to domain model and updates clients.
     * @param playerId ID of the acting player
     * @param targetPlayerId ID of the target player
     */
    public void useSwapBonus(String playerId, String targetPlayerId) {
        Game game = getGameOrThrow();

        game.executeSwapBonus(playerId, targetPlayerId);

        gameRepository.save(game);
        eventPublisher.publishEventsFrom(game);
        notificationService.notifyGameStateUpdate(dtoMapper.mapToGameStateDTO(game));
    }

    /**
     * Handles use of Push Fixed bonus for a player.
     * Delegates to domain model and updates clients.
     * @param playerId ID of the player
     * @param cmd Use push fixed command
     */
    public void usePushFixedBonus(String playerId, UsePushFixedCommand cmd) {
        Game game = getGameOrThrow();

        game.executePushFixedBonus(playerId, cmd.getRowOrColIndex(), cmd.getDirection(), cmd.getTileEntrances());

        gameRepository.save(game);
        eventPublisher.publishEventsFrom(game);
        notificationService.notifyGameStateUpdate(dtoMapper.mapToGameStateDTO(game));
    }

    /**
     * Handles use of Push Twice bonus for a player.
     * Delegates to domain model and updates clients.
     * @param playerId ID of the player
     */
    public void usePushTwiceBonus(String playerId) {
        Game game = getGameOrThrow();

        game.executePushTwiceBonus(playerId);

        gameRepository.save(game);
        eventPublisher.publishEventsFrom(game);
        notificationService.notifyGameStateUpdate(dtoMapper.mapToGameStateDTO(game));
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

