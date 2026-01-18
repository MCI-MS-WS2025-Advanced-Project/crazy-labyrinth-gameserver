package mci.dibse.crazylabyrinth.gameserver.infrastructure.adapter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import mci.dibse.crazylabyrinth.gameserver.application.event.GameTimerExpiredEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.TurnTimerExpiredEvent;
import mci.dibse.crazylabyrinth.gameserver.application.event.publisher.ApplicationEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.scheduling.TaskScheduler;

import java.time.Instant;
import java.util.concurrent.ScheduledFuture;

/**
 * Unit tests for SpringTimerServiceAdapter
 * Verifies correct timer management and event publishing
 * Maps to test cases: UT-TIMER-ADAPTER-01 through UT-TIMER-ADAPTER-12
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SpringTimerServiceAdapter Tests")
class SpringTimerServiceAdapterTest {

    @Mock
    private TaskScheduler taskScheduler;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Mock
    private ScheduledFuture<Object> scheduledFuture;

    private SpringTimerServiceAdapter adapter;
    private final Integer turnTimeoutSeconds = 60;

    @BeforeEach
    void setUp() {
        adapter = new SpringTimerServiceAdapter(taskScheduler, eventPublisher, turnTimeoutSeconds);

        // Setup taskScheduler to return mocked ScheduledFuture (lenient for tests that don't use it)
        lenient().when(taskScheduler.schedule(any(Runnable.class), any(Instant.class)))
                .thenReturn((ScheduledFuture) scheduledFuture);
    }

    @Nested
    @DisplayName("Game Timer Management")
    class GameTimerManagement {

        /**
         * UT-TIMER-ADAPTER-01: Starts game timer correctly
         */
        @Test
        @DisplayName("UT-TIMER-ADAPTER-01: Starts game timer")
        void testStartGameTimer() {
            // GIVEN: Duration for game timer
            long durationSeconds = 600;

            // WHEN: Starting game timer
            adapter.startGameTimer(durationSeconds);

            // THEN: Task scheduler is called to schedule timer
            verify(taskScheduler).schedule(any(Runnable.class), any(Instant.class));
        }

        /**
         * UT-TIMER-ADAPTER-02: Stops game timer correctly
         */
        @Test
        @DisplayName("UT-TIMER-ADAPTER-02: Stops game timer")
        void testStopGameTimer() {
            // GIVEN: Started game timer
            adapter.startGameTimer(600);

            // WHEN: Stopping game timer
            adapter.stopGameTimer();

            // THEN: Scheduled task is cancelled
            verify(scheduledFuture).cancel(false);
        }

        /**
         * UT-TIMER-ADAPTER-03: Stop game timer is safe when no timer running
         */
        @Test
        @DisplayName("UT-TIMER-ADAPTER-03: Stopping non-existent timer is safe")
        void testStopGameTimerWhenNotRunning() {
            // GIVEN: No game timer running

            // WHEN: Stopping game timer
            assertDoesNotThrow(() -> adapter.stopGameTimer());

            // THEN: No exception is thrown
        }

        /**
         * UT-TIMER-ADAPTER-04: Starting new game timer stops existing one
         */
        @Test
        @DisplayName("UT-TIMER-ADAPTER-04: Starting new timer stops existing one")
        void testStartGameTimerStopsExistingTimer() {
            // GIVEN: Already running game timer
            adapter.startGameTimer(600);

            // WHEN: Starting new game timer
            adapter.startGameTimer(300);

            // THEN: Previous timer is cancelled
            verify(scheduledFuture).cancel(false);
        }

        /**
         * UT-TIMER-ADAPTER-05: Returns game end time when timer is running
         */
        @Test
        @DisplayName("UT-TIMER-ADAPTER-05: Returns game end time")
        void testGetGameEndTime() {
            // GIVEN: Started game timer
            adapter.startGameTimer(600);

            // WHEN: Getting game end time
            String endTime = adapter.getGameEndTime();

            // THEN: End time is not null
            assertNotNull(endTime);
        }

        /**
         * UT-TIMER-ADAPTER-06: Returns null when game timer is not running
         */
        @Test
        @DisplayName("UT-TIMER-ADAPTER-06: Returns null when timer not running")
        void testGetGameEndTimeWhenNotRunning() {
            // GIVEN: No game timer running

            // WHEN: Getting game end time
            String endTime = adapter.getGameEndTime();

            // THEN: End time is null
            assertNull(endTime);
        }

        /**
         * Verifies that game timer expiration publishes event
         */
        @Test
        @DisplayName("Game timer expiration publishes event")
        void testGameTimerExpirationPublishesEvent() {
            // GIVEN: Game timer with captured runnable
            ArgumentCaptor<Runnable> runnableCaptor = ArgumentCaptor.forClass(Runnable.class);
            adapter.startGameTimer(600);
            verify(taskScheduler).schedule(runnableCaptor.capture(), any(Instant.class));

            // WHEN: Timer expires (runnable executes)
            Runnable timerTask = runnableCaptor.getValue();
            timerTask.run();

            // THEN: GameTimerExpiredEvent is published
            verify(eventPublisher).publish(any(GameTimerExpiredEvent.class));
        }
    }

    @Nested
    @DisplayName("Turn Timer Management")
    class TurnTimerManagement {

        /**
         * UT-TIMER-ADAPTER-07: Starts turn timer correctly
         */
        @Test
        @DisplayName("UT-TIMER-ADAPTER-07: Starts turn timer")
        void testStartTurnTimer() {
            // GIVEN: Player ID
            String playerId = "player123";

            // WHEN: Starting turn timer
            adapter.startTurnTimer(playerId);

            // THEN: Task scheduler is called to schedule timer
            verify(taskScheduler).schedule(any(Runnable.class), any(Instant.class));
        }

        /**
         * UT-TIMER-ADAPTER-08: Stops turn timer correctly
         */
        @Test
        @DisplayName("UT-TIMER-ADAPTER-08: Stops turn timer")
        void testStopTurnTimer() {
            // GIVEN: Started turn timer
            adapter.startTurnTimer("player123");

            // WHEN: Stopping turn timer
            adapter.stopTurnTimer();

            // THEN: Scheduled task is cancelled
            verify(scheduledFuture).cancel(false);
        }

        /**
         * UT-TIMER-ADAPTER-09: Stop turn timer is safe when no timer running
         */
        @Test
        @DisplayName("UT-TIMER-ADAPTER-09: Stopping non-existent turn timer is safe")
        void testStopTurnTimerWhenNotRunning() {
            // GIVEN: No turn timer running

            // WHEN: Stopping turn timer
            assertDoesNotThrow(() -> adapter.stopTurnTimer());

            // THEN: No exception is thrown
        }

        /**
         * UT-TIMER-ADAPTER-10: Starting new turn timer stops existing one
         */
        @Test
        @DisplayName("UT-TIMER-ADAPTER-10: Starting new turn timer stops existing one")
        void testStartTurnTimerStopsExistingTimer() {
            // GIVEN: Already running turn timer
            adapter.startTurnTimer("player1");

            // WHEN: Starting new turn timer
            adapter.startTurnTimer("player2");

            // THEN: Previous timer is cancelled
            verify(scheduledFuture).cancel(false);
        }

        /**
         * UT-TIMER-ADAPTER-11: Returns turn end time when timer is running
         */
        @Test
        @DisplayName("UT-TIMER-ADAPTER-11: Returns turn end time")
        void testGetTurnEndTime() {
            // GIVEN: Started turn timer
            adapter.startTurnTimer("player123");

            // WHEN: Getting turn end time
            String endTime = adapter.getTurnEndTime();

            // THEN: End time is not null
            assertNotNull(endTime);
        }

        /**
         * UT-TIMER-ADAPTER-12: Returns null when turn timer is not running
         */
        @Test
        @DisplayName("UT-TIMER-ADAPTER-12: Returns null when turn timer not running")
        void testGetTurnEndTimeWhenNotRunning() {
            // GIVEN: No turn timer running

            // WHEN: Getting turn end time
            String endTime = adapter.getTurnEndTime();

            // THEN: End time is null
            assertNull(endTime);
        }

        /**
         * Verifies that turn timer expiration publishes event with correct player ID
         */
        @Test
        @DisplayName("Turn timer expiration publishes event with player ID")
        void testTurnTimerExpirationPublishesEvent() {
            // GIVEN: Turn timer with captured runnable
            String playerId = "player123";
            ArgumentCaptor<Runnable> runnableCaptor = ArgumentCaptor.forClass(Runnable.class);
            adapter.startTurnTimer(playerId);
            verify(taskScheduler).schedule(runnableCaptor.capture(), any(Instant.class));

            // WHEN: Timer expires (runnable executes)
            Runnable timerTask = runnableCaptor.getValue();
            timerTask.run();

            // THEN: TurnTimerExpiredEvent is published
            ArgumentCaptor<TurnTimerExpiredEvent> eventCaptor =
                    ArgumentCaptor.forClass(TurnTimerExpiredEvent.class);
            verify(eventPublisher).publish(eventCaptor.capture());

            TurnTimerExpiredEvent event = eventCaptor.getValue();
            assertEquals(playerId, event.getPlayerId());
        }
    }

    @Nested
    @DisplayName("Configuration")
    class Configuration {

        /**
         * Returns configured turn timeout seconds
         */
        @Test
        @DisplayName("Returns configured turn timeout")
        void testGetTotalTurnTimeSeconds() {
            // WHEN: Getting turn timeout
            Integer timeout = adapter.getTotalTurnTimeSeconds();

            // THEN: Returns configured value
            assertEquals(turnTimeoutSeconds, timeout);
        }
    }

    @Nested
    @DisplayName("Edge Cases")
    class EdgeCases {

        /**
         * Verifies game and turn timers are independent
         */
        @Test
        @DisplayName("Game and turn timers are independent")
        void testGameAndTurnTimersAreIndependent() {
            // GIVEN: Both timers running
            adapter.startGameTimer(600);
            adapter.startTurnTimer("player123");

            // WHEN: Stopping game timer
            adapter.stopGameTimer();

            // THEN: Turn timer end time is still available
            assertNotNull(adapter.getTurnEndTime());
        }

        /**
         * Verifies stopping game timer doesn't affect turn timer
         */
        @Test
        @DisplayName("Stopping game timer doesn't affect turn timer")
        void testStopGameTimerDoesNotAffectTurnTimer() {
            // GIVEN: Both timers running
            adapter.startGameTimer(600);
            adapter.startTurnTimer("player123");

            // WHEN: Stopping game timer
            adapter.stopGameTimer();

            // THEN: Turn end time is still available
            assertNotNull(adapter.getTurnEndTime());
            assertNull(adapter.getGameEndTime());
        }

        /**
         * Verifies stopping turn timer doesn't affect game timer
         */
        @Test
        @DisplayName("Stopping turn timer doesn't affect game timer")
        void testStopTurnTimerDoesNotAffectGameTimer() {
            // GIVEN: Both timers running
            adapter.startGameTimer(600);
            adapter.startTurnTimer("player123");

            // WHEN: Stopping turn timer
            adapter.stopTurnTimer();

            // THEN: Game end time is still available
            assertNotNull(adapter.getGameEndTime());
            assertNull(adapter.getTurnEndTime());
        }
    }
}
