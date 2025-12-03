package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.command.StartGameCommand;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerTurnStartedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.mapper.ApplicationDTOMapper;
import mci.dibse.crazylabyrinth.gameserver.application.port.TimerServicePort;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.factory.GameFactory;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.PlayerCreationData;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Application service responsible for game initialization and starting.
 * Handles game start validation, configuration, and initial notifications.
 * <p>
 * Follows DDD layered architecture - application layer does not depend on infrastructure.
 * Uses event-driven architecture - publishes events instead of calling NotificationService.
 * </p>
 */
@Service
public class GameStartService {

    private final GameFactory gameFactory;
    private final GameRepositoryPort gameRepository;
    private final TimerServicePort timerService;
    private final PlayerSessionService playerSessionService;
    private final DomainEventPublisher eventPublisher;

    // Default configuration values injected from properties
    private final int defaultBoardSizeRows;
    private final int defaultBoardSizeCols;
    private final int defaultTreasureCount;
    private final int defaultBonusCount;
    private final int defaultGameDurationSeconds;

    /**
     * Constructs a GameStartService with required dependencies.
     * Configuration values are injected directly to avoid infrastructure layer dependency.
     */
    public GameStartService(
            GameFactory gameFactory,
            GameRepositoryPort gameRepository,
            TimerServicePort timerService,
            PlayerSessionService playerSessionService,
            DomainEventPublisher eventPublisher,
            @Value("${game.default.board-size.rows}") int defaultBoardSizeRows,
            @Value("${game.default.board-size.cols}") int defaultBoardSizeCols,
            @Value("${game.default.treasure-count}") int defaultTreasureCount,
            @Value("${game.default.bonus-count}") int defaultBonusCount,
            @Value("${game.default.game-duration.seconds}") int defaultGameDurationSeconds) {
        this.gameFactory = gameFactory;
        this.gameRepository = gameRepository;
        this.timerService = timerService;
        this.playerSessionService = playerSessionService;
        this.eventPublisher = eventPublisher;
        this.defaultBoardSizeRows = defaultBoardSizeRows;
        this.defaultBoardSizeCols = defaultBoardSizeCols;
        this.defaultTreasureCount = defaultTreasureCount;
        this.defaultBonusCount = defaultBonusCount;
        this.defaultGameDurationSeconds = defaultGameDurationSeconds;
    }

    /**
     * Starts a new game with the provided configuration.
     * Validates lobby, admin, and player count before initializing the game.
     * @param adminId ID of the admin player
     * @param config Game configuration command
     */
    public void startGame(String adminId, StartGameCommand config) {

        //TODO Some Validation went away here?

        Game lobbyGame = gameRepository.getGame();

        if (lobbyGame == null) {
            throw new GameException.GeneralGameException("No lobby found. Connect players first.");
        }

        lobbyGame.ensureInLobby();

        if (!playerSessionService.isAdmin(adminId)) {
            throw new GameException.GeneralGameException("Only the admin can start the game.");
        }

        if (!playerSessionService.areAllPlayersReady(
                lobbyGame.getPlayers().stream()
                        .map(Player::getId)
                        .toList()
        )) {
            throw new GameException.GeneralGameException("Not all players are ready.");
        }

        lobbyGame.ensureMinimumPlayers();

        List<PlayerCreationData> playerCreationData = lobbyGame.getPlayers().stream()
                .map(p -> new PlayerCreationData(
                        p.getId(),
                        p.getName(),
                        p.getColor()
                ))
                .toList();

        int finalBoardSizeRows = config.boardSize() != null ? config.boardSize().rows() : defaultBoardSizeRows;
        int finalBoardSizeCols = config.boardSize() != null ? config.boardSize().cols() : defaultBoardSizeCols;
        int finalTreasureCardCount = config.treasureCardCount() != null ? config.treasureCardCount() : defaultTreasureCount;
        int finalTotalBonusCount = config.totalBonusCount() != null ? config.totalBonusCount() : defaultBonusCount;
        int finalGameDurationInSeconds = config.gameDurationInSeconds() != null ? config.gameDurationInSeconds() : defaultGameDurationSeconds;

        Game initializedGame = gameFactory.createInitializedGame(
                playerCreationData,
                finalBoardSizeRows,
                finalBoardSizeCols,
                finalTreasureCardCount,
                finalTotalBonusCount
        );

        initializedGame.start();
        gameRepository.save(initializedGame);
        eventPublisher.publishEventsFrom(initializedGame);

        timerService.startGameTimer(finalGameDurationInSeconds);
        //TODO this should probably happen in the GameLifecycleService but the gameDuration in config is missing there
    }
}
