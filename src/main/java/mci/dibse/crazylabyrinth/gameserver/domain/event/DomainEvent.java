package mci.dibse.crazylabyrinth.gameserver.domain.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Abstract base class for all domain events in the Crazy Labyrinth game.
 * <p>
 * Domain events represent significant occurrences within the game domain that other
 * parts of the system may need to react to. Each event is uniquely identified and
 * timestamped to enable event sourcing and audit trails.
 * </p>
 */
public abstract class DomainEvent {

    /**
     * Unique identifier for this event instance.
     */
    private final String eventId;

    /**
     * The instant in time when this event occurred.
     */
    private final Instant occurredOn;

    /**
     * Constructs a DomainEvent with an automatically generated unique ID and current timestamp.
     */
    protected DomainEvent() {
        this.eventId = UUID.randomUUID().toString();
        this.occurredOn = Instant.now();
    }

    /**
     * Returns the unique identifier for this event.
     * @return the event ID
     */
    public String getEventId() {
        return eventId;
    }

    /**
     * Returns the instant when this event occurred.
     * @return the event timestamp
     */
    public Instant getOccurredOn() {
        return occurredOn;
    }
}
