package mci.dibse.crazylabyrinth.gameserver.application.usecase.game;

import mci.dibse.crazylabyrinth.gameserver.application.command.StartGameCommand;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.port.TimerServicePort;
import mci.dibse.crazylabyrinth.gameserver.application.service.GameConfigurationService;
import mci.dibse.crazylabyrinth.gameserver.application.service.SessionStateManager;
import mci.dibse.crazylabyrinth.gameserver.domain.exception.GameException;
import mci.dibse.crazylabyrinth.gameserver.domain.factory.GameFactory;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Player;
import mci.dibse.crazylabyrinth.gameserver.domain.model.PlayerCreationData;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Use case for starting a game.
 * Validates preconditions, initializes the game with configuration, and starts the game lifecycle.
 * Follows single responsibility: orchestrates the game start flow.
 */
@Service
public class StartGameUseCase {

    private final GameFactory gameFactory;
    private final GameRepositoryPort gameRepository;
    private final TimerServicePort timerService;
    private final SessionStateManager sessionStateManager;
    private final DomainEventPublisher eventPublisher;
    private final GameConfigurationService configService;

    public StartGameUseCase(
            GameFactory gameFactory,
            GameRepositoryPort gameRepository,
            TimerServicePort timerService,
            SessionStateManager sessionStateManager,
            DomainEventPublisher eventPublisher,
            GameConfigurationService configService) {
        this.gameFactory = gameFactory;
        this.gameRepository = gameRepository;
        this.timerService = timerService;
        this.sessionStateManager = sessionStateManager;
        this.eventPublisher = eventPublisher;
        this.configService = configService;
    }

    /**
     * Executes the start game use case.
     * @param adminId ID of the admin player
     * @param config Game configuration command
     * @throws GameException.GeneralGameException if validation fails
     */
    public void execute(String adminId, StartGameCommand config) {
        Game lobbyGame = gameRepository.getGame();

        validateLobbyExists(lobbyGame);
        validateGameInLobby(lobbyGame);
        validateAdminPermission(adminId);
        validatePlayersReady(lobbyGame);
        validateMinimumPlayers(lobbyGame);

        List<PlayerCreationData> playerCreationData = extractPlayerCreationData(lobbyGame);
        var gameConfig = configService.buildGameConfiguration(config);

        Game initializedGame = gameFactory.createInitializedGame(
                playerCreationData,
                gameConfig.boardSizeRows(),
                gameConfig.boardSizeCols(),
                gameConfig.treasureCardCount(),
                gameConfig.totalBonusCount()
        );

        initializedGame.start();
        gameRepository.save(initializedGame);
        eventPublisher.publishEventsFrom(initializedGame);

        timerService.startGameTimer(gameConfig.gameDurationInSeconds());
        //TODO Check if Turn by AI first player is executed
    }

    private void validateLobbyExists(Game lobbyGame) {
        if (lobbyGame == null) {
            throw new GameException.GeneralGameException("No lobby found. Connect players first.");
        }
    }

    private void validateGameInLobby(Game lobbyGame) {
        lobbyGame.ensureInLobby();
    }

    private void validateAdminPermission(String adminId) {
        if (!sessionStateManager.isAdmin(adminId)) {
            throw new GameException.GeneralGameException("Only the admin can start the game.");
        }
    }

    private void validatePlayersReady(Game lobbyGame) {
        if (!sessionStateManager.areAllPlayersReady()) {
            throw new GameException.GeneralGameException("Not all players are ready.");
        }
    }

    private void validateMinimumPlayers(Game lobbyGame) {
        lobbyGame.ensureMinimumPlayers();
    }

    private List<PlayerCreationData> extractPlayerCreationData(Game lobbyGame) {
        return lobbyGame.getPlayers().stream()
                .map(p -> new PlayerCreationData(p.getId(), p.getName(), p.getColor()))
                .toList();
    }
}

