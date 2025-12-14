package mci.dibse.crazylabyrinth.gameserver.application.event.handler;

import mci.dibse.crazylabyrinth.gameserver.application.event.*;
import mci.dibse.crazylabyrinth.gameserver.application.mapper.ApplicationDTOMapper;
import mci.dibse.crazylabyrinth.gameserver.application.mapper.PlayerStateAssembler;
import mci.dibse.crazylabyrinth.gameserver.application.model.GameState;
import mci.dibse.crazylabyrinth.gameserver.application.model.PlayerWithSessionState;
import mci.dibse.crazylabyrinth.gameserver.application.port.NotificationServicePort;
import mci.dibse.crazylabyrinth.gameserver.application.port.TimerServicePort;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.game.GameTimerExpiredUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.lobby.ReturnToLobbyUseCase;
import mci.dibse.crazylabyrinth.gameserver.application.usecase.player.PlayerTurnTimedOutUseCase;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Handler for application-level events and coordinator of related infrastructure concerns.
 * <p>
 * Listens for application events (lobbies, connections, notifications, timers) and
 * coordinates appropriate infrastructure responses such as client notifications and
 * service invocations.
 * </p>
 */
@Component
public class ApplicationEventHandler {

    /**
     * Logger for event handling diagnostics and errors.
     */
    private static final Logger log = LoggerFactory.getLogger(ApplicationEventHandler.class);

    /**
     * Port for sending notifications to connected clients.
     */
    private final NotificationServicePort notificationService;

    /**
     * Use case for handling game timer expiration.
     */
    private final GameTimerExpiredUseCase gameTimerExpiredUseCase;

    /**
     * Use case for returning players to the lobby after game completion.
     */
    private final ReturnToLobbyUseCase returnToLobbyUseCase;

    /**
     * Use case for handling player timeout scenarios.
     */
    private final PlayerTurnTimedOutUseCase playerTurnTimedOutUseCase;

    /**
     * Repository for accessing the current game state.
     */
    private final GameRepositoryPort gameRepository;

    /**
     * Mapper for converting domain events to application DTOs.
     */
    private final ApplicationDTOMapper applicationDtoMapper;

    /**
     * Port for accessing timer-related services.
     */
    private final TimerServicePort timerService;

    /**
     * Assembler for player state transformations.
     */
    private final PlayerStateAssembler playerStateAssembler;

    /**
     * Constructs an ApplicationEventHandler with required dependencies.
     * @param notificationService port for sending notifications to clients
     * @param gameTimerExpiredUseCase use case for game timer expiration
     * @param returnToLobbyUseCase use case for returning players to lobby
     * @param playerTurnTimedOutUseCase use case for timeout handling
     * @param gameRepository repository for game state
     * @param applicationDtoMapper mapper for domain to application DTO conversion
     * @param timerService port for accessing timer-related services
     * @param playerStateAssembler assembler for player state transformations
     */
    public ApplicationEventHandler(
            NotificationServicePort notificationService,
            GameTimerExpiredUseCase gameTimerExpiredUseCase,
            ReturnToLobbyUseCase returnToLobbyUseCase,
            PlayerTurnTimedOutUseCase playerTurnTimedOutUseCase,
            GameRepositoryPort gameRepository,
            ApplicationDTOMapper applicationDtoMapper,
            TimerServicePort timerService,
            PlayerStateAssembler playerStateAssembler) {
        this.notificationService = notificationService;
        this.gameTimerExpiredUseCase = gameTimerExpiredUseCase;
        this.returnToLobbyUseCase = returnToLobbyUseCase;
        this.playerTurnTimedOutUseCase = playerTurnTimedOutUseCase;
        this.gameRepository = gameRepository;
        this.applicationDtoMapper = applicationDtoMapper;
        this.timerService = timerService;
        this.playerStateAssembler = playerStateAssembler;
    }

