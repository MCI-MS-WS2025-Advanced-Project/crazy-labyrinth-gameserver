package mci.dibse.crazylabyrinth.gameserver.application.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Abstract base class for all application-level events.
 * <p>
 * Application events represent concerns within the application layer such as
 * notifications, timers, and orchestration tasks that are not pure domain logic.
 * Each event has a unique ID and timestamp for tracking and ordering.
 * </p>
 */
public abstract class ApplicationEvent {

    /**
     * Unique identifier for this application event.
     */
    private final String eventId;

    /**
     * The instant in time when this event occurred.
     */
    private final Instant occurredOn;

    /**
     * Constructs an ApplicationEvent with an automatically generated unique ID and current timestamp.
     */
    protected ApplicationEvent() {
        this.eventId = UUID.randomUUID().toString();
        this.occurredOn = Instant.now();
    }

    /**
     * Returns the unique identifier of this event.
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
