package mci.dibse.crazylabyrinth.gameserver.application.usecase.game;

import mci.dibse.crazylabyrinth.gameserver.application.command.StartGameCommand;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.domain.event.NextTreasureAssignedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.exception.ApplicationException;
import mci.dibse.crazylabyrinth.gameserver.application.exception.InvalidGameConfigurationException;
import mci.dibse.crazylabyrinth.gameserver.application.exception.NotAdminException;
import mci.dibse.crazylabyrinth.gameserver.application.port.TimerServicePort;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameConfigurationService;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameLockService;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerContextService;
import mci.dibse.crazylabyrinth.gameserver.application.service.TurnInitializationService;
import mci.dibse.crazylabyrinth.gameserver.domain.factory.GameFactory;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Use case for starting a new game by validating preconditions, initializing the game,
 * and starting the game lifecycle.
 */
@Service
public class StartGameUseCase {

    private static final Logger log = LoggerFactory.getLogger(StartGameUseCase.class);

    private final GameFactory gameFactory;
    private final GameRepositoryPort gameRepository;
    private final TimerServicePort timerService;
    private final PlayerContextService playerContextService;
    private final DomainEventPublisher domainEventPublisher;
    private final GameConfigurationService configService;
    private final GameLockService gameLockService;
    private final TurnInitializationService turnInitializationService;

    /**
     * Constructs the use case with required dependencies.
     *
     * @param gameFactory Factory for creating game instances.
     * @param gameRepository Repository for accessing and saving game state.
     * @param timerService Service for managing game timers.
     * @param playerContextService Service for managing player context.
     * @param domainEventPublisher Publisher for domain events.
     * @param configService Service for building game configurations.
     * @param gameLockService Service for game-level locking to prevent race conditions.
     * @param turnInitializationService Orchestrator for turn initialization sequence.
     */
    public StartGameUseCase(
            GameFactory gameFactory,
            GameRepositoryPort gameRepository,
            TimerServicePort timerService,
            PlayerContextService playerContextService,
            DomainEventPublisher domainEventPublisher,
            GameConfigurationService configService,
            GameLockService gameLockService,
            TurnInitializationService turnInitializationService) {
        this.gameFactory = gameFactory;
        this.gameRepository = gameRepository;
        this.timerService = timerService;
        this.playerContextService = playerContextService;
        this.domainEventPublisher = domainEventPublisher;
        this.configService = configService;
        this.gameLockService = gameLockService;
        this.turnInitializationService = turnInitializationService;
    }

    /**
     * Starts a new game by validating preconditions, initializing the game,
     * and starting the game lifecycle.
     * <p>
     * Wrapped with game-level lock to prevent race conditions.
     * </p>
     * @param adminId ID of the admin player.
     * @param config Game configuration command.
     * @throws ApplicationException if lobby doesn't exist
     * @throws NotAdminException if the requesting player is not the admin
     */
    public void execute(String adminId, StartGameCommand config) {
        gameLockService.executeWithLock(() -> {
            log.info("Starting game: adminId={}, playerCount to start with={}",
                    adminId, gameRepository.getGame() != null ? gameRepository.getGame().getPlayerCount() : 0);

            Game lobbyGame = gameRepository.getGame();

            validateLobbyExists(lobbyGame);
            validateGameInLobby(lobbyGame);
            validateAdminPermission(adminId);
            validateMinimumPlayers(lobbyGame);

            var gameConfig = configService.buildGameConfiguration(config);
            validateTreasureDistribution(lobbyGame.getPlayerCount(), gameConfig.treasureCardCount());

            log.debug("Game configuration: boardSize={}x{}, treasures={}, bonuses={}, duration={}s",
                    gameConfig.boardSizeRows(), gameConfig.boardSizeCols(),
                    gameConfig.treasureCardCount(), gameConfig.totalBonusCount(),
                    gameConfig.gameDurationInSeconds());

            Game initializedGame = gameFactory.createInitializedGame(
                    lobbyGame.getPlayers(),
                    gameConfig.boardSizeRows(),
                    gameConfig.boardSizeCols(),
                    gameConfig.treasureCardCount(),
                    gameConfig.totalBonusCount()
            );
            initializedGame.start();
            gameRepository.save(initializedGame);

            log.info("Game initialized and started: gameId={}, players={}",
                    initializedGame.getId(), initializedGame.getPlayerCount());

            if (gameConfig.gameDurationInSeconds() != null) {
                timerService.startGameTimer(gameConfig.gameDurationInSeconds());
                log.debug("Game timer started: duration={}s", gameConfig.gameDurationInSeconds());
            }

            List<NextTreasureAssignedEvent> nextTreasureEvents = initializedGame.getDomainEvents().stream()
                    .filter(e -> e instanceof NextTreasureAssignedEvent)
                    .map(e -> (NextTreasureAssignedEvent) e)
                    .collect(Collectors.toList());

            domainEventPublisher.publishEventsFrom(initializedGame);

            turnInitializationService.orchestrateGameStart(initializedGame, nextTreasureEvents);
        });
    }

    /**
     * Validates that a lobby exists.
     *
     * @param lobbyGame The current lobby game.
     */
    private void validateLobbyExists(Game lobbyGame) {
        if (lobbyGame == null) {
            throw new ApplicationException("No lobby found. Connect players first.");
        }
    }

    /**
     * Validates that the game is in the lobby state.
     *
     * @param lobbyGame The current lobby game.
     */
    private void validateGameInLobby(Game lobbyGame) {
        lobbyGame.ensureInLobby();
    }

    /**
     * Validates that the admin has permission to start the game.
     *
     * @param adminId ID of the admin player.
     */
    private void validateAdminPermission(String adminId) {
        if (!playerContextService.isAdmin(adminId)) {
            throw new NotAdminException("Only the admin can start the game.");
        }
    }

    /**
     * Validates that the minimum number of players is met.
     *
     * @param lobbyGame The current lobby game.
     */
    private void validateMinimumPlayers(Game lobbyGame) {
        lobbyGame.ensureMinimumPlayers();
    }

    /**
     * Validates that treasures can be evenly distributed among players.
     * <p>
     * Business rule: treasureCount must be divisible by playerCount to ensure
     * fair distribution of treasure cards to all players.
     * </p>
     * @param playerCount The number of players in the game.
     * @param treasureCount The number of treasure cards to distribute.
     * @throws InvalidGameConfigurationException if treasures cannot be evenly distributed
     */
    private void validateTreasureDistribution(int playerCount, int treasureCount) {
        if (playerCount == 0) {
            throw new InvalidGameConfigurationException("Cannot start game with zero players.");
        }

        if (treasureCount % playerCount != 0) {
            throw new InvalidGameConfigurationException(
                    String.format("Treasure count (%d) must be evenly divisible by player count (%d). " +
                            "Each player must receive the same number of treasures.",
                            treasureCount, playerCount)
            );
        }
    }
}
