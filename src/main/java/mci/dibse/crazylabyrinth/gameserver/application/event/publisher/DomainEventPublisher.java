package mci.dibse.crazylabyrinth.gameserver.application.event.publisher;

import mci.dibse.crazylabyrinth.gameserver.domain.event.DomainEvent;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final Logger log = LoggerFactory.getLogger(DomainEventPublisher.class);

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
        var events = game.getDomainEvents();
        if (!events.isEmpty()) {
            log.debug("Publishing {} domain events from game: gameId={}", events.size(), game.getId());
        }
        for (DomainEvent event : events) {
            log.debug("Publishing domain event: {}", event.getClass().getSimpleName());
            eventPublisher.publishEvent(event);
        }
        game.clearDomainEvents();
    }
}
