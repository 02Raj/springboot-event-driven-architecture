package com.eda.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * ============================================================
 * ⚙️ ASYNC CONFIG — Configure the thread pool
 * ============================================================
 *
 * INTERVIEW POINT 💡:
 * Q: "Why do we not use the default thread pool?"
 * A: The default pool is too small for production.
 *    With a custom pool:
 *    → We can control the thread count
 *    → Thread names make debugging easier
 *    → We can set the queue capacity (for backpressure)
 *    → We can customize exception handling
 * ============================================================
 */
@Configuration
@Slf4j
public class AsyncConfig implements AsyncConfigurer {

    @Override
    public Executor getAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);          // Always alive threads
        executor.setMaxPoolSize(10);          // Max threads in peak load
        executor.setQueueCapacity(100);       // Pending tasks queue
        executor.setThreadNamePrefix("eda-event-"); // Will be shown in logs
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }

    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        // Catch async exceptions — otherwise they fail silently!
        return (ex, method, params) ->
            log.error("❌ Async exception in method: {} | Error: {}",
                    method.getName(), ex.getMessage(), ex);
    }
}
