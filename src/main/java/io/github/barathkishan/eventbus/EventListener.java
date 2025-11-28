package io.github.barathkishan.eventbus;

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
     * @param event the event instance
     */
    void onEvent(E event);
}
