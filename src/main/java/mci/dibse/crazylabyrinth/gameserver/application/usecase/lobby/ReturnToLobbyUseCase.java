package mci.dibse.crazylabyrinth.gameserver.application.usecase.lobby;

import mci.dibse.crazylabyrinth.gameserver.application.event.LobbyStateChangedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.mapper.ApplicationDTOMapper;
import mci.dibse.crazylabyrinth.gameserver.application.service.AchievementService;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerIdentifierTokenService;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerSessionService;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerStatisticsService;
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
 * Resets game-specific state (achievements, statistics) while preserving player sessions.
 */
@Service
public class ReturnToLobbyUseCase {

    private static final Logger log = LoggerFactory.getLogger(ReturnToLobbyUseCase.class);

    private final GameRepositoryPort gameRepository;
    private final GameFactory gameFactory;
    private final PlayerStatisticsService playerStatisticsService;
    private final AchievementService achievementService;
    private final PlayerSessionService playerSessionService;
    private final PlayerIdentifierTokenService tokenService;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final ApplicationDTOMapper applicationDtoMapper;

    public ReturnToLobbyUseCase(
            GameRepositoryPort gameRepository,
            GameFactory gameFactory,
            PlayerStatisticsService playerStatisticsService,
            AchievementService achievementService,
            PlayerSessionService playerSessionService,
            PlayerIdentifierTokenService tokenService,
            ApplicationEventPublisher applicationEventPublisher,
            ApplicationDTOMapper applicationDtoMapper) {
        this.gameRepository = gameRepository;
        this.gameFactory = gameFactory;
        this.playerStatisticsService = playerStatisticsService;
        this.achievementService = achievementService;
        this.playerSessionService = playerSessionService;
        this.tokenService = tokenService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.applicationDtoMapper = applicationDtoMapper;
    }

    /**
     * Executes the return to lobby use case.
     * Preserves connected players but resets game state, statistics, and achievements.
     *
     * @param finishedGame the game that just finished
     */
    public void execute(Game finishedGame) {
        log.info("Returning players to lobby after game completion");

        List<Player> connectedPlayers = finishedGame.getPlayers().stream()
                .filter(player -> playerSessionService.isConnected(player.getId()))
                .toList();

        for (Player player : finishedGame.getPlayers()) {
            if (!playerSessionService.isConnected(player.getId())) {
                tokenService.invalidateTokenForPlayer(player.getId());
            }
        }

        resetGameState();

        Game newLobby = recreateLobbyWithPlayers(connectedPlayers);

        gameRepository.save(newLobby);

        notifyLobbyStateChanged(newLobby);

        log.info("Players successfully returned to lobby. {} player(s) in new lobby", connectedPlayers.size());
    }

    /**
     * Resets all game-specific state (statistics, achievements).
     */
    private void resetGameState() {
        log.debug("Resetting game-specific state");
        playerStatisticsService.resetAllStatistics();
        achievementService.resetAllAchievements();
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

        return newLobby;
    }

    /**
     * Notifies all clients about the new lobby state.
     *
     * @param lobby the new lobby
     */
    private void notifyLobbyStateChanged(Game lobby) {
        var playerDTOs = applicationDtoMapper.getPlayerWithSessionState(lobby);
        applicationEventPublisher.publish(new LobbyStateChangedEvent(playerDTOs));
    }
}

