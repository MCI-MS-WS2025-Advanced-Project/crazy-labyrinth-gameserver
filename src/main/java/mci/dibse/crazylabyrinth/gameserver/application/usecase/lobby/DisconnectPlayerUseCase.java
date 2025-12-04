package mci.dibse.crazylabyrinth.gameserver.application.usecase.lobby;

import mci.dibse.crazylabyrinth.gameserver.application.event.LobbyStateChangedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.mapper.ApplicationDTOMapper;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerSessionService;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.enums.GameStatus;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Use case for disconnecting a player from the game lobby.
 * <p>
 * Removes the player from the lobby, reassigns admin role if necessary,
 * cleans up empty lobbies, and publishes events to notify remaining clients.
 * </p>
 */
@Service
public class DisconnectPlayerUseCase {

    /**
     * Repository for persisting and retrieving game state.
     */
    private final GameRepositoryPort gameRepository;

    /**
     * Service for managing player session state.
     */
    private final PlayerSessionService playerSessionService;

    /**
     * Event publisher for publishing application events.
     */
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * Mapper for transforming models to DTOs.
     */
    private final ApplicationDTOMapper applicationDtoMapper;

    /**
     * Constructs a DisconnectPlayerUseCase with required dependencies.
     * @param gameRepository repository for game state
     * @param playerSessionService service for session management
     * @param applicationEventPublisher event publisher
     * @param applicationDtoMapper mapper for models to DTOs
     */
    public DisconnectPlayerUseCase(
            GameRepositoryPort gameRepository,
            PlayerSessionService playerSessionService,
            ApplicationEventPublisher applicationEventPublisher,
            ApplicationDTOMapper applicationDtoMapper) {
        this.gameRepository = gameRepository;
        this.playerSessionService = playerSessionService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.applicationDtoMapper = applicationDtoMapper;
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

        boolean removed = game.getPlayers().removeIf(p -> p.getId().equals(playerId));

        if (removed) {
            playerSessionService.unregisterPlayer(playerId);

            if (!game.getPlayers().isEmpty()) {
                reassignAdminIfNeeded(game);
            } else {
                cleanupEmptyLobby();
            }

            notifyLobbyStateChanged(game);
        }
    }

    private void reassignAdminIfNeeded(Game game) {
        if (!playerSessionService.hasAnyAdmin()) {
            playerSessionService.promoteFirstToAdmin();
        }
    }

    private void cleanupEmptyLobby() {
        gameRepository.clear();
        playerSessionService.clearAll();
    }

    private void notifyLobbyStateChanged(Game game) {
        if (gameRepository.getGame() != null) {
            applicationEventPublisher.publish(
                    new LobbyStateChangedEvent(applicationDtoMapper.getPlayerWithSessionState(game)));
        }
    }
}
