package mci.dibse.crazylabyrinth.gameserver.application.event.publisher;

import mci.dibse.crazylabyrinth.gameserver.domain.event.DomainEvent;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Publisher for domain events using Spring's event bus.
 * <p>
 * Bridges domain events from the game aggregate with Spring's event mechanism.
 * Extracts domain events from game aggregate roots, publishes them, and clears them
 * to ensure events are only published once.
 * </p>
 */
@Component
public class DomainEventPublisher {

    /**
     * Spring's application event publisher for broadcasting domain events.
     */
    private final ApplicationEventPublisher eventPublisher;

    /**
     * Constructs a DomainEventPublisher with Spring's event publisher.
     * @param eventPublisher Spring's ApplicationEventPublisher
     */
    public DomainEventPublisher(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    /**
     * Publishes all domain events from a game aggregate and clears them.
     * <p>
     * Iterates over all pending domain events from the game, publishes each one,
     * then clears the event list to prevent duplicate publishing.
     * </p>
     * @param game the game aggregate containing domain events
     */
    public void publishEventsFrom(Game game) {
        for (DomainEvent event : game.getDomainEvents()) {
            eventPublisher.publishEvent(event);
        }
        game.clearDomainEvents();
    }
}
