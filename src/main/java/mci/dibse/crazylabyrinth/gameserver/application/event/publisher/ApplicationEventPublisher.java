package mci.dibse.crazylabyrinth.gameserver.application.event.publisher;

import mci.dibse.crazylabyrinth.gameserver.application.event.ApplicationEvent;
import org.springframework.stereotype.Component;

/**
 * Publisher for application-level events using Spring's event bus.
 * <p>
 * Provides a consistent abstraction for publishing application events to all interested listeners.
 * Wraps Spring's ApplicationEventPublisher to maintain loose coupling throughout the application.
 * </p>
 */
@Component
public class ApplicationEventPublisher {

    /**
     * Spring's application event publisher for broadcasting events.
     */
    private final org.springframework.context.ApplicationEventPublisher eventPublisher;

    /**
     * Constructs an ApplicationEventPublisher with Spring's event publisher.
     * @param eventPublisher Spring's ApplicationEventPublisher
     */
    public ApplicationEventPublisher(org.springframework.context.ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    /**
     * Publishes an application event to all interested listeners.
     * @param event the application event to publish
     */
    public void publish(ApplicationEvent event) {
        eventPublisher.publishEvent(event);
    }
}
