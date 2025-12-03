package mci.dibse.crazylabyrinth.gameserver.application.event.publisher;

import mci.dibse.crazylabyrinth.gameserver.domain.event.DomainEvent;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Publishes domain events to the Spring application event bus.
 * Bridges domain events with Spring's event mechanism.
 */
@Component
public class DomainEventPublisher {

    private final ApplicationEventPublisher eventPublisher;

    public DomainEventPublisher(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    /**
     * Publishes all domain events from a game aggregate and clears them.
     * @param game the game aggregate with domain events
     */
    public void publishEventsFrom(Game game) {
        for (DomainEvent event : game.getDomainEvents()) {
            eventPublisher.publishEvent(event);
        }
        game.clearDomainEvents();
    }
}

