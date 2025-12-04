package io.github.barathkishan.eventbus.common;

/**
 * Interface for handling exceptions thrown by listeners.
 */
public interface EventBusExceptionHandler {

    /**
     * Invoked when a listener throws an exception.
     *
     * @param exception the exception thrown by the listener (never null)
     * @param context   contextual information about the event and listener (never null)
     */
    void handleException(Throwable exception, Context context);

    /**
     * Context for the exception.
     *
     * @param event    the event that was being processed (never null)
     * @param listener the listener that threw the exception (never null)
     */
    record Context(Object event, EventListener<?> listener) {
        public Context {
            if (event == null) {
                throw new IllegalArgumentException("Event cannot be null");
            }
            if (listener == null) {
                throw new IllegalArgumentException("Listener cannot be null");
            }
        }
    }
}

