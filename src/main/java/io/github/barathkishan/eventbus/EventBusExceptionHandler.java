package io.github.barathkishan.eventbus;

/**
 * Interface for handling exceptions thrown by listeners.
 */
public interface EventBusExceptionHandler {

    /**
     * Invoked when a listener throws an exception.
     *
     * @param exception the exception thrown by the listener
     * @param context   contextual information about the event and listener
     */
    void handleException(Throwable exception, Context context);

    /**
     * Context for the exception.
     */
    record Context(Object event, EventListener<?> listener) {
    }
}
