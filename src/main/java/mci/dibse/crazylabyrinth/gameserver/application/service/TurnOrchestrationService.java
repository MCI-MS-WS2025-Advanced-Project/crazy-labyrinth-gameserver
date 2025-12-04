package mci.dibse.crazylabyrinth.gameserver.application.service;

import mci.dibse.crazylabyrinth.gameserver.application.event.PlayerTurnStartedEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.mapper.ApplicationDTOMapper;
import mci.dibse.crazylabyrinth.gameserver.application.port.TimerServicePort;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.springframework.stereotype.Service;

/**
 * Manages turn-related infrastructure, including timers and notifications.
 */
@Service
public class TurnOrchestrationService {

    private final GameRepositoryPort gameRepository;
    private final TimerServicePort timerService;
    private final AIPlayerService aiPlayerService;
    private final PlayerSessionService playerSessionService;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final ApplicationDTOMapper applicationDtoMapper;

    public TurnOrchestrationService(
            GameRepositoryPort gameRepository,
            TimerServicePort timerService,
            AIPlayerService aiPlayerService,
            PlayerSessionService playerSessionService,
            ApplicationEventPublisher applicationEventPublisher,
            ApplicationDTOMapper applicationDtoMapper) {
        this.gameRepository = gameRepository;
        this.timerService = timerService;
        this.aiPlayerService = aiPlayerService;
        this.playerSessionService = playerSessionService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.applicationDtoMapper = applicationDtoMapper;
    }

    /**
     * Handles the start of a turn, including timer setup and notifications.
     *
     * @param currentPlayerId the unique identifier of the player whose turn it is
     */
    public void onTurnStarted(String currentPlayerId) {
        Game game = gameRepository.getGame();
        if (game == null) {
            return;
        }

        startTurnTimer(currentPlayerId);
        notifyPlayerTurnStarted(game);
        triggerAiIfNeeded(game, currentPlayerId);
    }

    private void startTurnTimer(String playerId) {
        timerService.startTurnTimer(playerId);
    }

    private void notifyPlayerTurnStarted(Game game) {
        var currentPlayer = game.getCurrentPlayer();
        Tile spareTile = applicationDtoMapper.mapToTileDTO(game.getBoard().getSpareTile());

        applicationEventPublisher.publish(
                new PlayerTurnStartedEvent(
                        currentPlayer.getId(),
                        currentPlayer.getName(),
                        spareTile,
                        timerService.getTotalTurnTimeSeconds()
                )
        );
    }

    private void triggerAiIfNeeded(Game game, String playerId) {
        if (playerSessionService.isAiControlled(playerId)) {
            aiPlayerService.executeFullTurn(game, playerId);
        }
    }

    /**
     * Stops the turn timer.
     */
    public void stopTurnTimer() {
        timerService.stopTurnTimer();
    }
}
