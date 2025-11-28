package mci.dibse.crazylabyrinth.gameserver.service;

import mci.dibse.crazylabyrinth.gameserver.message.event.PlayerTurnEvent;
import mci.dibse.crazylabyrinth.gameserver.model.PlayerState;
import mci.dibse.crazylabyrinth.gameserver.model.Tile;
import mci.dibse.crazylabyrinth.gameserver.model.TurnContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Implementation of TurnManagementService for managing turn transitions.
 */
@Service
public class TurnManagementServiceImpl implements TurnManagementService {

    private static final Logger log = LoggerFactory.getLogger(TurnManagementServiceImpl.class);

    private final EventMessageService messageService;

    private TurnContext currentTurnContext;
    private Integer gameDurationInSeconds;

    public TurnManagementServiceImpl(EventMessageService messageService) {
        this.messageService = messageService;
    }

    @Override
    public void initializeTurn(String firstPlayerId, Integer gameDurationInSeconds) {
        this.gameDurationInSeconds = gameDurationInSeconds;
        this.currentTurnContext = new TurnContext(firstPlayerId);
        log.info("Initialized turn for player: {}", firstPlayerId);
    }

    @Override
    public void startNextTurn(List<PlayerState> playerStates, Tile spareTile) {
        if (currentTurnContext == null) {
            log.error("Current turn context is null");
            return;
        }

        int currentIndex = -1;
        for (int i = 0; i < playerStates.size(); i++) {
            if (playerStates.get(i).getId().equals(currentTurnContext.getPlayerId())) {
                currentIndex = i;
                break;
            }
        }

        if (currentIndex == -1) {
            log.error("Current player not found in player states");
            return;
        }

        int nextIndex = (currentIndex + 1) % playerStates.size();
        String nextPlayerId = playerStates.get(nextIndex).getId();

        currentTurnContext = new TurnContext(nextPlayerId);

        PlayerTurnEvent turnEvent = new PlayerTurnEvent(
            currentTurnContext.getPlayerId(),
            spareTile,
            gameDurationInSeconds
        );
        messageService.broadcastEvent(turnEvent);

        log.info("Started turn for player: {}", currentTurnContext.getPlayerId());
    }

    @Override
    public TurnContext getCurrentTurnContext() {
        return currentTurnContext;
    }

    @Override
    public String getCurrentPlayerId() {
        return currentTurnContext != null ? currentTurnContext.getPlayerId() : null;
    }

    @Override
    public void reset() {
        this.currentTurnContext = null;
        this.gameDurationInSeconds = null;
        log.info("Turn management state reset");
    }
}

