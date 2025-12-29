package mci.dibse.crazylabyrinth.gameserver;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.DomainEventPublisher;
import mci.dibse.crazylabyrinth.gameserver.domain.event.DomainEvent;
import mci.dibse.crazylabyrinth.gameserver.domain.model.Game;
import mci.dibse.crazylabyrinth.gameserver.domain.repository.GameRepositoryPort;
import org.mockito.ArgumentCaptor;

/**
 * Helper utility for standardized mock repository and event publisher setup in tests.
 *
 * <p>This class provides common mocking patterns used across use case tests, including:
 * - Setting up game repository to return specific games
 * - Verifying game save operations
 * - Verifying event publishing
 * - Capturing published events for assertions
 *
 * <p>Usage example:
 * <pre>
 *     Game game = TestDataBuilder.createGameInProgress(2, 0);
 *     MockRepositoryHelper.setupGameRepository(gameRepository, game);
 *
 *     // Execute use case
 *     useCase.execute(command);
 *
 *     // Verify
 *     MockRepositoryHelper.verifyGameSaved(gameRepository);
 *     MockRepositoryHelper.verifyDomainEventsPublished(domainEventPublisher, game);
 * </pre>
 */
public class MockRepositoryHelper {

    // ========== Game Repository Setup ==========

    /**
     * Sets up a mock GameRepositoryPort to return the specified game.
     *
     * @param repository mock GameRepositoryPort
     * @param game game to return from getGame()
     */
    public static void setupGameRepository(GameRepositoryPort repository, Game game) {
        when(repository.getGame()).thenReturn(game);
    }

    /**
     * Sets up a mock GameRepositoryPort to return null (no game exists).
     *
     * @param repository mock GameRepositoryPort
     */
    public static void setupEmptyGameRepository(GameRepositoryPort repository) {
        when(repository.getGame()).thenReturn(null);
    }

    // ========== Game Repository Verification ==========

    /**
     * Verifies that game was saved exactly once.
     *
     * @param repository mock GameRepositoryPort
     */
    public static void verifyGameSaved(GameRepositoryPort repository) {
        verify(repository, times(1)).save(any(Game.class));
    }

    /**
     * Verifies that game was saved with specific instance.
     *
     * @param repository mock GameRepositoryPort
     * @param expectedGame expected game instance
     */
    public static void verifyGameSaved(GameRepositoryPort repository, Game expectedGame) {
        verify(repository, times(1)).save(expectedGame);
    }

    /**
     * Verifies that game was never saved.
     *
     * @param repository mock GameRepositoryPort
     */
    public static void verifyGameNeverSaved(GameRepositoryPort repository) {
        verify(repository, never()).save(any(Game.class));
    }

    /**
     * Captures the game that was saved for further assertions.
     *
     * @param repository mock GameRepositoryPort
     * @return ArgumentCaptor for Game
     */
    public static ArgumentCaptor<Game> captureSavedGame(GameRepositoryPort repository) {
        ArgumentCaptor<Game> gameCaptor = ArgumentCaptor.forClass(Game.class);
        verify(repository).save(gameCaptor.capture());
        return gameCaptor;
    }

    // ========== Domain Event Publisher Verification ==========

    /**
     * Verifies that domain events from the game were published.
     *
     * @param publisher mock DomainEventPublisher
     * @param game game whose events should be published
     */
    public static void verifyDomainEventsPublished(DomainEventPublisher publisher, Game game) {
        verify(publisher, times(1)).publishEventsFrom(game);
    }

    /**
     * Verifies that domain events were never published.
     *
     * @param publisher mock DomainEventPublisher
     */
    public static void verifyDomainEventsNeverPublished(DomainEventPublisher publisher) {
        verify(publisher, never()).publishEventsFrom(any(Game.class));
    }

    /**
     * Verifies that domain events were published at least once.
     * Note: DomainEventPublisher only has publishEventsFrom(Game), not individual event publishing.
     *
     * @param publisher mock DomainEventPublisher
     */
    public static void verifyDomainEventsPublishedAtLeastOnce(DomainEventPublisher publisher) {
        verify(publisher, atLeastOnce()).publishEventsFrom(any(Game.class));
    }

    // ========== Application Event Publisher Verification ==========

