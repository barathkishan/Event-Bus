package io.github.barathkishan.eventbus.subscriber;

import io.github.barathkishan.eventbus.common.EventListener;
import io.github.barathkishan.eventbus.common.Priority;

import java.util.function.Predicate;

/**
 * Interface for subscribing to events.
 * This interface separates subscription concerns from the main EventBus.
 */
public interface Subscriber {

    /**
     * Subscribes a listener to a specific event type.
     *
     * @param eventType the class of the event type to subscribe to (must not be null)
     * @param listener  the callback function that will be invoked when events are published (must not be null)
     * @param <E>       the event type
     * @return a Subscription handle that can be used to unsubscribe later (never null)
     * @throws IllegalStateException if the EventBus is shut down
     * @throws IllegalArgumentException if eventType or listener is null
     */
    <E> Subscription subscribe(Class<E> eventType, EventListener<E> listener);

    /**
     * Subscribes a listener to a specific event type with a priority.
     *
     * @param eventType the class of the event type to subscribe to (must not be null)
     * @param listener  the callback function that will be invoked when events are published (must not be null)
     * @param priority  the priority of this listener (must not be null)
     * @param <E>       the event type
     * @return a Subscription handle that can be used to unsubscribe later (never null)
     * @throws IllegalStateException if the EventBus is shut down
     * @throws IllegalArgumentException if eventType, listener, or priority is null
     */
    <E> Subscription subscribe(Class<E> eventType, EventListener<E> listener, Priority priority);

    /**
     * Subscribes a listener to a specific event type with a filter predicate.
     * The listener will only be invoked for events that match the filter.
     *
     * @param eventType the class of the event type to subscribe to (must not be null)
     * @param filter    the predicate to filter events (null means accept all)
     * @param listener  the callback function that will be invoked when events are published (must not be null)
     * @param <E>       the event type
     * @return a Subscription handle that can be used to unsubscribe later (never null)
     * @throws IllegalStateException if the EventBus is shut down
     * @throws IllegalArgumentException if eventType or listener is null
     */
    <E> Subscription subscribe(Class<E> eventType, Predicate<E> filter, EventListener<E> listener);

    /**
     * Subscribes a listener to a specific event type with a filter predicate and priority.
     * The listener will only be invoked for events that match the filter.
     *
     * @param eventType the class of the event type to subscribe to (must not be null)
     * @param filter    the predicate to filter events (null means accept all)
     * @param listener  the callback function that will be invoked when events are published (must not be null)
     * @param priority  the priority of this listener (must not be null)
     * @param <E>       the event type
     * @return a Subscription handle that can be used to unsubscribe later (never null)
     * @throws IllegalStateException if the EventBus is shut down
     * @throws IllegalArgumentException if eventType, listener, or priority is null
     */
    <E> Subscription subscribe(Class<E> eventType, Predicate<E> filter, EventListener<E> listener, Priority priority);
}

