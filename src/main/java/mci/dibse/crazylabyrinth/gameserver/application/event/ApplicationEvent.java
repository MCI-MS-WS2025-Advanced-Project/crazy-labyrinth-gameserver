package mci.dibse.crazylabyrinth.gameserver.application.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Base class for all application events.
 * Application events represent application-layer concerns such as notifications,
 * timers, and cross-cutting concerns that are not pure domain logic.
 */
public abstract class ApplicationEvent {

    private final String eventId;
    private final Instant occurredOn;

    protected ApplicationEvent() {
        this.eventId = UUID.randomUUID().toString();
        this.occurredOn = Instant.now();
    }

    public String getEventId() {
        return eventId;
    }

    public Instant getOccurredOn() {
        return occurredOn;
    }
}


