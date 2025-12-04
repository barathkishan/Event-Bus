package io.github.barathkishan.eventbus.core;

import io.github.barathkishan.eventbus.common.EventBusExceptionHandler;
import io.github.barathkishan.eventbus.common.EventBusMetrics;
import io.github.barathkishan.eventbus.common.EventListener;
import io.github.barathkishan.eventbus.common.Priority;
import io.github.barathkishan.eventbus.internal.ListenerWrapper;
import io.github.barathkishan.eventbus.publisher.Publisher;
import io.github.barathkishan.eventbus.subscriber.Subscriber;
import io.github.barathkishan.eventbus.subscriber.Subscription;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;

/**
 * A lightweight, asynchronous, in-memory event bus.
 * 
 * <p>This class implements both {@link Publisher} and {@link Subscriber} interfaces,
 * providing a complete event bus implementation. It supports:
 * <ul>
 *   <li>Asynchronous and synchronous event publishing</li>
 *   <li>Type-safe event subscriptions</li>
 *   <li>Event filtering with predicates</li>
 *   <li>Listener priority ordering</li>
 *   <li>Configurable exception handling</li>
 *   <li>Metrics hooks</li>
 * </ul>
 * 
 * <p><b>Thread Safety:</b> This class is thread-safe and can be used concurrently
 * by multiple threads.
 * 
 * <p><b>Example Usage:</b>
 * <pre>{@code
 * EventBus eventBus = EventBus.builder().build();
 * 
 * // Subscribe
 * Subscription sub = eventBus.subscribe(UserCreatedEvent.class, event -> {
 *     System.out.println("User created: " + event.username());
 * });
 * 
 * // Publish
 * eventBus.publish(new UserCreatedEvent("alice"));
 * 
 * // Cleanup
 * sub.close();
 * eventBus.shutdown();
 * }</pre>
 */
public class EventBus implements Publisher, Subscriber {

    private static final Logger logger = LoggerFactory.getLogger(EventBus.class);
    private static final Duration DEFAULT_SYNC_TIMEOUT = Duration.ofSeconds(30);

    private final Map<Class<?>, List<ListenerWrapper<?>>> registry = new ConcurrentHashMap<>();
    final ExecutorService executor;
    final EventBusExceptionHandler exceptionHandler;
    final EventBusMetrics metrics;
    private final AtomicBoolean shutdown = new AtomicBoolean(false);

    /**
     * Protected constructor. Use {@link #builder()} to create instances.
     */
    protected EventBus(ExecutorService executor, EventBusExceptionHandler exceptionHandler, EventBusMetrics metrics) {
        this.executor = Objects.requireNonNull(executor, "ExecutorService cannot be null");
        this.exceptionHandler = Objects.requireNonNull(exceptionHandler, "ExceptionHandler cannot be null");
        this.metrics = Objects.requireNonNull(metrics, "Metrics cannot be null");
    }

    /**
     * Creates a new builder for EventBus.
     *
     * @return a new EventBusBuilder (never null)
     */
    public static EventBusBuilder builder() {
        return new EventBusBuilder();
    }

    /**
     * Creates an EventBus wrapper for facade compatibility.
     * Public factory method for creating facade instances.
     */
    public static io.github.barathkishan.eventbus.EventBus createFacade(EventBus coreBus) {
        return new io.github.barathkishan.eventbus.EventBus(coreBus.executor, coreBus.exceptionHandler, coreBus.metrics);
    }

    // ========== Subscriber Interface Implementation ==========

    @Override
    public <E> Subscription subscribe(Class<E> eventType, EventListener<E> listener) {
        return subscribe(eventType, listener, Priority.NORMAL);
    }

    @Override
    public <E> Subscription subscribe(Class<E> eventType, EventListener<E> listener, Priority priority) {
        return subscribe(eventType, null, listener, priority);
    }

    @Override
    public <E> Subscription subscribe(Class<E> eventType, Predicate<E> filter, EventListener<E> listener) {
        return subscribe(eventType, filter, listener, Priority.NORMAL);
    }

    @Override
    public <E> Subscription subscribe(Class<E> eventType, Predicate<E> filter, EventListener<E> listener, Priority priority) {
        validateNotShutdown();
        Objects.requireNonNull(eventType, "Event type cannot be null");
        Objects.requireNonNull(listener, "Listener cannot be null");
        
        if (priority == null) {
            priority = Priority.NORMAL;
        }

        List<ListenerWrapper<?>> listeners = registry.computeIfAbsent(eventType, k -> new CopyOnWriteArrayList<>());
        ListenerWrapper<E> wrapper = new ListenerWrapper<>(listener, priority, filter);
        listeners.add(wrapper);
        
        // Sort listeners by priority (higher priority first)
        listeners.sort(Comparator.comparing((ListenerWrapper<?> w) -> w.getPriority().getValue()).reversed());
        
        logger.debug("Subscribed listener for event type: {}", eventType.getSimpleName());
        
        return new SubscriptionImpl(wrapper, listeners);
    }

    // ========== Publisher Interface Implementation ==========

    @Override
    public void publish(Object event) {
        publishAsync(event);
    }

