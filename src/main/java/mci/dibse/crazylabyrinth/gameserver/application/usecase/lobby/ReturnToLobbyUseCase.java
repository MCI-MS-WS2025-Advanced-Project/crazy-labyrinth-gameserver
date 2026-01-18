package mci.dibse.crazylabyrinth.gameserver.application.usecase.lobby;

import mci.dibse.crazylabyrinth.gameserver.application.event.LobbyStateChangedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.service.ApplicationLifecycleService;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameLockService;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerContextService;
import mci.dibse.crazylabyrinth.gameserver.domain.factory.GameFactory;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Returns players to the lobby after a game finishes.
 * <p>
 * This use case coordinates the transition from finished game to lobby by:
 * <ul>
 *   <li>Preparing application state for lobby return (via ApplicationLifecycleCoordinator)</li>
 *   <li>Recreating a fresh lobby with connected players</li>
 *   <li>Notifying clients of the new lobby state</li>
 * </ul>
 * </p>
 */
@Service
public class ReturnToLobbyUseCase {

    private static final Logger log = LoggerFactory.getLogger(ReturnToLobbyUseCase.class);

    private final GameRepositoryPort gameRepository;
    private final GameFactory gameFactory;
    private final PlayerContextService playerContextService;
    private final ApplicationLifecycleService lifecycleCoordinator;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final GameLockService gameLockService;

    /**
     * Constructs a ReturnToLobbyUseCase with required dependencies.
     *
     * @param gameRepository          repository for game state
     * @param gameFactory             factory for creating new game lobbies
     * @param playerContextService    unified service for player context
     * @param lifecycleCoordinator    coordinator for lifecycle transitions
     * @param applicationEventPublisher event publisher for notifying clients
     * @param gameLockService service for game-level locking to prevent race conditions
     */
    public ReturnToLobbyUseCase(
            GameRepositoryPort gameRepository,
            GameFactory gameFactory,
            PlayerContextService playerContextService,
            ApplicationLifecycleService lifecycleCoordinator,
            ApplicationEventPublisher applicationEventPublisher,
            GameLockService gameLockService) {
        this.gameRepository = gameRepository;
        this.gameFactory = gameFactory;
        this.playerContextService = playerContextService;
        this.lifecycleCoordinator = lifecycleCoordinator;
        this.applicationEventPublisher = applicationEventPublisher;
        this.gameLockService = gameLockService;
    }

    /**
     * Executes the return to lobby use case.
     * Preserves connected players but resets game state, statistics, and achievements.
     * <p>
     * Wrapped with game-level lock to prevent race conditions.
     * </p>
     * @param finishedGame the game that just finished
     */
    public void execute(Game finishedGame) {
        log.info("Returning players to lobby after game completion");

        gameLockService.executeWithLock(() -> {
            lifecycleCoordinator.prepareForLobbyReturn(finishedGame);

            List<Player> connectedPlayers = finishedGame.getPlayers().stream()
                    .filter(player -> playerContextService.isConnected(player.getId()))
                    .toList();

            Game newLobby = recreateLobbyWithPlayers(connectedPlayers);
            gameRepository.save(newLobby);

            notifyLobbyStateChanged(newLobby);

            log.info("Players successfully returned to lobby. {} player(s) in new lobby", connectedPlayers.size());
        });
    }


    /**
     * Creates a new lobby with the provided players.
     * Players maintain their session state but are placed in a fresh lobby.
     *
     * @param players list of players to add to the new lobby
     * @return the new lobby game
     */
    private Game recreateLobbyWithPlayers(List<Player> players) {
        Game newLobby = gameFactory.createLobby();

        for (Player player : players) {
            Player lobbyPlayer = new Player(
                    player.getId(),
                    player.getName(),
                    player.getColor()
            );

            newLobby.addPlayer(lobbyPlayer);
        }

        if (!playerContextService.hasAnyAdmin()) {
            playerContextService.promoteFirstToAdmin();
        }

        return newLobby;
    }

    /**
     * Notifies all clients about the new lobby state.
     *
     * @param game the new lobby game
     */
    private void notifyLobbyStateChanged(Game game) {
        applicationEventPublisher.publish(new LobbyStateChangedEvent(game.getPlayers()));
    }
}