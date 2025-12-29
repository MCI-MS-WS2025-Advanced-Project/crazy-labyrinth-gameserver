package mci.dibse.crazylabyrinth.gameserver.application.event.publisher;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.application.event.GameStateChangedEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

/**
 * Unit tests for ApplicationEventPublisher
 * Tests Spring event publishing integration
 * Maps to test cases: UT-EVTPUB-01 through UT-EVTPUB-02
 * Requirements: S11.1.1 (Event Publishing)
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ApplicationEventPublisher Tests")
class ApplicationEventPublisherTest {

    @Mock
    private ApplicationEventPublisher springPublisher;

    private mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher publisher;

    @BeforeEach
    void setUp() {
        publisher = new mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher(springPublisher);
    }

    /**
     * UT-EVTPUB-01: Events published to Spring context
     * Verifies events are delegated to Spring's event publisher
     */
    @Test
    @DisplayName("UT-EVTPUB-01: Events published to Spring")
    void testEventsPublishedToSpring() {
        // GIVEN: Application event
        GameStateChangedEvent event = new GameStateChangedEvent("game-123");

        // WHEN: Publishing event
        publisher.publish(event);

        // THEN: Spring publisher receives event
        verify(springPublisher, times(1)).publishEvent(event);
    }

    /**
     * UT-EVTPUB-02: Multiple events published independently
     * Verifies multiple events are published correctly
     */
    @Test
    @DisplayName("UT-EVTPUB-02: Multiple events published")
    void testMultipleEventsPublished() {
        // GIVEN: Multiple events
        GameStateChangedEvent event1 = new GameStateChangedEvent("game-1");
        GameStateChangedEvent event2 = new GameStateChangedEvent("game-2");

        // WHEN: Publishing multiple events
        publisher.publish(event1);
        publisher.publish(event2);

        // THEN: Both published to Spring
        verify(springPublisher).publishEvent(event1);
        verify(springPublisher).publishEvent(event2);
    }
}
