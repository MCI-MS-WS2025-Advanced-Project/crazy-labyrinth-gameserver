package mci.dibse.crazylabyrinth.gameserver.application.usecase.lobby;

import mci.dibse.crazylabyrinth.gameserver.application.event.LobbyStateChangedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.mapper.ApplicationDTOMapper;
import mci.dibse.crazylabyrinth.gameserver.application.service.ApplicationLifecycleService;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerContextService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.springframework.stereotype.Service;

/**
 * Use case for disconnecting a player from the game lobby.
 * <p>
 * Removes the player from the lobby, reassigns admin role if necessary,
 * cleans up empty lobbies, and publishes events to notify remaining clients.
 * </p>
 */
@Service
public class DisconnectPlayerLobbyUseCase {

    /**
     * Repository for persisting and retrieving game state.
     */
    private final GameRepositoryPort gameRepository;

    /**
     * Service for managing unified player context.
     */
    private final PlayerContextService playerContextService;

    /**
     * Event publisher for publishing application events.
     */
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * Mapper for transforming models to DTOs.
     */
    private final ApplicationDTOMapper applicationDtoMapper;

    /**
     * Coordinator for application lifecycle transitions.
     */
    private final ApplicationLifecycleService lifecycleCoordinator;

    /**
     * Constructs a DisconnectPlayerUseCase with required dependencies.
     * @param gameRepository repository for game state
     * @param playerContextService unified service for player context
     * @param applicationEventPublisher event publisher
     * @param applicationDtoMapper mapper for models to DTOs
     * @param lifecycleCoordinator coordinator for lifecycle transitions
     */
    public DisconnectPlayerLobbyUseCase(
            GameRepositoryPort gameRepository,
            PlayerContextService playerContextService,
            ApplicationEventPublisher applicationEventPublisher,
            ApplicationDTOMapper applicationDtoMapper,
            ApplicationLifecycleService lifecycleCoordinator) {
        this.gameRepository = gameRepository;
        this.playerContextService = playerContextService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.applicationDtoMapper = applicationDtoMapper;
        this.lifecycleCoordinator = lifecycleCoordinator;
    }

    /**
     * Executes the player disconnection use case.
     * <p>
     * Removes the player from the lobby, handles admin reassignment if necessary,
     * cleans up empty lobbies, and publishes updated lobby state to remaining players.
     * </p>
     * @param playerId the ID of the player disconnecting
     */
    public void execute(String playerId) {
        Game game = gameRepository.getGame();
        if (game == null || game.getStatus() != GameStatus.LOBBY) {
            return;
        }

        boolean removed = game.removePlayer(playerId);

        if (removed) {
            playerContextService.unregisterPlayer(playerId);
            playerContextService.invalidateTokenForPlayer(playerId);

            lifecycleCoordinator.handlePlayerDisconnect();

            if (playerContextService.areAllPlayersDisconnected()){
                return;
            }

            reassignAdminIfNeeded();

            notifyLobbyStateChanged(game);
        }
    }

    private void reassignAdminIfNeeded() {
        if (!playerContextService.hasAnyAdmin()) {
            playerContextService.promoteFirstToAdmin();
        }
    }

    private void notifyLobbyStateChanged(Game game) {
        if (gameRepository.getGame() != null) {
            applicationEventPublisher.publish(
                    new LobbyStateChangedEvent(applicationDtoMapper.getPlayerWithSessionState(game)));
        }
    }
}