package mci.dibse.crazylabyrinth.gameserver.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Configuration for asynchronous task execution.
 * <p>
 * Configures a thread pool for @Async methods, particularly for AI decision making.
 * This prevents AI calculations from blocking game threads.
 * </p>
 * <p>
 * Addresses Issue #3.4: AI Service Integration Issues - Async Execution
 * </p>
 */
@Configuration
@EnableAsync
public class AsyncConfiguration implements AsyncConfigurer {

    /**
     * Configures the executor for asynchronous task execution.
     * <p>
     * Thread pool configuration:
     * - Core pool size: 2 (minimum threads always alive)
     * - Max pool size: 4 (maximum concurrent AI calculations)
     * - Queue capacity: 10 (pending AI requests)
     * - Thread name prefix: "AI-Executor-" for easy identification in logs
     * </p>
     * @return configured executor
     */
    @Override
    public Executor getAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(10);
        executor.setThreadNamePrefix("AI-Executor-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }
}

