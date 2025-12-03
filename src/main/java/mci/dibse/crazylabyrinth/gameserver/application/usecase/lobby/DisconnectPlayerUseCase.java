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
 * Handles player removal, admin reassignment, and lobby cleanup.
 * Follows single responsibility: orchestrates the player disconnection flow in lobby.
 */
@Service
public class DisconnectPlayerUseCase {

    private final GameRepositoryPort gameRepository;
    private final PlayerSessionService playerSessionService;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final ApplicationDTOMapper applicationDtoMapper;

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
     * Executes the player disconnection use case for lobby.
     * @param playerId The ID of the disconnecting player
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
        List<String> remainingPlayerIds = game.getPlayers().stream()
                .map(Player::getId)
                .toList();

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

