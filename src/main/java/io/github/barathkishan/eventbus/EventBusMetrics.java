package io.github.barathkishan.eventbus;

/**
 * Interface for monitoring EventBus activities.
 */
public interface EventBusMetrics {

    /**
     * Called when an event is published.
     *
     * @param event the event being published
     */
    default void onPublish(Object event) {
    }

    /**
     * Called before a listener starts processing an event.
     *
     * @param event    the event
     * @param listener the listener
     */
    default void onProcessStart(Object event, EventListener<?> listener) {
    }

    /**
     * Called after a listener finishes processing an event (successfully or with
     * exception).
     *
     * @param event    the event
     * @param listener the listener
     */
    default void onProcessFinish(Object event, EventListener<?> listener) {
    }

    /**
     * Called when a listener throws an exception.
     *
     * @param event     the event
     * @param listener  the listener
     * @param throwable the exception
     */
    default void onError(Object event, EventListener<?> listener, Throwable throwable) {
    }
}
