package mci.dibse.crazylabyrinth.gameserver.domain.event;

/**
 * Domain event indicating that a game has started and entered the active phase.
 * <p>
 * This event is published when the game transitions from LOBBY status to IN_PROGRESS status.
 * </p>
 */
public class GameStartedEvent extends DomainEvent {

    /**
     * The ID of the game that started.
     */
    private final String gameId;

    /**
     * Constructs a GameStartedEvent for the specified game.
     * @param gameId the ID of the game that started
     */
    public GameStartedEvent(String gameId) {
        super();
        this.gameId = gameId;
    }

    /**
     * Returns the ID of the game that started.
     * @return the game ID
     */
    public String getGameId() {
        return gameId;
    }
}