    /**
     * Handles LobbyStateChangedEvent by notifying all clients of the updated lobby state.
     *
     * @param event the lobby state changed event
     */
    @EventListener
    public void handleLobbyStateChanged(LobbyStateChangedEvent event) {
        List<PlayerWithSessionState> sessionPlayers = playerStateAssembler.toPlayerWithSessionStates(event.getPlayers());
        notificationService.notifyLobbyState(sessionPlayers);
    }

    /**
     * Handles PlayerConnectedEvent by sending connection acknowledgment and server info.
     *
     * @param event the player connected event
     */
    @EventListener
    public void handlePlayerConnected(PlayerConnectedEvent event) {
        notificationService.sendConnectAck(event.getNewPlayerId(), event.getIdentifierToken());
    }

    /**
     * Handles GameOverNotificationEvent by notifying all clients of the final results.
     * This event contains ranking information which is calculated at the application layer.
     * Passes data directly without wrapper - refactored to eliminate GameOver model.
     * @param event the game over notification event
     */
    @EventListener
    public void handleGameOverNotification(GameOverNotificationEvent event) {
        notificationService.notifyGameOver(event.getWinnerId(), event.getRanking());
        Game finishedGame = gameRepository.getGame();
        if (finishedGame != null) {
            returnToLobbyUseCase.execute(finishedGame);
        }
    }

    @EventListener
    public void handlePlayerInfoChanged(PlayerInfoChangedEvent event) {
        PlayerWithSessionState playerWithSessionState = playerStateAssembler.toPlayerWithSessionState(event.getPlayer());
        notificationService.notifyPlayerInfoUpdate(playerWithSessionState);
    }

    /**
     * Handles GameTimerExpiredEvent by executing the game timer expired use case.
     * This triggers early game termination when the time limit is reached.
     * @param event the game timer expired event
     */
    @EventListener
    public void handleGameTimerExpired(GameTimerExpiredEvent event) {
        gameTimerExpiredUseCase.execute();
    }

    /**
     * Handles TurnTimerExpiredEvent by triggering turn timeout logic.
     * This is an application-level concern related to timer expiration.
     * Delegates to HandlePlayerTimeoutUseCase for orchestration.
     * @param event the turn timer expired event
     */
    @EventListener
    public void handleTurnTimerExpired(TurnTimerExpiredEvent event) {
        playerTurnTimedOutUseCase.execute(event.getPlayerId());
    }


    /**
     * Handles AchievementUnlockedEvent by notifying all clients.
     * This is an application-level concern as achievements are not part of the domain.
     * @param event the achievement unlocked event
     */
    @EventListener
    public void handleAchievementUnlocked(AchievementUnlockedEvent event) {
        notificationService.notifyAchievementUnlocked(event.getPlayerId(), event.getAchievementType());
    }

    /**
     * Handles GameStateChangedEvent by broadcasting game state to all clients.
     * This consolidates multiple domain events into a single efficient notification.
     * This is an application-level concern (notification coordination), not domain logic.
     * @param event the game state changed event
     */
    @EventListener
    public void handleGameStateChanged(GameStateEvent event) {
        GameState gameState = buildGameStateFromEvent(event);
        notificationService.notifyGameStateUpdate(gameState);
    }

    /**
     * Handles GameStartedEvent by notifying all clients that the game has started.
     * This is an application-level concern related to game lifecycle notifications.
     * @param event the game started event
     */
    @EventListener
    public void handleGameStarted(GameStateEvent event) {
        GameState gameState = buildGameStateFromEvent(event);
        notificationService.notifyGameStarted(gameState);
    }

    /**
     * Assembles GameState DTO from GameStateEvent for client notification.
     * @param event the game state event
     * @return the assembled GameState DTO
     */
    public GameState buildGameStateFromEvent(GameStateEvent event) {
        Game game = event.getGame();

        List<PlayerWithSessionState> sessionPlayers =
                playerStateAssembler.toPlayerWithSessionStates(game.getPlayers());

        String gameEndTime = timerService.getGameEndTime();
        String turnEndTime = timerService.getTurnEndTime();

        return applicationDtoMapper.mapToGameStateDTO(
                game,
                sessionPlayers,
                turnEndTime,
                gameEndTime
        );
    }
}