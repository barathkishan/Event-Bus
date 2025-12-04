package io.github.barathkishan.eventbus;

import java.util.concurrent.ExecutorService;
import java.util.function.Predicate;

import io.github.barathkishan.eventbus.common.EventBusExceptionHandler;
import io.github.barathkishan.eventbus.common.EventBusMetrics;
import io.github.barathkishan.eventbus.common.EventListener;
import io.github.barathkishan.eventbus.core.EventBusBuilder;

/**
 * Main entry point for the EventBus API.
 * 
 * <p>This class provides a convenient facade to the EventBus functionality.
 * It delegates to {@link io.github.barathkishan.eventbus.core.EventBus} internally.
 * 
 * <p><b>Example Usage:</b>
 * <pre>{@code
 * EventBus eventBus = EventBus.builder().build();
 * eventBus.subscribe(MyEvent.class, event -> handle(event));
 * eventBus.publish(new MyEvent());
 * }</pre>
 * 
 * <p>For advanced usage, you can also use:
 * <ul>
 *   <li>{@link io.github.barathkishan.eventbus.core.EventBus} - Core implementation</li>
 *   <li>{@link io.github.barathkishan.eventbus.publisher.Publisher} - Publishing interface</li>
 *   <li>{@link io.github.barathkishan.eventbus.subscriber.Subscriber} - Subscription interface</li>
 * </ul>
 */
public final class EventBus extends io.github.barathkishan.eventbus.core.EventBus {

    /**
     * Creates a new builder for EventBus.
     *
     * @return a new EventBusBuilder (never null)
     */
    public static EventBusBuilder builder() {
        return new EventBusBuilder();
    }

    /**
     * Public constructor. Use {@link #builder()} or {@link io.github.barathkishan.eventbus.core.EventBus#createFacade(io.github.barathkishan.eventbus.core.EventBus)} to create instances.
     */
    public EventBus(ExecutorService executor, EventBusExceptionHandler exceptionHandler, EventBusMetrics metrics) {
        // Convert compat types to common types
        super(executor, 
              (io.github.barathkishan.eventbus.common.EventBusExceptionHandler) exceptionHandler,
              (io.github.barathkishan.eventbus.common.EventBusMetrics) metrics);
    }
    
    // Override subscribe methods to return root package Subscription for backward compatibility
    @Override
    public <E> Subscription subscribe(Class<E> eventType, EventListener<E> listener) {
        return (Subscription) super.subscribe(eventType, listener);
    }
    
    @Override
    public <E> Subscription subscribe(Class<E> eventType, EventListener<E> listener, io.github.barathkishan.eventbus.common.Priority priority) {
        return (Subscription) super.subscribe(eventType, listener, priority);
    }
    
    @Override
    public <E> Subscription subscribe(Class<E> eventType, Predicate<E> filter, EventListener<E> listener) {
        return (Subscription) super.subscribe(eventType, filter, listener);
    }
    
    @Override
    public <E> Subscription subscribe(Class<E> eventType, Predicate<E> filter, EventListener<E> listener, io.github.barathkishan.eventbus.common.Priority priority) {
        return (Subscription) super.subscribe(eventType, filter, listener, priority);
    }
    
    // Overloads for backward compatibility with root package Priority enum
    public <E> Subscription subscribe(Class<E> eventType, EventListener<E> listener, Priority priority) {
        return (Subscription) super.subscribe(eventType, listener, priority.toCommon());
    }
    
    public <E> Subscription subscribe(Class<E> eventType, Predicate<E> filter, EventListener<E> listener, Priority priority) {
        return (Subscription) super.subscribe(eventType, filter, listener, priority.toCommon());
    }
}
