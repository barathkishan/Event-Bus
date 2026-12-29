package io.github.barathkishan.eventbus;

import java.util.concurrent.ExecutorService;

import io.github.barathkishan.eventbus.common.EventBusExceptionHandler;
import io.github.barathkishan.eventbus.common.EventBusMetrics;

/**
 * Builder for creating EventBus instances.
 * 
 * <p>This is a facade that delegates to {@link io.github.barathkishan.eventbus.core.EventBusBuilder}.
 * Accepts backward-compatible types from root package and converts them to common types.
 */
public final class EventBusBuilder extends io.github.barathkishan.eventbus.core.EventBusBuilder {

    private final io.github.barathkishan.eventbus.core.EventBusBuilder delegate;

    /**
     * Package-private constructor. Use {@link EventBus#builder()} to create instances.
     */
    EventBusBuilder() {
        this.delegate = new io.github.barathkishan.eventbus.core.EventBusBuilder();
    }

    /**
     * Sets the ExecutorService to be used for event dispatch.
     * If not set, a default cached thread pool will be used.
     *
     * @param executor the ExecutorService
     * @return this builder
     */
    public EventBusBuilder executor(ExecutorService executor) {
        delegate.executor(executor);
        return this;
    }

    /**
     * Sets the exception handler for listener exceptions.
     * If not set, a default handler that logs errors will be used.
     *
     * @param exceptionHandler the exception handler (accepts compat type)
     * @return this builder
     */
    public EventBusBuilder exceptionHandler(EventBusExceptionHandler exceptionHandler) {
        // Convert compat type to common type
        delegate.exceptionHandler((io.github.barathkishan.eventbus.common.EventBusExceptionHandler) exceptionHandler);
        return this;
    }

    /**
     * Sets the metrics implementation.
     * If not set, a no-op implementation will be used.
     *
     * @param metrics the metrics implementation (accepts compat type)
     * @return this builder
     */
    public EventBusBuilder metrics(EventBusMetrics metrics) {
        // Convert compat type to common type
        delegate.metrics((io.github.barathkishan.eventbus.common.EventBusMetrics) metrics);
        return this;
    }

    /**
     * Builds the EventBus instance.
     *
     * @return a new EventBus (facade instance)
     */
    public EventBus build() {
        io.github.barathkishan.eventbus.core.EventBus coreBus = delegate.build();
        return io.github.barathkishan.eventbus.core.EventBus.createFacade(coreBus);
    }
}
