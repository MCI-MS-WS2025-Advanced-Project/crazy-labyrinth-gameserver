package mci.dibse.crazylabyrinth.gameserver.application.event.publisher;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.TestDataBuilder;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

/**
 * Unit tests for DomainEventPublisher
 * Tests domain event publishing from game aggregate
 * Maps to test cases: UT-DOMPUB-01 through UT-DOMPUB-02
 * Requirements: S13.2.1 (Domain Event Publishing)
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("DomainEventPublisher Tests")
class DomainEventPublisherTest {

    @Mock
    private ApplicationEventPublisher springEventPublisher;

    private DomainEventPublisher publisher;

    @BeforeEach
    void setUp() {
        publisher = new DomainEventPublisher(springEventPublisher);
    }

    @Test
    @DisplayName("UT-DOMPUB-01: Clears events after publishing")
    void testClearsEventsAfterPublishing() {
        // GIVEN: Game with domain events
        Game game = TestDataBuilder.createGameWithFullyConnectedBoard(2);
        game.start();
        assertFalse(game.getDomainEvents().isEmpty());

        // WHEN: Publish events
        publisher.publishEventsFrom(game);

        // THEN: Events cleared
        assertTrue(game.getDomainEvents().isEmpty());
    }

    @Test
    @DisplayName("UT-DOMPUB-02: Handles game with no events")
    void testHandlesGameWithNoEvents() {
        // GIVEN: Game with no events
        Game game = TestDataBuilder.createLobbyGame(0);

        // WHEN: Publish events
        publisher.publishEventsFrom(game);

        // THEN: No exception thrown, events remain empty
        assertTrue(game.getDomainEvents().isEmpty());
    }
}
