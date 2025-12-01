package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.dto.message.command.StartGameCommand;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.factory.GameFactory;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepository;
import mci.dibse.crazylabyrinth.gameserver.shared.model.PlayerInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Application service responsible for game initialization and starting.
 * Handles game start validation, configuration, and initial notifications.
 */
@Service
public class GameStartService {

    private final GameFactory gameFactory;
    private final GameRepository gameRepository;
    private final GameTimerService timerService;
    private final NotificationService notificationService;
    private final Integer defaultBoardSizeRows;
    private final Integer defaultBoardSizeCols;
    private final Integer defaultTreasureCardCount;
    private final Integer defaultTotalBonusCount;
    private final Integer defaultGameDurationInSeconds;

    /**
     * Constructs a GameStartService with required dependencies.
     */
    public GameStartService(
            GameFactory gameFactory,
            GameRepository gameRepository,
            GameTimerService timerService,
            NotificationService notificationService,
            @Value("${game.default.board-size.rows:7}") Integer defaultBoardSizeRows,
            @Value("${game.default.board-size.cols:7}") Integer defaultBoardSizeCols,
            @Value("${game.default.treasure-count:3}") Integer defaultTreasureCardCount,
            @Value("${game.default.bonus-count:2}") Integer defaultTotalBonusCount,
            @Value("${game.default.game-duration.seconds:1800}") Integer defaultGameDurationInSeconds) {
        this.gameFactory = gameFactory;
        this.gameRepository = gameRepository;
        this.timerService = timerService;
        this.notificationService = notificationService;
        this.defaultBoardSizeRows = defaultBoardSizeRows;
        this.defaultBoardSizeCols = defaultBoardSizeCols;
        this.defaultTreasureCardCount = defaultTreasureCardCount;
        this.defaultTotalBonusCount = defaultTotalBonusCount;
        this.defaultGameDurationInSeconds = defaultGameDurationInSeconds;
    }

    /**
     * Starts a new game with the provided configuration.
     * Validates lobby, admin, and player count before initializing the game.
     * @param adminId ID of the admin player
     * @param config Game configuration command
     */
    public void startGame(String adminId, StartGameCommand config) {
        Game lobbyGame = gameRepository.getGame();

        if (lobbyGame == null) {
            throw new GameException.GeneralGameException("No lobby found. Connect players first.");
        }

        // Delegate validation to domain
        lobbyGame.ensureInLobby();
        lobbyGame.ensurePlayerIsAdmin(adminId);
        lobbyGame.ensureMinimumPlayers();

        // Extract player info for game initialization
        List<PlayerInfo> currentInfos = lobbyGame.getPlayers().stream()
                .map(p -> new PlayerInfo(p.getId(), p.getName(), p.getColor(), p.isAdmin(), p.isReady()))
                .toList();

        // Apply configuration defaults
        int finalBoardSizeRows = config.getBoardSize() != null ? config.getBoardSize().getRows() : defaultBoardSizeRows;
        int finalBoardSizeCols = config.getBoardSize() != null ? config.getBoardSize().getCols() : defaultBoardSizeCols;
        int finalTreasureCardCount = config.getTreasureCardCount() != null ? config.getTreasureCardCount() : defaultTreasureCardCount;
        int finalTotalBonusCount = config.getTotalBonusCount() != null ? config.getTotalBonusCount() : defaultTotalBonusCount;
        int finalGameDurationInSeconds = config.getGameDurationInSeconds() != null ? config.getGameDurationInSeconds() : defaultGameDurationInSeconds;

        // Create and start game
        Game initializedGame = gameFactory.createInitializedGame(
                currentInfos,
                finalBoardSizeRows,
                finalBoardSizeCols,
                finalTreasureCardCount,
                finalTotalBonusCount
        );

        initializedGame.start();
        gameRepository.save(initializedGame);

        // Start timers
        timerService.startGameTimer(finalGameDurationInSeconds);
        timerService.startTurnTimer(initializedGame.getCurrentPlayer().getId());

        // Notify clients
        Tile spareTile = initializedGame.getBoard().getSpareTile();
        notificationService.notifyGameStarted(initializedGame);
        notificationService.notifyPlayerTurn(
                initializedGame.getCurrentPlayer(),
                spareTile,
                timerService.getTotalTurnTimeSeconds()
        );
    }
}