    @Override
    public void publishAsync(Object event) {
        validateNotShutdown();
        if (event == null) {
            logger.warn("Attempted to publish null event, ignoring");
            return;
        }

        metrics.onPublish(event);

        Class<?> eventType = event.getClass();
        List<ListenerWrapper<?>> listeners = registry.get(eventType);

        if (listeners != null && !listeners.isEmpty()) {
            int dispatchedCount = 0;
            for (ListenerWrapper<?> wrapper : listeners) {
                if (shouldDispatch(wrapper, event)) {
                    try {
                        executor.execute(() -> dispatch(event, wrapper));
                        dispatchedCount++;
                    } catch (RejectedExecutionException e) {
                        logger.error("Failed to schedule event dispatch for {}: executor rejected task", 
                                eventType.getSimpleName(), e);
                        throw e;
                    }
                }
            }
            logger.debug("Dispatched event {} to {} listeners", eventType.getSimpleName(), dispatchedCount);
        } else {
            logger.debug("No listeners registered for event type: {}", eventType.getSimpleName());
        }
    }

    @Override
    public void publishSync(Object event) throws InterruptedException, TimeoutException {
        publishSync(event, DEFAULT_SYNC_TIMEOUT);
    }

    @Override
    public void publishSync(Object event, Duration timeout) throws InterruptedException, TimeoutException {
        validateNotShutdown();
        if (event == null) {
            logger.warn("Attempted to publish null event synchronously, ignoring");
            return;
        }
        Objects.requireNonNull(timeout, "Timeout cannot be null");
        if (timeout.isNegative() || timeout.isZero()) {
            throw new IllegalArgumentException("Timeout must be positive, got: " + timeout);
        }

        metrics.onPublish(event);

        Class<?> eventType = event.getClass();
        List<ListenerWrapper<?>> listeners = registry.get(eventType);

        if (listeners == null || listeners.isEmpty()) {
            logger.debug("No listeners registered for event type: {}", eventType.getSimpleName());
            return;
        }

        // Filter listeners that match the event
        List<ListenerWrapper<?>> matchingListeners = new ArrayList<>();
        for (ListenerWrapper<?> wrapper : listeners) {
            if (shouldDispatch(wrapper, event)) {
                matchingListeners.add(wrapper);
            }
        }

        if (matchingListeners.isEmpty()) {
            logger.debug("No matching listeners for event type: {}", eventType.getSimpleName());
            return;
        }

        // Use CountDownLatch to wait for all listeners to complete
        CountDownLatch latch = new CountDownLatch(matchingListeners.size());
        List<Throwable> exceptions = new ArrayList<>();

        for (ListenerWrapper<?> wrapper : matchingListeners) {
            executor.execute(() -> {
                try {
                    dispatch(event, wrapper);
                } catch (Throwable t) {
                    synchronized (exceptions) {
                        exceptions.add(t);
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        boolean completed = latch.await(timeout.toMillis(), TimeUnit.MILLISECONDS);
        if (!completed) {
            throw new TimeoutException("Synchronous publish timed out after " + timeout + 
                    " for event type: " + eventType.getSimpleName());
        }

        // If any exceptions occurred, throw the first one wrapped
        if (!exceptions.isEmpty()) {
            Throwable firstException = exceptions.get(0);
            if (firstException instanceof RuntimeException) {
                throw (RuntimeException) firstException;
            } else if (firstException instanceof Error) {
                throw (Error) firstException;
            } else {
                throw new RuntimeException("Exception in synchronous publish for event: " + 
                        eventType.getSimpleName(), firstException);
            }
        }
        
        logger.debug("Synchronously published event {} to {} listeners", 
                eventType.getSimpleName(), matchingListeners.size());
    }

    // ========== Private Helper Methods ==========

    private void validateNotShutdown() {
        if (shutdown.get()) {
            throw new IllegalStateException("EventBus is shut down");
        }
    }

    @SuppressWarnings("unchecked")
    private boolean shouldDispatch(ListenerWrapper<?> wrapper, Object event) {
        try {
            return ((ListenerWrapper<Object>) wrapper).matches(event);
        } catch (ClassCastException e) {
            logger.warn("Type mismatch in filter evaluation for event: {}", event.getClass().getSimpleName(), e);
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    private void dispatch(Object event, ListenerWrapper<?> wrapper) {
        EventListener<?> listener = wrapper.getListener();
        metrics.onProcessStart(event, listener);
        try {
            ((EventListener<Object>) listener).onEvent(event);
        } catch (Throwable t) {
            metrics.onError(event, listener, t);
            try {
                exceptionHandler.handleException(t, new EventBusExceptionHandler.Context(event, listener));
            } catch (Throwable handlerError) {
                logger.error("Exception handler threw an exception while handling: {}", 
                        t.getClass().getSimpleName(), handlerError);
            }
        } finally {
            metrics.onProcessFinish(event, listener);
        }
    }

    // ========== Lifecycle Methods ==========

    /**
     * Shuts down the EventBus.
     * This will shut down the underlying ExecutorService.
     * After shutdown, no new subscriptions or publications are allowed.
     */
    public void shutdown() {
        if (shutdown.compareAndSet(false, true)) {
            logger.info("Shutting down EventBus");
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

    // ========== Internal Subscription Implementation ==========

    private final class SubscriptionImpl implements Subscription {
        private final ListenerWrapper<?> wrapper;
        private final List<ListenerWrapper<?>> listeners;
        private final AtomicBoolean closed = new AtomicBoolean(false);

        SubscriptionImpl(ListenerWrapper<?> wrapper, List<ListenerWrapper<?>> listeners) {
            this.wrapper = wrapper;
            this.listeners = listeners;
        }

        @Override
        public void close() {
            if (closed.compareAndSet(false, true)) {
                validateNotShutdown();
                listeners.remove(wrapper);
                logger.debug("Unsubscribed listener");
            }
        }
    }
}

