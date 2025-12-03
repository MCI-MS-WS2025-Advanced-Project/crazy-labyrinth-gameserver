package mci.dibse.crazylabyrinth.gameserver.domain.event;

/**
 * Event indicating that a player's action sequence has been completed.
 * This marks the completion of a logical game action (push, move, bonus use) in domain terms.
 *
 * In the Crazy Labyrinth domain, player actions consist of multiple sub-operations
 * (e.g., move + treasure collection + bonus pickup), but represent a single turn action.
 * This event signals that all domain changes for the action have been processed.
 *
 * Unlike fine-grained events (BoardShiftedEvent, PlayerMovedEvent, etc.) that represent
 * individual domain state transitions, this event represents the completion of a
 * domain-meaningful action boundary.
 */
public class GameStateChangedEvent extends DomainEvent {

    private final String gameId;

    public GameStateChangedEvent(String gameId) {
        super();
        this.gameId = gameId;
    }

    public String getGameId() {
        return gameId;
    }
}

