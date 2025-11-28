package io.github.barathkishan.eventbus;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * A lightweight, asynchronous, in-memory event bus.
 */
public class EventBus {

    private static final Logger logger = LoggerFactory.getLogger(EventBus.class);

    private final Map<Class<?>, List<EventListener<?>>> registry = new ConcurrentHashMap<>();
    private final ExecutorService executor;
    private final EventBusExceptionHandler exceptionHandler;
    private final EventBusMetrics metrics;
    private final AtomicBoolean shutdown = new AtomicBoolean(false);

    EventBus(ExecutorService executor, EventBusExceptionHandler exceptionHandler, EventBusMetrics metrics) {
        this.executor = executor;
        this.exceptionHandler = exceptionHandler;
        this.metrics = metrics;
    }

    /**
     * Creates a new builder for EventBus.
     *
     * @return a new EventBusBuilder
     */
    public static EventBusBuilder builder() {
        return new EventBusBuilder();
    }

    /**
     * Subscribes a listener to a specific event type.
     *
     * @param eventType the class of the event to subscribe to
     * @param listener  the listener to invoke
     * @param <E>       the event type
     * @return a Subscription handle that can be used to unsubscribe
     */
    public <E> Subscription subscribe(Class<E> eventType, EventListener<E> listener) {
        if (shutdown.get()) {
            throw new IllegalStateException("EventBus is shut down");
        }
        List<EventListener<?>> listeners = registry.computeIfAbsent(eventType, k -> new CopyOnWriteArrayList<>());
        listeners.add(listener);
        return () -> listeners.remove(listener);
    }

    /**
     * Publishes an event asynchronously to all subscribed listeners.
     *
     * @param event the event to publish
     * @throws IllegalStateException      if the bus is shut down (and rejection
     *                                    policy is to throw)
     * @throws RejectedExecutionException if the executor rejects the task
     */
    public void publish(Object event) {
        if (shutdown.get()) {
            throw new IllegalStateException("EventBus is shut down");
        }
        if (event == null) {
            return;
        }

        metrics.onPublish(event);

        Class<?> eventType = event.getClass();
        List<EventListener<?>> listeners = registry.get(eventType);

        if (listeners != null && !listeners.isEmpty()) {
            for (EventListener<?> listener : listeners) {
                try {
                    executor.execute(() -> dispatch(event, listener));
                } catch (RejectedExecutionException e) {
                    logger.error("Failed to schedule event dispatch for {}", eventType.getSimpleName(), e);
                    throw e;
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void dispatch(Object event, EventListener<?> listener) {
        metrics.onProcessStart(event, listener);
        try {
            ((EventListener<Object>) listener).onEvent(event);
        } catch (Throwable t) {
            metrics.onError(event, listener, t);
            try {
                exceptionHandler.handleException(t, new EventBusExceptionHandler.Context(event, listener));
            } catch (Throwable handlerError) {
                logger.error("Exception handler threw an exception", handlerError);
            }
        } finally {
            metrics.onProcessFinish(event, listener);
        }
    }

    /**
     * Shuts down the EventBus.
     * This will shut down the underlying ExecutorService.
     */
    public void shutdown() {
        if (shutdown.compareAndSet(false, true)) {
            executor.shutdown();
        }
    }

    /**
     * Checks if the EventBus has been shut down.
     *
     * @return true if shut down, false otherwise
     */
    public boolean isShutdown() {
        return shutdown.get();
    }
}
