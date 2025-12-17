package mci.dibse.crazylabyrinth.gameserver.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

/**
 * Configuration for Spring task scheduling and asynchronous task execution.
 * <p>
 * Enables scheduling and configures a TaskScheduler with a thread pool for executing
 * scheduled tasks such as game timers and turn timeouts.
 * </p>
 */
@Configuration
@EnableScheduling
public class SchedulingConfig {

    /**
     * Creates and configures the TaskScheduler bean for executing scheduled tasks.
     * <p>
     * Configures a thread pool with 5 threads, custom thread naming for debugging,
     * and cleanup of cancelled tasks.
     * </p>
     * @return a configured TaskScheduler bean
     */
    @Bean
    public TaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(5);
        scheduler.setThreadNamePrefix("game-scheduler-");
        scheduler.setRemoveOnCancelPolicy(true);
        scheduler.initialize();
        return scheduler;
    }
}