package mci.dibse.crazylabyrinth.gameserver.domain.event;

/**
 * Domain event fired when a player's AI control status is toggled.
 * This indicates a player has been replaced by AI or AI has been disabled.
 */
public class PlayerAiControlToggledEvent extends DomainEvent {

    private final String gameId;
    private final String playerId;
    private final boolean aiEnabled;

    public PlayerAiControlToggledEvent(String gameId, String playerId, boolean aiEnabled) {
        super();
        this.gameId = gameId;
        this.playerId = playerId;
        this.aiEnabled = aiEnabled;
    }

    public String getGameId() {
        return gameId;
    }

    public String getPlayerId() {
        return playerId;
    }

    public boolean isAiEnabled() {
        return aiEnabled;
    }
}


