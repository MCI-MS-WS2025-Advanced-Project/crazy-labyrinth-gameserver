package mci.dibse.crazylabyrinth.gameserver.application.usecase.game;

import mci.dibse.crazylabyrinth.gameserver.application.command.StartGameCommand;
import mci.dibse.crazylabyrinth.gameserver.application.event.GameSnapshot;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.exception.ApplicationException;
import mci.dibse.crazylabyrinth.gameserver.application.exception.NotAdminException;
import mci.dibse.crazylabyrinth.gameserver.application.port.TimerServicePort;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameConfigurationService;
import mci.dibse.crazylabyrinth.gameserver.application.service.PlayerContextService;
import mci.dibse.crazylabyrinth.gameserver.domain.factory.GameFactory;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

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
    private final ApplicationEventPublisher applicationEventPublisher;
    private final GameConfigurationService configService;

    /**
     * Constructs the use case with required dependencies.
     *
     * @param gameFactory Factory for creating game instances.
     * @param gameRepository Repository for accessing and saving game state.
     * @param timerService Service for managing game timers.
     * @param playerContextService Service for managing player context.
     * @param domainEventPublisher Publisher for domain events.
     * @param applicationEventPublisher Publisher for application events.
     * @param configService Service for building game configurations.
     */
    public StartGameUseCase(
            GameFactory gameFactory,
            GameRepositoryPort gameRepository,
            TimerServicePort timerService,
            PlayerContextService playerContextService,
            DomainEventPublisher domainEventPublisher,
            ApplicationEventPublisher applicationEventPublisher,
            GameConfigurationService configService) {
        this.gameFactory = gameFactory;
        this.gameRepository = gameRepository;
        this.timerService = timerService;
        this.playerContextService = playerContextService;
        this.domainEventPublisher = domainEventPublisher;
        this.applicationEventPublisher = applicationEventPublisher;
        this.configService = configService;
    }

    /**
     * Starts a new game by validating preconditions, initializing the game,
     * and starting the game lifecycle.
     *
     * @param adminId ID of the admin player.
     * @param config Game configuration command.
     * @throws ApplicationException if lobby doesn't exist
     * @throws NotAdminException if the requesting player is not the admin
     */
    public void execute(String adminId, StartGameCommand config) {
        log.info("Starting game: adminId={}, playerCount to start with={}",
                adminId, gameRepository.getGame() != null ? gameRepository.getGame().getPlayerCount() : 0);

        Game lobbyGame = gameRepository.getGame();

        validateLobbyExists(lobbyGame);
        validateGameInLobby(lobbyGame);
        validateAdminPermission(adminId);
        validateMinimumPlayers(lobbyGame);

        var gameConfig = configService.buildGameConfiguration(config);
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

        domainEventPublisher.publishEventsFrom(initializedGame);
        applicationEventPublisher.publish(new GameSnapshot(initializedGame, GameSnapshot.Type.START));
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
}
