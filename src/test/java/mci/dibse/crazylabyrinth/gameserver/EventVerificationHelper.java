package mci.dibse.crazylabyrinth.gameserver;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import mci.dibse.crazylabyrinth.gameserver.application.event.ApplicationEvent;
import mci.dibse.crazylabyrinth.gameserver.domain.event.DomainEvent;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;

/**
 * Helper utility for verifying event publishing and content in tests.
 *
 * <p>This class provides helpers for:
 * - Verifying domain events were published by game aggregate
 * - Verifying specific event types are present
 * - Capturing and asserting event content
 * - Counting events of specific types
 *
 * <p>Usage example:
 * <pre>
 *     Game game = TestDataBuilder.createGameInProgress(2, 0);
 *     game.start();
 *
 *     EventVerificationHelper.assertEventPublished(game, GameStartedEvent.class);
 *     GameStartedEvent event = EventVerificationHelper.getEvent(game, GameStartedEvent.class);
 *     assertEquals("gameId", event.getGameId());
 * </pre>
 */
public class EventVerificationHelper {

    // ========== Domain Event Verification ==========

    /**
     * Asserts that at least one event of the specified type was published by the game.
     *
     * @param game game aggregate
     * @param eventClass event class to check for
     * @param <T> event type
     */
    public static <T extends DomainEvent> void assertEventPublished(Game game, Class<T> eventClass) {
        boolean found = game.getDomainEvents().stream()
                .anyMatch(eventClass::isInstance);

        assertTrue(found, "Expected event " + eventClass.getSimpleName() + " to be published");
    }

    /**
     * Asserts that no events of the specified type were published by the game.
     *
     * @param game game aggregate
     * @param eventClass event class to check for
     * @param <T> event type
     */
    public static <T extends DomainEvent> void assertEventNotPublished(Game game, Class<T> eventClass) {
        boolean found = game.getDomainEvents().stream()
                .anyMatch(eventClass::isInstance);

        assertFalse(found, "Expected event " + eventClass.getSimpleName() + " NOT to be published");
    }

    /**
     * Gets the first event of the specified type from the game's domain events.
     *
     * @param game game aggregate
     * @param eventClass event class to retrieve
     * @param <T> event type
     * @return the event instance
     * @throws AssertionError if no event of that type was found
     */
    @SuppressWarnings("unchecked")
    public static <T extends DomainEvent> T getEvent(Game game, Class<T> eventClass) {
        Optional<DomainEvent> event = game.getDomainEvents().stream()
                .filter(eventClass::isInstance)
                .findFirst();

        assertTrue(event.isPresent(), "Expected to find event " + eventClass.getSimpleName());
        return (T) event.get();
    }

    /**
     * Gets all events of the specified type from the game's domain events.
     *
     * @param game game aggregate
     * @param eventClass event class to retrieve
     * @param <T> event type
     * @return list of matching events
     */
    @SuppressWarnings("unchecked")
    public static <T extends DomainEvent> List<T> getAllEvents(Game game, Class<T> eventClass) {
        return game.getDomainEvents().stream()
                .filter(eventClass::isInstance)
                .map(e -> (T) e)
                .collect(Collectors.toList());
    }

    /**
     * Counts the number of events of the specified type.
     *
     * @param game game aggregate
     * @param eventClass event class to count
     * @param <T> event type
     * @return number of matching events
     */
    public static <T extends DomainEvent> long countEvents(Game game, Class<T> eventClass) {
        return game.getDomainEvents().stream()
                .filter(eventClass::isInstance)
                .count();
    }

    /**
     * Asserts that exactly N events of the specified type were published.
     *
     * @param game game aggregate
     * @param eventClass event class to check for
     * @param expectedCount expected number of events
     * @param <T> event type
     */
    public static <T extends DomainEvent> void assertEventCount(
            Game game, Class<T> eventClass, int expectedCount) {
        long actualCount = countEvents(game, eventClass);
        assertEquals(
                expectedCount,
                actualCount,
                "Expected " + expectedCount + " " + eventClass.getSimpleName()
                        + " events but found " + actualCount);
    }

    // ========== Domain Event List Verification ==========

    /**
     * Asserts that the game has published at least one domain event.
     *
     * @param game game aggregate
     */
    public static void assertHasDomainEvents(Game game) {
        assertFalse(game.getDomainEvents().isEmpty(), "Expected game to have published domain events");
    }

    /**
     * Asserts that the game has not published any domain events.
     *
     * @param game game aggregate
     */
    public static void assertNoDomainEvents(Game game) {
        assertTrue(game.getDomainEvents().isEmpty(), "Expected game to have no domain events");
    }

    /**
     * Gets the total number of domain events published by the game.
     *
     * @param game game aggregate
     * @return number of domain events
     */
    public static int getDomainEventCount(Game game) {
        return game.getDomainEvents().size();
    }

    // ========== Event Content Verification ==========

    /**
     * Verifies that an event of the specified type contains the expected data.
     * Uses a custom verification function.
     *
     * @param game game aggregate
     * @param eventClass event class to verify
     * @param verification verification function that returns true if event is valid
     * @param <T> event type
     */
    public static <T extends DomainEvent> void verifyEventContent(
            Game game, Class<T> eventClass, java.util.function.Predicate<T> verification) {
        T event = getEvent(game, eventClass);
        assertTrue(
                verification.test(event),
                "Event " + eventClass.getSimpleName() + " did not pass verification");
    }

    // ========== Event Order Verification ==========

    /**
     * Asserts that event A was published before event B.
     *
     * @param game game aggregate
     * @param firstEventClass first event class (should come before second)
     * @param secondEventClass second event class (should come after first)
     * @param <T1> first event type
     * @param <T2> second event type
     */
    public static <T1 extends DomainEvent, T2 extends DomainEvent> void assertEventOrder(
            Game game, Class<T1> firstEventClass, Class<T2> secondEventClass) {
        List<DomainEvent> events = game.getDomainEvents();

        int firstIndex = -1;
        int secondIndex = -1;

        for (int i = 0; i < events.size(); i++) {
            if (firstEventClass.isInstance(events.get(i)) && firstIndex == -1) {
                firstIndex = i;
            }
            if (secondEventClass.isInstance(events.get(i)) && secondIndex == -1) {
                secondIndex = i;
            }
        }

        assertTrue(firstIndex >= 0, "First event " + firstEventClass.getSimpleName() + " not found");
        assertTrue(secondIndex >= 0, "Second event " + secondEventClass.getSimpleName() + " not found");
        assertTrue(
                firstIndex < secondIndex,
                "Expected " + firstEventClass.getSimpleName() + " to be published before "
                        + secondEventClass.getSimpleName());
    }

    // ========== Utility Methods ==========

    /**
     * Clears all domain events from the game.
     * Useful for testing specific operations in isolation.
     *
     * @param game game aggregate
     */
    public static void clearEvents(Game game) {
        game.clearDomainEvents();
    }

    /**
     * Gets a string representation of all domain events for debugging.
     *
     * @param game game aggregate
     * @return string listing all event types
     */
    public static String getEventSummary(Game game) {
        return game.getDomainEvents().stream()
                .map(e -> e.getClass().getSimpleName())
                .collect(Collectors.joining(", ", "[", "]"));
    }

    // ========== Application Event Verification (for future use) ==========

    /**
     * Placeholder for application event verification.
     * Application events are published via Spring's event bus and need different verification.
     * Use MockRepositoryHelper for verifying ApplicationEventPublisher interactions.
     */
    private EventVerificationHelper() {
        // Utility class - prevent instantiation
    }
}
