package io.github.barathkishan.eventbus.common;

/**
 * Interface for monitoring EventBus activities.
 */
public interface EventBusMetrics {

    /**
     * Called when an event is published.
     *
     * @param event the event being published (never null)
     */
    default void onPublish(Object event) {
        // No-op by default
    }

    /**
     * Called before a listener starts processing an event.
     *
     * @param event    the event (never null)
     * @param listener the listener (never null)
     */
    default void onProcessStart(Object event, EventListener<?> listener) {
        // No-op by default
    }

    /**
     * Called after a listener finishes processing an event (successfully or with exception).
     *
     * @param event    the event (never null)
     * @param listener the listener (never null)
     */
    default void onProcessFinish(Object event, EventListener<?> listener) {
        // No-op by default
    }

    /**
     * Called when a listener throws an exception.
     *
     * @param event     the event (never null)
     * @param listener  the listener (never null)
     * @param throwable the exception (never null)
     */
    default void onError(Object event, EventListener<?> listener, Throwable throwable) {
        // No-op by default
    }
}

