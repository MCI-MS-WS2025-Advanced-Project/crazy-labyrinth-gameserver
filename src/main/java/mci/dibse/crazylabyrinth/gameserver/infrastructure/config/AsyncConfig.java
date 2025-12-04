package mci.dibse.crazylabyrinth.gameserver.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Configuration for asynchronous task execution using Spring @Async.
 * <p>
 * Enables asynchronous processing and configures a dedicated thread pool for @Async methods.
 * Primarily used for AI decision-making to prevent blocking of game threads.
 * </p>
 */
@Configuration
@EnableAsync
public class AsyncConfig implements AsyncConfigurer {

    /**
     * Configures the executor for asynchronous task execution.
     * <p>
     * Thread pool configuration:
     * - Core pool size: 2 (minimum threads always alive)
     * - Max pool size: 4 (maximum concurrent async tasks)
     * - Queue capacity: 10 (pending async requests)
     * - Thread name prefix: "AI-Executor-" for identification in logs
     * - Graceful shutdown: waits up to 30 seconds for tasks to complete
     * </p>
     * @return a configured Executor for asynchronous task execution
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

