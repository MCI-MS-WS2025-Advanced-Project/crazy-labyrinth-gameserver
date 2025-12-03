package mci.dibse.crazylabyrinth.gameserver.application.event.publisher;

import mci.dibse.crazylabyrinth.gameserver.application.event.ApplicationEvent;
import org.springframework.stereotype.Component;

/**
 * Publishes application events to the Spring application event bus.
 * Provides a consistent abstraction for publishing application-layer events.
 * <p>
 * This publisher mirrors the pattern of DomainEventPublisher but for application events.
 * While domain events are collected in aggregates and published in batch,
 * application events are published immediately when they occur.
 * </p>
 */
@Component
public class ApplicationEventPublisher {

    private final org.springframework.context.ApplicationEventPublisher eventPublisher;

    public ApplicationEventPublisher(org.springframework.context.ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    /**
     * Publishes a single application event.
     * @param event the application event to publish
     */
    public void publish(ApplicationEvent event) {
        eventPublisher.publishEvent(event);
    }
}

