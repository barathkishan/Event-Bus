package io.github.barathkishan.eventbus.subscriber;

/**
 * Represents a subscription to the EventBus.
 * Can be used to unsubscribe the listener.
 * 
 * <p>This interface extends {@link AutoCloseable} to support try-with-resources:
 * <pre>{@code
 * try (Subscription sub = eventBus.subscribe(MyEvent.class, listener)) {
 *     // Use subscription
 * } // Automatically unsubscribes when done
 * }</pre>
 */
public interface Subscription extends AutoCloseable {

    /**
     * Unsubscribes the listener associated with this subscription.
     * After calling this, the listener will no longer receive events.
     * 
     * <p>This method is idempotent - calling it multiple times has no effect.
     * 
     * @throws IllegalStateException if the EventBus is shut down
     */
    @Override
    void close();
}

