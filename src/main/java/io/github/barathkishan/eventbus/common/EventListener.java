package io.github.barathkishan.eventbus.common;

/**
 * A functional interface for handling events.
 *
 * @param <E> the type of event to handle
 */
@FunctionalInterface
public interface EventListener<E> {

    /**
     * Invoked when an event is published.
     *
     * @param event the event instance (never null)
     * @throws RuntimeException if event processing fails
     */
    void onEvent(E event);
}

