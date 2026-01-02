package mci.dibse.crazylabyrinth.gameserver.application.event.publisher;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.TestDataBuilder;
import mci.dibse.crazylabyrinth.gameserver.application.event.GameSnapshot;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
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
        Game game = TestDataBuilder.createGameInProgress(2, 0);
        GameSnapshot event = new GameSnapshot(game, GameSnapshot.Type.UPDATE);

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
        Game game1 = TestDataBuilder.createGameInProgress(2, 0);
        Game game2 = TestDataBuilder.createGameInProgress(2, 0);
        GameSnapshot event1 = new GameSnapshot(game1, GameSnapshot.Type.START);
        GameSnapshot event2 = new GameSnapshot(game2, GameSnapshot.Type.UPDATE);

        // WHEN: Publishing multiple events
        publisher.publish(event1);
        publisher.publish(event2);

        // THEN: Both published to Spring
        verify(springPublisher).publishEvent(event1);
        verify(springPublisher).publishEvent(event2);
    }
}
