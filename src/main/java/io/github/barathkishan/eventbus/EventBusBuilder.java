package io.github.barathkishan.eventbus;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Builder for creating EventBus instances.
 */
public class EventBusBuilder {

    private static final Logger logger = LoggerFactory.getLogger(EventBusBuilder.class);

    private ExecutorService executor;
    private EventBusExceptionHandler exceptionHandler;
    private EventBusMetrics metrics;

    EventBusBuilder() {
    }

    /**
     * Sets the ExecutorService to be used for event dispatch.
     * If not set, a default cached thread pool will be used.
     *
     * @param executor the ExecutorService
     * @return this builder
     */
    public EventBusBuilder executor(ExecutorService executor) {
        this.executor = executor;
        return this;
    }

    /**
     * Sets the exception handler for listener exceptions.
     * If not set, a default handler that logs errors will be used.
     *
     * @param exceptionHandler the exception handler
     * @return this builder
     */
    public EventBusBuilder exceptionHandler(EventBusExceptionHandler exceptionHandler) {
        this.exceptionHandler = exceptionHandler;
        return this;
    }

    /**
     * Sets the metrics implementation.
     * If not set, a no-op implementation will be used.
     *
     * @param metrics the metrics implementation
     * @return this builder
     */
    public EventBusBuilder metrics(EventBusMetrics metrics) {
        this.metrics = metrics;
        return this;
    }

    /**
     * Builds the EventBus instance.
     *
     * @return a new EventBus
     */
    public EventBus build() {
        if (executor == null) {
            executor = Executors.newCachedThreadPool();
        }
        if (exceptionHandler == null) {
            exceptionHandler = (exception, context) -> logger.error("Error handling event {} in listener {}",
                    context.event().getClass().getSimpleName(),
                    context.listener().getClass().getName(),
                    exception);
        }
        if (metrics == null) {
            metrics = new EventBusMetrics() {
            };
        }
        return new EventBus(executor, exceptionHandler, metrics);
    }
}