    /**
     * Verifies that an application event was published.
     *
     * @param publisher mock ApplicationEventPublisher
     */
    public static void verifyApplicationEventPublished(ApplicationEventPublisher publisher) {
        verify(publisher, atLeastOnce()).publish(any(mci.dibse.crazylabyrinth.gameserver.application.event.ApplicationEvent.class));
    }

    /**
     * Verifies that a specific application event was published.
     *
     * @param publisher mock ApplicationEventPublisher
     * @param eventClass class of the expected event (must extend ApplicationEvent)
     * @param <T> event type extending ApplicationEvent
     */
    public static <T extends mci.dibse.crazylabyrinth.gameserver.application.event.ApplicationEvent> void verifyApplicationEventPublished(
            ApplicationEventPublisher publisher, Class<T> eventClass) {
        verify(publisher, atLeastOnce()).publish(any(eventClass));
    }

    /**
     * Verifies that no application events were published.
     *
     * @param publisher mock ApplicationEventPublisher
     */
    public static void verifyNoApplicationEventsPublished(ApplicationEventPublisher publisher) {
        verify(publisher, never()).publish(any(mci.dibse.crazylabyrinth.gameserver.application.event.ApplicationEvent.class));
    }

    /**
     * Captures an application event that was published for further assertions.
     *
     * @param publisher mock ApplicationEventPublisher
     * @param eventClass class of the event to capture (must extend ApplicationEvent)
     * @param <T> event type extending ApplicationEvent
     * @return ArgumentCaptor for the event
     */
    public static <T extends mci.dibse.crazylabyrinth.gameserver.application.event.ApplicationEvent> ArgumentCaptor<T> captureApplicationEvent(
            ApplicationEventPublisher publisher, Class<T> eventClass) {
        ArgumentCaptor<T> eventCaptor = ArgumentCaptor.forClass(eventClass);
        verify(publisher, atLeastOnce()).publish(eventCaptor.capture());
        return eventCaptor;
    }

    // ========== Combined Verification Patterns ==========

    /**
     * Verifies the standard use case pattern: save game and publish events.
     *
     * @param repository mock GameRepositoryPort
     * @param domainEventPublisher mock DomainEventPublisher
     * @param game game instance
     */
    public static void verifyUseCaseExecution(
            GameRepositoryPort repository, DomainEventPublisher domainEventPublisher, Game game) {
        verifyGameSaved(repository);
        verifyDomainEventsPublished(domainEventPublisher, game);
    }

    /**
     * Verifies the full use case pattern: save game and publish domain + application events.
     *
     * @param repository mock GameRepositoryPort
     * @param domainEventPublisher mock DomainEventPublisher
     * @param applicationEventPublisher mock ApplicationEventPublisher
     * @param game game instance
     */
    public static void verifyFullUseCaseExecution(
            GameRepositoryPort repository,
            DomainEventPublisher domainEventPublisher,
            ApplicationEventPublisher applicationEventPublisher,
            Game game) {
        verifyGameSaved(repository);
        verifyDomainEventsPublished(domainEventPublisher, game);
        verifyApplicationEventPublished(applicationEventPublisher);
    }

    // ========== Verification Count Helpers ==========

    /**
     * Verifies that game was saved exactly N times.
     *
     * @param repository mock GameRepositoryPort
     * @param times number of times save should have been called
     */
    public static void verifyGameSavedTimes(GameRepositoryPort repository, int times) {
        verify(repository, times(times)).save(any(Game.class));
    }

    /**
     * Verifies that events were published exactly N times.
     *
     * @param publisher mock DomainEventPublisher
     * @param times number of times publishEventsFrom should have been called
     */
    public static void verifyDomainEventsPublishedTimes(DomainEventPublisher publisher, int times) {
        verify(publisher, times(times)).publishEventsFrom(any(Game.class));
    }

    // ========== Reset Helpers ==========

    /**
     * Resets all interactions on the mock repository.
     * Useful for tests with multiple phases.
     *
     * @param repository mock GameRepositoryPort
     */
    public static void resetRepository(GameRepositoryPort repository) {
        reset(repository);
    }

    /**
     * Resets all interactions on the mock event publisher.
     *
     * @param publisher mock DomainEventPublisher
     */
    public static void resetEventPublisher(DomainEventPublisher publisher) {
        reset(publisher);
    }

    /**
     * Resets all interactions on multiple mocks.
     *
     * @param mocks mock objects to reset
     */
    public static void resetAll(Object... mocks) {
        reset(mocks);
    }
}
