package io.github.barathkishan.eventbus.core;

import io.github.barathkishan.eventbus.common.EventBusExceptionHandler;
import io.github.barathkishan.eventbus.common.EventBusMetrics;
import io.github.barathkishan.eventbus.common.EventListener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Builder for creating EventBus instances.
 * 
 * <p>This builder provides a fluent API for configuring an EventBus:
 * <pre>{@code
 * EventBus eventBus = EventBus.builder()
 *     .executor(Executors.newFixedThreadPool(4))
 *     .exceptionHandler((exception, context) -> {
 *         // Custom exception handling
 *     })
 *     .metrics(new CustomMetrics())
 *     .build();
 * }</pre>
 */
public final class EventBusBuilder {

    private static final Logger logger = LoggerFactory.getLogger(EventBusBuilder.class);

    private ExecutorService executor;
    private EventBusExceptionHandler exceptionHandler;
    private EventBusMetrics metrics;

    /**
     * Public constructor. Use {@link EventBus#builder()} to create instances.
     */
    public EventBusBuilder() {
    }

    /**
     * Sets the ExecutorService to be used for event dispatch.
     * If not set, a default cached thread pool will be used.
     *
     * @param executor the ExecutorService (must not be null)
     * @return this builder
     * @throws IllegalArgumentException if executor is null
     */
    public EventBusBuilder executor(ExecutorService executor) {
        this.executor = Objects.requireNonNull(executor, "ExecutorService cannot be null");
        return this;
    }

    /**
     * Sets the exception handler for listener exceptions.
     * If not set, a default handler that logs errors will be used.
     *
     * @param exceptionHandler the exception handler (must not be null)
     * @return this builder
     * @throws IllegalArgumentException if exceptionHandler is null
     */
    public EventBusBuilder exceptionHandler(EventBusExceptionHandler exceptionHandler) {
        this.exceptionHandler = Objects.requireNonNull(exceptionHandler, "ExceptionHandler cannot be null");
        return this;
    }

    /**
     * Sets the metrics implementation.
     * If not set, a no-op implementation will be used.
     *
     * @param metrics the metrics implementation (must not be null)
     * @return this builder
     * @throws IllegalArgumentException if metrics is null
     */
    public EventBusBuilder metrics(EventBusMetrics metrics) {
        this.metrics = Objects.requireNonNull(metrics, "Metrics cannot be null");
        return this;
    }

    /**
     * Builds the EventBus instance.
     * 
     * <p>If any optional components are not set, defaults will be used:
     * <ul>
     *   <li>ExecutorService: CachedThreadPool</li>
     *   <li>ExceptionHandler: Logging handler</li>
     *   <li>Metrics: No-op implementation</li>
     * </ul>
     *
     * @return a new EventBus instance (never null)
     */
    public EventBus build() {
        if (executor == null) {
            executor = Executors.newCachedThreadPool();
            logger.debug("Using default cached thread pool executor");
        }
        if (exceptionHandler == null) {
            exceptionHandler = (exception, context) -> logger.error(
                    "Error handling event {} in listener {}",
                    context.event().getClass().getSimpleName(),
                    context.listener().getClass().getName(),
                    exception);
            logger.debug("Using default logging exception handler");
        }
        if (metrics == null) {
            metrics = new EventBusMetrics() {
                // No-op implementation
            };
            logger.debug("Using no-op metrics implementation");
        }
        return new EventBus(executor, exceptionHandler, metrics);
    }
}

