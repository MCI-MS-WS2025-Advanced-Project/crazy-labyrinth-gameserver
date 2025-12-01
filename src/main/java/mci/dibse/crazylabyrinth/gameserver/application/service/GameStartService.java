package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.dto.message.command.StartGameCommand;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.factory.GameFactory;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepository;
import mci.dibse.crazylabyrinth.gameserver.infrastructure.config.GameConfiguration;
import mci.dibse.crazylabyrinth.gameserver.shared.model.PlayerInfo;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Application service responsible for game initialization and starting.
 * Handles game start validation, configuration, and initial notifications.
 * <p>
 * Uses centralized GameConfiguration to avoid scattered @Value annotations (Issue #24).
 * </p>
 */
@Service
public class GameStartService {

    private final GameFactory gameFactory;
    private final GameRepository gameRepository;
    private final GameTimerService timerService;
    private final NotificationService notificationService;
    private final mci.dibse.crazylabyrinth.gameserver.application.validation.StartGameCommandValidator validator;
    private final GameConfiguration gameConfiguration;
    private final mci.dibse.crazylabyrinth.gameserver.application.event.DomainEventPublisher eventPublisher;
    private final GameStateDTOMapper dtoMapper;

    /**
     * Constructs a GameStartService with required dependencies.
     */
    public GameStartService(
            GameFactory gameFactory,
            GameRepository gameRepository,
            GameTimerService timerService,
            NotificationService notificationService,
            mci.dibse.crazylabyrinth.gameserver.application.validation.StartGameCommandValidator validator,
            GameConfiguration gameConfiguration,
            mci.dibse.crazylabyrinth.gameserver.application.event.DomainEventPublisher eventPublisher,
            GameStateDTOMapper dtoMapper) {
        this.gameFactory = gameFactory;
        this.gameRepository = gameRepository;
        this.timerService = timerService;
        this.notificationService = notificationService;
        this.validator = validator;
        this.gameConfiguration = gameConfiguration;
        this.eventPublisher = eventPublisher;
        this.dtoMapper = dtoMapper;
    }

    /**
     * Starts a new game with the provided configuration.
     * Validates lobby, admin, and player count before initializing the game.
     * @param adminId ID of the admin player
     * @param config Game configuration command
     */
    public void startGame(String adminId, StartGameCommand config) {
        // Validate input parameters first
        validator.validate(config);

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
        int finalBoardSizeRows = config.getBoardSize() != null ? config.getBoardSize().rows() : gameConfiguration.getBoardSize().rows();
        int finalBoardSizeCols = config.getBoardSize() != null ? config.getBoardSize().cols() : gameConfiguration.getBoardSize().cols();
        int finalTreasureCardCount = config.getTreasureCardCount() != null ? config.getTreasureCardCount() : gameConfiguration.getTreasureCount();
        int finalTotalBonusCount = config.getTotalBonusCount() != null ? config.getTotalBonusCount() : gameConfiguration.getBonusCount();
        int finalGameDurationInSeconds = config.getGameDurationInSeconds() != null ? config.getGameDurationInSeconds() : gameConfiguration.getGameDurationInSeconds();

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
        eventPublisher.publishEventsFrom(initializedGame);

        // Start timers
        timerService.startGameTimer(finalGameDurationInSeconds);
        timerService.startTurnTimer(initializedGame.getCurrentPlayer().getId());

        // Notify clients using DTOs
        notificationService.notifyGameStarted(dtoMapper.mapToGameStateDTO(initializedGame));
        notificationService.notifyPlayerTurn(
                dtoMapper.mapToPlayerTurnDTO(
                        initializedGame.getCurrentPlayer(),
                        initializedGame.getBoard().getSpareTile(),
                        timerService.getTotalTurnTimeSeconds()
                )
        );
    }
}

