package mci.dibse.crazylabyrinth.gameserver.application.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.function.Supplier;

/**
 * Service providing game-level locking to prevent race conditions across use cases.
 * <p>
 * All game-modifying use cases should wrap their execution logic with {@code executeWithLock}.
 * </p>
 */
@Service
public class GameLockService {

    private static final Logger log = LoggerFactory.getLogger(GameLockService.class);

    /**
     * Global lock for all game operations.
     * Ensures sequential execution of use cases to prevent race conditions.
     */
    private final Object gameLock = new Object();

    /**
     * Executes an action with game-level locking for operations that return a value.
     * <p>
     * Logs the thread executing the action for debugging race conditions.
     * </p>
     * @param action the action to execute
     * @param <T> the return type
     * @return the result of the action
     */
    public <T> T executeWithLock(Supplier<T> action) {
        String threadName = Thread.currentThread().getName();
        log.trace("Acquiring game lock: thread={}", threadName);

        synchronized (gameLock) {
            log.trace("Game lock acquired: thread={}", threadName);
            try {
                return action.get();
            } finally {
                log.trace("Game lock released: thread={}", threadName);
            }
        }
    }

    /**
     * Executes an action with game-level locking for operations that don't return a value.
     * <p>
     * Logs the thread executing the action for debugging race conditions.
     * </p>
     * @param action the action to execute
     */
    public void executeWithLock(Runnable action) {
        String threadName = Thread.currentThread().getName();
        log.trace("Acquiring game lock: thread={}", threadName);

        synchronized (gameLock) {
            log.trace("Game lock acquired: thread={}", threadName);
            try {
                action.run();
            } finally {
                log.trace("Game lock released: thread={}", threadName);
            }
        }
    }
}
